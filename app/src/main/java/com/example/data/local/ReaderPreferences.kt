package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ReaderFontStyle
import com.example.data.model.ReaderSettings
import com.example.data.model.ReaderThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerDataStore by preferencesDataStore(name = "golposetu_reader_prefs")

class ReaderPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val LINE_HEIGHT_MULT = floatPreferencesKey("line_height_mult")
        val PARAGRAPH_SPACING_DP = floatPreferencesKey("paragraph_spacing_dp")
        val COINS = intPreferencesKey("coins")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val DAILY_GOAL_MIN = intPreferencesKey("daily_goal_min")
        val UNLOCKED_CHAPTERS = stringSetPreferencesKey("unlocked_chapters")
        val SUPPORTER_BADGE = booleanPreferencesKey("supporter_badge")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val TTS_RATE = floatPreferencesKey("tts_rate")
        val TTS_PITCH = floatPreferencesKey("tts_pitch")
        val TTS_VOICE_ID = stringPreferencesKey("tts_voice_id")
    }

    val settingsFlow: Flow<ReaderSettings> = context.readerDataStore.data.map { prefs ->
        ReaderSettings(
            themeMode = ReaderThemeMode.fromId(prefs[Keys.THEME_MODE] ?: ReaderThemeMode.WARM_PAPER.id),
            fontStyle = ReaderFontStyle.fromId(prefs[Keys.FONT_STYLE] ?: ReaderFontStyle.NOTO_SANS.id),
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 18.5f,
            lineHeightMultiplier = prefs[Keys.LINE_HEIGHT_MULT] ?: 1.95f,
            paragraphSpacingDp = prefs[Keys.PARAGRAPH_SPACING_DP] ?: 16f,
            coins = prefs[Keys.COINS] ?: 60,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 7,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MIN] ?: 30,
            unlockedChapterIds = prefs[Keys.UNLOCKED_CHAPTERS]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet(),
            supporterBadgeActive = prefs[Keys.SUPPORTER_BADGE] ?: false,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            ttsRate = prefs[Keys.TTS_RATE] ?: 0.92f,
            ttsPitch = prefs[Keys.TTS_PITCH] ?: 1.06f,
            ttsVoiceId = prefs[Keys.TTS_VOICE_ID] ?: "gemini_enzo",
        )
    }

    suspend fun setThemeMode(mode: ReaderThemeMode) {
        context.readerDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setFontStyle(style: ReaderFontStyle) {
        context.readerDataStore.edit { it[Keys.FONT_STYLE] = style.id }
    }

    suspend fun setFontSize(sizeSp: Float) {
        context.readerDataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(15f, 26f) }
    }

    suspend fun setLineHeight(multiplier: Float) {
        context.readerDataStore.edit { it[Keys.LINE_HEIGHT_MULT] = multiplier.coerceIn(1.75f, 2.25f) }
    }

    suspend fun setParagraphSpacing(spacingDp: Float) {
        context.readerDataStore.edit { it[Keys.PARAGRAPH_SPACING_DP] = spacingDp.coerceIn(8f, 28f) }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.readerDataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.readerDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setTtsRate(rate: Float) {
        context.readerDataStore.edit { it[Keys.TTS_RATE] = rate.coerceIn(0.65f, 1.4f) }
    }

    suspend fun setTtsPitch(pitch: Float) {
        context.readerDataStore.edit { it[Keys.TTS_PITCH] = pitch.coerceIn(0.8f, 1.25f) }
    }

    suspend fun setTtsVoiceId(voiceId: String) {
        context.readerDataStore.edit { it[Keys.TTS_VOICE_ID] = voiceId }
    }

    suspend fun adjustCoins(delta: Int) {
        context.readerDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 60
            prefs[Keys.COINS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun markChapterUnlocked(chapterId: Int, cost: Int) {
        context.readerDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.COINS] ?: 60
            if (currentCoins >= cost) {
                prefs[Keys.COINS] = currentCoins - cost
                val existing = prefs[Keys.UNLOCKED_CHAPTERS] ?: emptySet()
                prefs[Keys.UNLOCKED_CHAPTERS] = existing + chapterId.toString()
            }
        }
    }

    suspend fun setSupporterBadge(active: Boolean) {
        context.readerDataStore.edit { it[Keys.SUPPORTER_BADGE] = active }
    }
}
