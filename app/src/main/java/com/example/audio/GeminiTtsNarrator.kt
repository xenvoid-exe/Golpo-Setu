package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiTtsNarrator"
private const val GEMINI_TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val DEFAULT_SAMPLE_RATE = 24000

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
        descriptionBn = "স্বাভাবিক, উষ্ণ ও স্পষ্ট গল্পপাঠ (Gemini AI Studio)",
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
        descriptionBn = "গভীর অথচ স্পষ্ট ও স্বাভাবিক গল্প বলা",
    ),
    AOEDE(
        id = "gemini_aoede",
        apiVoiceName = "Aoede",
        fallbackApiVoice = "Kore",
        labelBn = "Aoede — কোমল সাহিত্যিক",
        descriptionBn = "আবেগঘন ও রোমান্টিক উপন্যাসের জন্য মিষ্টি কণ্ঠ",
    ),
    KORE(
        id = "gemini_kore",
        apiVoiceName = "Kore",
        fallbackApiVoice = "Aoede",
        labelBn = "Kore — স্নিগ্ধ ও পরিষ্কার",
        descriptionBn = "দীর্ঘ পাঠের জন্য আরামদায়ক স্পষ্ট বাংলা উচ্চারণ",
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
    val speakingParagraphIndex: Int = -1,
    val activeVoice: GeminiVoicePreset = GeminiVoicePreset.ENZO,
    val error: String? = null,
    val usingFallback: Boolean = false,
)

/**
 * Generates realistic, expressive Bengali audiobook narration using Firebase AI Logic
 * (`gemini-3.1-flash-tts-preview`) via App Check with no client-side API key.
 * Automatically handles both raw 24kHz PCM16 and WAV inline audio payloads.
 */
class GeminiTtsNarrator {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var playbackJob: Job? = null
    @Volatile
    private var activeTrack: AudioTrack? = null

    private val _state = MutableStateFlow(GeminiTtsState())
    val state: StateFlow<GeminiTtsState> = _state.asStateFlow()

    fun speakParagraphs(
        paragraphs: List<String>,
        startIndex: Int,
        voicePreset: GeminiVoicePreset,
        onFallbackToDevice: (Int) -> Unit,
    ) {
        stop()
        if (paragraphs.isEmpty() || !voicePreset.isAiStudioVoice) {
            onFallbackToDevice(startIndex)
            return
        }

        val safeStart = startIndex.coerceIn(0, paragraphs.lastIndex)
        playbackJob = scope.launch {
            _state.value = GeminiTtsState(
                isLoading = true,
                isSpeaking = false,
                speakingParagraphIndex = safeStart,
                activeVoice = voicePreset,
            )

            try {
                for (idx in safeStart until paragraphs.size) {
                    val text = paragraphs[idx].trim()
                    if (text.isEmpty()) continue

                    _state.value = _state.value.copy(
                        isLoading = true,
                        speakingParagraphIndex = idx,
                        error = null,
                    )

                    val audioBytes = synthesizeWithVoiceFallback(text, voicePreset)
                    if (audioBytes == null || audioBytes.isEmpty()) {
                        error("অডিও তৈরি করা যায়নি।")
                    }

                    _state.value = _state.value.copy(
                        isLoading = false,
                        isSpeaking = true,
                        speakingParagraphIndex = idx,
                    )

                    playAudioBytes(audioBytes)
                }

                _state.value = GeminiTtsState(activeVoice = voicePreset)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini TTS failed; falling back to device TTS", e)
                val failedIdx = _state.value.speakingParagraphIndex.coerceAtLeast(safeStart)
                _state.value = GeminiTtsState(
                    activeVoice = voicePreset,
                    usingFallback = true,
                    error = "AI স্টুডিও কণ্ঠ সংযুক্ত হয়নি — ফোনের বাংলা কণ্ঠ ব্যবহার করা হচ্ছে।",
                )
                onFallbackToDevice(failedIdx)
            }
        }
    }

    private suspend fun synthesizeWithVoiceFallback(
        text: String,
        preset: GeminiVoicePreset,
    ): ByteArray? = withContext(Dispatchers.IO) {
        val prompt = buildNarrationPrompt(text, preset)
        try {
            synthesizeOnce(prompt, preset.apiVoiceName)
        } catch (firstErr: Exception) {
            if (preset.fallbackApiVoice.isNotBlank() && preset.fallbackApiVoice != preset.apiVoiceName) {
                Log.w(TAG, "Voice ${preset.apiVoiceName} unavailable, trying ${preset.fallbackApiVoice}", firstErr)
                synthesizeOnce(prompt, preset.fallbackApiVoice)
            } else {
                throw firstErr
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun synthesizeOnce(prompt: String, voiceName: String): ByteArray? {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.AUDIO)
            speechConfig = SpeechConfig(voice = Voice(voiceName))
        }
        val model = Firebase.ai.generativeModel(
            modelName = GEMINI_TTS_MODEL,
            generationConfig = config,
        )
        val response = withTimeout(25_000L) {
            model.generateContent(prompt)
        }
        val part = response.candidates.firstOrNull()
            ?.content
            ?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull()
        return part?.inlineData
    }

    private fun buildNarrationPrompt(text: String, preset: GeminiVoicePreset): String {
        val styleHint = when (preset) {
            GeminiVoicePreset.ENZO -> "Read aloud naturally in clear, warm Bengali like a studio audiobook narrator with balanced medium pitch and gentle pauses at danda (।)."
            GeminiVoicePreset.FINN_STYLE -> "Read aloud naturally in friendly, expressive, youthful Bengali with light natural warmth and smooth storytelling pacing."
            GeminiVoicePreset.CHARON -> "Read aloud calmly in refined, poised Bengali suitable for classic literature with measured pauses."
            GeminiVoicePreset.FENRIR -> "Read aloud warmly and clearly in engaging Bengali storytelling tone without sounding robotic or overly deep."
            GeminiVoicePreset.AOEDE -> "Read aloud softly and emotionally in graceful Bengali suitable for romantic literary prose."
            GeminiVoicePreset.KORE -> "Read aloud clearly and soothingly in pleasant, balanced Bengali for comfortable long listening."
            GeminiVoicePreset.DEVICE_OFFLINE -> ""
        }
        return "$styleHint\n\n$text"
    }

    private suspend fun playAudioBytes(rawBytes: ByteArray) = withContext(Dispatchers.IO) {
        // Parse WAV header if present; otherwise treat as 24kHz 16-bit mono PCM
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
            track.play()
            var offset = 0
            val chunkSize = 4096
            while (offset < pcmBytes.size && activeTrack === track) {
                val len = minOf(chunkSize, pcmBytes.size - offset)
                track.write(pcmBytes, offset, len)
                offset += len
            }
            track.stop()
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
        // Scan for "data" subchunk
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

    fun stop() {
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
            speakingParagraphIndex = -1,
        )
    }

    fun release() {
        stop()
        scope.cancel()
    }
}
