package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SfxType {
    TAP,
    PAGE_TURN,
    CHIME,
    POP,
}

/**
 * Low-latency synthesized sound effects + optional haptic tick for tactile touch feedback.
 * All audio buffers are synthesized in memory at 22.05 kHz so zero raw assets are required.
 */
class SoundEffectsManager(private val context: Context) {

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private val sampleRate = 22050
    private val executor = Executors.newSingleThreadExecutor()

    private val tapBuffer: ShortArray by lazy { generateWarmTap() }
    private val pageTurnBuffer: ShortArray by lazy { generatePageRustle() }
    private val chimeBuffer: ShortArray by lazy { generateChime() }
    private val popBuffer: ShortArray by lazy { generatePop() }

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun play(type: SfxType) {
        if (hapticsEnabled) {
            triggerHaptic(type)
        }
        if (!sfxEnabled) return
        val pcm = when (type) {
            SfxType.TAP -> tapBuffer
            SfxType.PAGE_TURN -> pageTurnBuffer
            SfxType.CHIME -> chimeBuffer
            SfxType.POP -> popBuffer
        }
        executor.execute {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                Thread.sleep(durationMs)
                track.release()
            }
        }
    }

    private fun triggerHaptic(type: SfxType) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effect = when (type) {
                    SfxType.TAP -> VibrationEffect.EFFECT_TICK
                    SfxType.POP -> VibrationEffect.EFFECT_CLICK
                    SfxType.PAGE_TURN -> VibrationEffect.EFFECT_TICK
                    SfxType.CHIME -> VibrationEffect.EFFECT_DOUBLE_CLICK
                }
                vib.vibrate(VibrationEffect.createPredefined(effect))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(18L, 90))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(18L)
            }
        }
    }

    private fun generateWarmTap(): ShortArray {
        val n = (sampleRate * 0.042).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 95.0)
            val freq = 620.0 - 240.0 * (i.toDouble() / n)
            val sample = sin(2.0 * PI * freq * t) * env * 0.34
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generatePop(): ShortArray {
        val n = (sampleRate * 0.068).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 48.0)
            val freq = 420.0 + 380.0 * (i.toDouble() / n)
            val sample = sin(2.0 * PI * freq * t) * env * 0.30
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateChime(): ShortArray {
        val n = (sampleRate * 0.28).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            val env1 = exp(-t * 9.0)
            val env2 = if (t > 0.07) exp(-(t - 0.07) * 11.0) else 0.0
            val tone1 = sin(2.0 * PI * 587.33 * t) * env1 // D5
            val tone2 = sin(2.0 * PI * 880.0 * (t - 0.07).coerceAtLeast(0.0)) * env2 // A5
            val sample = (tone1 + tone2) * 0.22
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generatePageRustle(): ShortArray {
        val n = (sampleRate * 0.14).toInt()
        val out = ShortArray(n)
        var prev = 0.0
        for (i in 0 until n) {
            val progress = i.toDouble() / n
            val env = sin(progress * PI) * (1.0 - progress * 0.35)
            val white = Random.nextDouble(-1.0, 1.0)
            // Soft band-pass feel to mimic turning paper
            val filtered = (white - prev * 0.72) * 0.55
            prev = white
            val sample = filtered * env * 0.22
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }
}

val LocalSoundEffects = staticCompositionLocalOf<SoundEffectsManager?> { null }
