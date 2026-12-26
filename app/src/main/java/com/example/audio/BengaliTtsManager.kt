package com.example.audio

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BengaliVoiceOption(
    val id: String,
    val labelBn: String,
    val localeTag: String,
    val isHighQuality: Boolean,
    val isNetwork: Boolean,
)

data class TtsUiState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val hasBengaliVoice: Boolean = false,
    val activeVoiceLabel: String = "বাংলা কণ্ঠ",
    val speakingParagraphIndex: Int = -1,
    val availableVoices: List<BengaliVoiceOption> = emptyList(),
)

/**
 * Offline Android Bengali Text-to-Speech controller with pause/resume and continuous
 * chapter-completion callback so the entire novel plays end-to-end when selected.
 */
class BengaliTtsManager(
    context: Context,
    private val initialVoiceId: String = "",
    private val initialRate: Float = 0.92f,
    private val initialPitch: Float = 1.04f,
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var rawVoices: List<Voice> = emptyList()

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    private var currentRate = initialRate
    private var currentPitch = initialPitch
    private var preferredVoiceId = initialVoiceId

    private var cachedParagraphs: List<String> = emptyList()
    private var lastParagraphIndex: Int = 0
    private var onChapterCompleteCallback: (() -> Unit)? = null
    private var manuallyStopped: Boolean = false

    init {
        engine = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                setupVoicesAndListener()
            }
        }
    }

    private fun setupVoicesAndListener() {
        val tts = engine ?: return
        val allVoices = runCatching { tts.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val bnVoices = allVoices
            .filter { v ->
                val lang = v.locale?.language?.lowercase(Locale.ROOT).orEmpty()
                lang == "bn" || lang == "ben"
            }
            .sortedWith(
                compareByDescending<Voice> { it.locale?.country.equals("BD", ignoreCase = true) }
                    .thenByDescending { it.quality }
                    .thenByDescending { !it.name.contains("sfg", ignoreCase = true) && !it.name.contains("deep", ignoreCase = true) }
                    .thenByDescending { it.isNetworkConnectionRequired },
            )

        rawVoices = bnVoices

        val options = bnVoices.mapIndexed { idx, v ->
            val region = if (v.locale?.country.equals("BD", ignoreCase = true)) "বাংলাদেশ" else "ভারত"
            val tier = when {
                v.quality >= Voice.QUALITY_VERY_HIGH -> "আল্ট্রা ন্যাচারাল"
                v.quality >= Voice.QUALITY_HIGH -> "স্বাভাবিক HD"
                else -> "স্ট্যান্ডার্ড"
            }
            val netTag = if (v.isNetworkConnectionRequired) " • অনলাইন" else ""
            BengaliVoiceOption(
                id = v.name,
                labelBn = "কণ্ঠ ${idx + 1} ($region • $tier$netTag)",
                localeTag = v.locale?.toLanguageTag().orEmpty(),
                isHighQuality = v.quality >= Voice.QUALITY_HIGH,
                isNetwork = v.isNetworkConnectionRequired,
            )
        }

        val chosen = bnVoices.firstOrNull { it.name == preferredVoiceId } ?: bnVoices.firstOrNull()
        val hasBn = if (chosen != null) {
            tts.voice = chosen
            true
        } else {
            val bdRes = tts.isLanguageAvailable(Locale.forLanguageTag("bn-BD"))
            val inRes = tts.isLanguageAvailable(Locale.forLanguageTag("bn-IN"))
            when {
                bdRes >= TextToSpeech.LANG_AVAILABLE -> {
                    tts.language = Locale.forLanguageTag("bn-BD")
                    true
                }
                inRes >= TextToSpeech.LANG_AVAILABLE -> {
                    tts.language = Locale.forLanguageTag("bn-IN")
                    true
                }
                else -> false
            }
        }

        tts.setSpeechRate(currentRate.coerceIn(0.65f, 1.4f))
        tts.setPitch(currentPitch.coerceIn(0.8f, 1.25f))

        tts.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    val idx = utteranceId?.substringAfter("p_")
                        ?.substringBefore("_")
                        ?.toIntOrNull() ?: return
                    lastParagraphIndex = idx
                    _state.value = _state.value.copy(
                        isSpeaking = true,
                        isPaused = false,
                        speakingParagraphIndex = idx,
                    )
                }

                override fun onDone(utteranceId: String?) {
                    if (utteranceId == "end_chapter" && !manuallyStopped) {
                        _state.value = _state.value.copy(
                            isSpeaking = false,
                            isPaused = false,
                            speakingParagraphIndex = -1,
                        )
                        val cb = onChapterCompleteCallback
                        if (cb != null) {
                            mainHandler.post { cb() }
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _state.value = _state.value.copy(
                        isSpeaking = false,
                        isPaused = false,
                        speakingParagraphIndex = -1,
                    )
                }
            },
        )

        val label = options.firstOrNull { it.id == chosen?.name }?.labelBn
            ?: if (hasBn) "সিস্টেম বাংলা কণ্ঠ" else "বাংলা ভয়েস প্যাক অনুপস্থিত"

        _state.value = TtsUiState(
            isReady = true,
            isSpeaking = false,
            isPaused = false,
            hasBengaliVoice = hasBn,
            activeVoiceLabel = label,
            speakingParagraphIndex = -1,
            availableVoices = options,
        )
    }

    fun updateSettings(rate: Float, pitch: Float, voiceId: String) {
        currentRate = rate.coerceIn(0.65f, 1.4f)
        currentPitch = pitch.coerceIn(0.8f, 1.25f)
        preferredVoiceId = voiceId
        val tts = engine ?: return
        tts.setSpeechRate(currentRate)
        tts.setPitch(currentPitch)
        val chosen = rawVoices.firstOrNull { it.name == voiceId }
        if (chosen != null) {
            tts.voice = chosen
            val label = _state.value.availableVoices.firstOrNull { it.id == chosen.name }?.labelBn
                ?: _state.value.activeVoiceLabel
            _state.value = _state.value.copy(activeVoiceLabel = label)
        }
    }

    fun speakParagraphs(
        paragraphs: List<String>,
        startIndex: Int = 0,
        onChapterCompleted: () -> Unit = {},
    ) {
        val tts = engine ?: return
        if (!_state.value.isReady || paragraphs.isEmpty()) return

        manuallyStopped = true
        tts.stop()
        manuallyStopped = false

        cachedParagraphs = paragraphs
        onChapterCompleteCallback = onChapterCompleted
        tts.setSpeechRate(currentRate)
        tts.setPitch(currentPitch)

        val safeStart = startIndex.coerceIn(0, paragraphs.lastIndex)
        lastParagraphIndex = safeStart
        var queuedAny = false

        for (pIdx in safeStart until paragraphs.size) {
            val rawPara = paragraphs[pIdx].trim()
            if (rawPara.isEmpty()) continue

            val sentences = rawPara
                .split(Regex("(?<=[।?!])\\s+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            sentences.forEachIndexed { sIdx, sentence ->
                val mode = if (!queuedAny) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                }
                tts.speak(sentence, mode, params, "p_${pIdx}_s_${sIdx}")
                queuedAny = true
                tts.playSilentUtterance(220L, TextToSpeech.QUEUE_ADD, "pause_${pIdx}_${sIdx}")
            }
            tts.playSilentUtterance(400L, TextToSpeech.QUEUE_ADD, "para_pause_${pIdx}")
        }

        if (queuedAny) {
            tts.playSilentUtterance(120L, TextToSpeech.QUEUE_ADD, "end_chapter")
            _state.value = _state.value.copy(
                isSpeaking = true,
                isPaused = false,
                speakingParagraphIndex = safeStart,
            )
        } else {
            mainHandler.post { onChapterCompleted() }
        }
    }

    fun pause() {
        if (!_state.value.isSpeaking) return
        manuallyStopped = true
        engine?.stop()
        _state.value = _state.value.copy(
            isSpeaking = true,
            isPaused = true,
            speakingParagraphIndex = lastParagraphIndex,
        )
    }

    fun resume() {
        if (!_state.value.isPaused) return
        val cb = onChapterCompleteCallback ?: {}
        speakParagraphs(cachedParagraphs, lastParagraphIndex, cb)
    }

    fun stop() {
        manuallyStopped = true
        onChapterCompleteCallback = null
        engine?.stop()
        _state.value = _state.value.copy(
            isSpeaking = false,
            isPaused = false,
            speakingParagraphIndex = -1,
        )
    }

    fun release() {
        manuallyStopped = true
        onChapterCompleteCallback = null
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            engine?.stop()
            engine?.shutdown()
        }
        engine = null
    }
}
