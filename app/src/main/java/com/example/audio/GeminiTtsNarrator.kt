package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiTtsNarrator"
private const val DEFAULT_SAMPLE_RATE = 24000
private const val MAX_CHUNK_CHARS = 950

// Primary -> lite -> legacy preview failover chain for Gemini TTS via Firebase AI Logic.
private val TTS_MODELS_EXTENDED = listOf(
    "gemini-3.8-flash-tts",
    "gemini-3.8-flash-lite-tts",
    "gemini-3.1-flash-tts-preview",
)

enum class GeminiVoicePreset(
    val id: String,
    val apiVoiceName: String,
    val fallbackApiVoice: String,
    val labelBn: String,
    val descriptionBn: String,
    val isAiStudioVoice: Boolean = true,
) {
    ENZO(
        id = "gemini_enzo",
        apiVoiceName = "Enzo",
        fallbackApiVoice = "Charon",
        labelBn = "Enzo — স্টুডিও বর্ণনাকারী",
        descriptionBn = "স্পষ্ট, উষ্ণ ও স্বাভাবিক গল্পপাঠ (Gemini 3.8 TTS)",
    ),
    FINN_STYLE(
        id = "gemini_finn",
        apiVoiceName = "Puck",
        fallbackApiVoice = "Fenrir",
        labelBn = "Finn স্টাইল (Puck)",
        descriptionBn = "তরুণ, প্রাণবন্ত ও সাবলীল কণ্ঠ (Gemini প্রিবিল্ট ভয়েস)",
    ),
    CHARON(
        id = "gemini_charon",
        apiVoiceName = "Charon",
        fallbackApiVoice = "Fenrir",
        labelBn = "Charon — শান্ত ও গভীর",
        descriptionBn = "রহস্য ও ক্লাসিক উপন্যাসের জন্য শান্ত বর্ণনা",
    ),
    FENRIR(
        id = "gemini_fenrir",
        apiVoiceName = "Fenrir",
        fallbackApiVoice = "Charon",
        labelBn = "Fenrir — উষ্ণ ও প্রাঞ্জল",
        descriptionBn = "স্বাভাবিক ও আবেগঘন বাংলা গল্প বলার কণ্ঠ",
    ),
    AOEDE(
        id = "gemini_aoede",
        apiVoiceName = "Aoede",
        fallbackApiVoice = "Kore",
        labelBn = "Aoede — কোমল সাহিত্যিক",
        descriptionBn = "রোমান্টিক ও কবিতাময় গদ্যের জন্য মধুর কণ্ঠ",
    ),
    KORE(
        id = "gemini_kore",
        apiVoiceName = "Kore",
        fallbackApiVoice = "Aoede",
        labelBn = "Kore — স্নিগ্ধ ও পরিষ্কার",
        descriptionBn = "দীর্ঘ পাঠের জন্য আরামদায়ক স্পষ্ট বাংলা উচ্চারণ",
    ),
    ZEPHYR(
        id = "gemini_zephyr",
        apiVoiceName = "Zephyr",
        fallbackApiVoice = "Aoede",
        labelBn = "Zephyr — হালকা ও প্রাণবন্ত",
        descriptionBn = "ছোট উপন্যাস ও হালকা গল্পের জন্য মিষ্টি কণ্ঠ",
    ),
    DEVICE_OFFLINE(
        id = "device_offline",
        apiVoiceName = "",
        fallbackApiVoice = "",
        labelBn = "ফোনের অফলাইন বাংলা কণ্ঠ",
        descriptionBn = "ইন্টারনেট ছাড়াই চলবে (Android TTS)",
        isAiStudioVoice = false,
    ),
    ;

    companion object {
        fun fromId(id: String): GeminiVoicePreset =
            entries.firstOrNull { it.id == id } ?: ENZO
    }
}

data class GeminiTtsState(
    val isLoading: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val speakingParagraphIndex: Int = -1,
    val activeVoice: GeminiVoicePreset = GeminiVoicePreset.ENZO,
    val activeModelUsed: String = "",
    val activeVoiceNameUsed: String = "",
    val error: String? = null,
)

/**
 * Generates expressive Bengali audiobook narration using Firebase AI Logic
 * (`GenerativeBackend.googleAI()`) with model failover (`gemini-3.8-flash-tts` ->
 * `gemini-3.8-flash-lite-tts` -> `gemini-3.1-flash-tts-preview`), next-chunk prefetching,
 * pause/resume support, and automatic chapter-completion callbacks.
 *
 * Surfaces real diagnostic errors cleanly instead of silently downgrading to device speech.
 */
class GeminiTtsNarrator {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var playbackJob: Job? = null

    @Volatile
    private var activeTrack: AudioTrack? = null

    @Volatile
    private var pausedFlag: Boolean = false

    private var savedParagraphs: List<String> = emptyList()
    private var savedVoice: GeminiVoicePreset = GeminiVoicePreset.ENZO
    private var savedOnChapterComplete: (() -> Unit)? = null

    private val _state = MutableStateFlow(GeminiTtsState())
    val state: StateFlow<GeminiTtsState> = _state.asStateFlow()

    fun speakParagraphs(
        paragraphs: List<String>,
        startIndex: Int,
        voicePreset: GeminiVoicePreset,
        onChapterCompleted: () -> Unit = {},
    ) {
        stopInternal(clearError = true)
        if (paragraphs.isEmpty() || !voicePreset.isAiStudioVoice) return

        val safeStart = startIndex.coerceIn(0, paragraphs.lastIndex)
        savedParagraphs = paragraphs
        savedVoice = voicePreset
        savedOnChapterComplete = onChapterCompleted
        pausedFlag = false

        // Flatten chapter into safe paragraph-mapped chunks (splitting overly long paragraphs on danda)
        val queue = buildList {
            for (pIdx in safeStart until paragraphs.size) {
                val raw = paragraphs[pIdx].trim()
                if (raw.isEmpty()) continue
                splitLongParagraph(raw).forEach { chunk ->
                    add(pIdx to chunk)
                }
            }
        }
        if (queue.isEmpty()) {
            onChapterCompleted()
            return
        }

        playbackJob = scope.launch {
            _state.value = GeminiTtsState(
                isLoading = true,
                isSpeaking = false,
                isPaused = false,
                speakingParagraphIndex = queue.first().first,
                activeVoice = voicePreset,
            )

            try {
                // Start synthesizing the first chunk immediately
                var nextAudioDeferred = async(Dispatchers.IO) {
                    synthesizeWithFailover(queue[0].second, voicePreset)
                }

                for (i in queue.indices) {
                    val (paraIdx, _) = queue[i]

                    while (pausedFlag) {
                        delay(120L)
                    }
                    currentCoroutineContext().ensureActive()

                    _state.value = _state.value.copy(
                        isLoading = !nextAudioDeferred.isCompleted,
                        speakingParagraphIndex = paraIdx,
                        error = null,
                    )

                    val synthResult = nextAudioDeferred.await()

                    // Prefetch the next chunk in parallel while this one plays!
                    nextAudioDeferred = if (i + 1 < queue.size) {
                        val upcomingText = queue[i + 1].second
                        async(Dispatchers.IO) {
                            synthesizeWithFailover(upcomingText, voicePreset)
                        }
                    } else {
                        async(Dispatchers.IO) { SynthResult(ByteArray(0), "", "") }
                    }

                    _state.value = _state.value.copy(
                        isLoading = false,
                        isSpeaking = true,
                        isPaused = pausedFlag,
                        speakingParagraphIndex = paraIdx,
                        activeModelUsed = synthResult.modelUsed,
                        activeVoiceNameUsed = synthResult.voiceUsed,
                    )

                    playAudioBytes(synthResult.audioBytes)
                }

                _state.value = GeminiTtsState(
                    activeVoice = voicePreset,
                    activeModelUsed = _state.value.activeModelUsed,
                    activeVoiceNameUsed = _state.value.activeVoiceNameUsed,
                )
                onChapterCompleted()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini AI Studio TTS failed", e)
                val friendlyError = formatFriendlyError(e)
                _state.value = _state.value.copy(
                    isLoading = false,
                    isSpeaking = false,
                    isPaused = false,
                    error = friendlyError,
                )
            }
        }
    }

    fun pause() {
        if (!_state.value.isSpeaking && !_state.value.isLoading) return
        pausedFlag = true
        runCatching { activeTrack?.pause() }
        _state.value = _state.value.copy(isPaused = true)
    }

    fun resume() {
        if (!_state.value.isPaused) return
        pausedFlag = false
        val track = activeTrack
        if (track != null && runCatching { track.play() }.isSuccess) {
            _state.value = _state.value.copy(isPaused = false)
        } else {
            // If track had already ended while paused, resume from current paragraph
            val idx = _state.value.speakingParagraphIndex.coerceAtLeast(0)
            val callback = savedOnChapterComplete ?: {}
            speakParagraphs(savedParagraphs, idx, savedVoice, callback)
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    private data class SynthResult(
        val audioBytes: ByteArray,
        val modelUsed: String,
        val voiceUsed: String,
    )

    private suspend fun synthesizeWithFailover(
        bengaliText: String,
        preset: GeminiVoicePreset,
    ): SynthResult = withContext(Dispatchers.IO) {
        var lastError: Exception? = null

        for (modelName in TTS_MODELS_EXTENDED) {
            // Legacy 3.1-flash-tts-preview only supports core 30 voices, not extended "Enzo"
            val primaryVoice = if (modelName == "gemini-3.1-flash-tts-preview" && preset.apiVoiceName == "Enzo") {
                preset.fallbackApiVoice
            } else {
                preset.apiVoiceName
            }
            val voiceCandidates = listOf(primaryVoice, preset.fallbackApiVoice).distinct().filter { it.isNotBlank() }

            for (voiceName in voiceCandidates) {
                currentCoroutineContext().ensureActive()
                try {
                    val bytes = synthesizeOnce(
                        modelName = modelName,
                        transcript = bengaliText,
                        voiceName = voiceName,
                    )
                    if (bytes != null && bytes.isNotEmpty()) {
                        return@withContext SynthResult(bytes, modelName, voiceName)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    val msg = e.message.orEmpty().lowercase()
                    Log.w(TAG, "TTS attempt failed (model=$modelName, voice=$voiceName): ${e.message}")
                    // Immediately abort on App Check / auth 403 — switching models won't fix auth!
                    if ("app check" in msg || "403" in msg || "permission" in msg) {
                        throw e
                    }
                    // Continue trying fallback voice or next TTS model on 404/unsupported-voice/429/503/timeout
                    val shouldContinue = e is RequestTimeoutException ||
                        e is QuotaExceededException ||
                        e is ServerException ||
                        "not found" in msg ||
                        "voice" in msg ||
                        "400" in msg ||
                        "404" in msg ||
                        "429" in msg ||
                        "503" in msg
                    if (!shouldContinue) throw e
                }
            }
        }
        throw lastError ?: IllegalStateException("স্টুডিও অডিও তৈরি করা যায়নি।")
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun synthesizeOnce(
        modelName: String,
        transcript: String,
        voiceName: String,
    ): ByteArray? {
        // Pure transcript text (no spoken English instruction prefixes!)
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.AUDIO)
            speechConfig = SpeechConfig(voice = Voice(voiceName))
        }
        val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = config,
        )
        val response = withTimeout(28_000L) {
            model.generateContent(transcript)
        }
        return response.candidates.firstOrNull()
            ?.content
            ?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull()
            ?.inlineData
    }

    private fun splitLongParagraph(text: String): List<String> {
        if (text.length <= MAX_CHUNK_CHARS) return listOf(text)
        val sentences = text.split(Regex("(?<=[।?!])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (sentences.isEmpty()) return listOf(text)

        val chunks = mutableListOf<String>()
        val buf = StringBuilder()
        for (s in sentences) {
            if (buf.isNotEmpty() && buf.length + s.length + 1 > MAX_CHUNK_CHARS) {
                chunks.add(buf.toString().trim())
                buf.clear()
            }
            if (buf.isNotEmpty()) buf.append(' ')
            buf.append(s)
        }
        if (buf.isNotEmpty()) chunks.add(buf.toString().trim())
        return chunks
    }

    private fun formatFriendlyError(e: Exception): String {
        val raw = e.message.orEmpty().trim()
        val lower = raw.lowercase()
        return when {
            "app check" in lower || "403" in lower ->
                "AI স্টুডিও যাচাইকরণ ব্যর্থ (App Check 403)। নিচ থেকে পুনরায় চেষ্টা করুন বা অফলাইন কণ্ঠ ব্যবহার করুন।"
            "429" in lower || "quota" in lower || "resource" in lower ->
                "AI স্টুডিও কণ্ঠের দৈনিক সীমা সাময়িকভাবে পূর্ণ (429)। কিছুক্ষণ পর চেষ্টা করুন বা অফলাইন কণ্ঠ চালু করুন।"
            "unable to resolve host" in lower || "network" in lower || "connect" in lower || "timeout" in lower ->
                "ইন্টারনেট সংযোগে সমস্যা হয়েছে। সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
            raw.isNotBlank() ->
                "AI স্টুডিও কণ্ঠ চালু হয়নি: ${raw.take(120)}"
            else ->
                "AI স্টুডিও কণ্ঠ সংযুক্ত করা যায়নি।"
        }
    }

    private suspend fun playAudioBytes(rawBytes: ByteArray) = withContext(Dispatchers.IO) {
        val (pcmBytes, sampleRate) = extractPcm(rawBytes)
        if (pcmBytes.isEmpty()) return@withContext

        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeTrack = track
        try {
            if (!pausedFlag) track.play()
            var offset = 0
            val chunkSize = 4096
            while (offset < pcmBytes.size && activeTrack === track) {
                currentCoroutineContext().ensureActive()
                if (pausedFlag) {
                    delay(100L)
                    continue
                }
                val len = minOf(chunkSize, pcmBytes.size - offset)
                val written = track.write(pcmBytes, offset, len)
                if (written <= 0) break
                offset += written
            }
            if (!pausedFlag) runCatching { track.stop() }
        } finally {
            runCatching { track.release() }
            if (activeTrack === track) activeTrack = null
        }
    }

    private fun extractPcm(data: ByteArray): Pair<ByteArray, Int> {
        val isWav = data.size > 44 &&
            data[0] == 'R'.code.toByte() &&
            data[1] == 'I'.code.toByte() &&
            data[2] == 'F'.code.toByte() &&
            data[3] == 'F'.code.toByte()
        if (!isWav) return data to DEFAULT_SAMPLE_RATE

        val sr = (data[24].toInt() and 0xFF) or
            ((data[25].toInt() and 0xFF) shl 8) or
            ((data[26].toInt() and 0xFF) shl 16) or
            ((data[27].toInt() and 0xFF) shl 24)
        val validRate = if (sr in 8000..48000) sr else DEFAULT_SAMPLE_RATE

        var idx = 12
        while (idx + 8 < data.size) {
            val isDataChunk = data[idx] == 'd'.code.toByte() &&
                data[idx + 1] == 'a'.code.toByte() &&
                data[idx + 2] == 't'.code.toByte() &&
                data[idx + 3] == 'a'.code.toByte()
            if (isDataChunk) {
                val start = idx + 8
                if (start < data.size) {
                    return data.copyOfRange(start, data.size) to validRate
                }
            }
            val size = (data[idx + 4].toInt() and 0xFF) or
                ((data[idx + 5].toInt() and 0xFF) shl 8) or
                ((data[idx + 6].toInt() and 0xFF) shl 16) or
                ((data[idx + 7].toInt() and 0xFF) shl 24)
            idx += 8 + size.coerceAtLeast(0)
        }
        return data.copyOfRange(44, data.size) to validRate
    }

    fun stop() = stopInternal(clearError = true)

    private fun stopInternal(clearError: Boolean) {
        pausedFlag = false
        playbackJob?.cancel()
        playbackJob = null
        val track = activeTrack
        activeTrack = null
        runCatching {
            track?.pause()
            track?.flush()
            track?.stop()
            track?.release()
        }
        _state.value = _state.value.copy(
            isLoading = false,
            isSpeaking = false,
            isPaused = false,
            speakingParagraphIndex = -1,
            error = if (clearError) null else _state.value.error,
        )
    }

    fun release() {
        stopInternal(clearError = true)
        scope.cancel()
    }
}
