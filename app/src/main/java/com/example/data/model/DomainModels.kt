package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class ReaderThemeMode(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val accent: Color,
    val isDark: Boolean,
) {
    WARM_PAPER(
        id = "warm_paper",
        labelBn = "উষ্ণ কাগজ",
        labelEn = "Warm Paper",
        background = Color(0xFFFDF8F2),
        surface = Color(0xFFFFF2E4),
        textPrimary = Color(0xFF1F1814),
        textSecondary = Color(0xFF6B594D),
        divider = Color(0xFFEBD9C5),
        accent = Color(0xFFE85D04),
        isDark = false,
    ),
    BRIGHT_CREAM(
        id = "bright_cream",
        labelBn = "উজ্জ্বল সাদা",
        labelEn = "Bright Cream",
        background = Color(0xFFFFFFFF),
        surface = Color(0xFFFFF6EE),
        textPrimary = Color(0xFF1A1412),
        textSecondary = Color(0xFF655952),
        divider = Color(0xFFEDE4DC),
        accent = Color(0xFFFF6B00),
        isDark = false,
    ),
    SOFT_AMBER(
        id = "soft_amber",
        labelBn = "কোমল অ্যাম্বার",
        labelEn = "Soft Amber",
        background = Color(0xFFF6E7D4),
        surface = Color(0xFFEDD8BE),
        textPrimary = Color(0xFF2B1E14),
        textSecondary = Color(0xFF6E5340),
        divider = Color(0xFFDFC4A6),
        accent = Color(0xFFD94F04),
        isDark = false,
    ),
    NIGHT_CHARCOAL(
        id = "night_charcoal",
        labelBn = "রাত্রির কয়লা",
        labelEn = "Night Charcoal",
        background = Color(0xFF181412),
        surface = Color(0xFF241E1B),
        textPrimary = Color(0xFFF2E9E1),
        textSecondary = Color(0xFFB5A598),
        divider = Color(0xFF352C27),
        accent = Color(0xFFFF8F3D),
        isDark = true,
    ),
    ;

    companion object {
        fun fromId(id: String): ReaderThemeMode =
            entries.firstOrNull { it.id == id } ?: WARM_PAPER
    }
}

enum class ReaderFontStyle(
    val id: String,
    val labelBn: String,
    val tagBn: String,
    val sampleText: String,
) {
    NOTO_SANS(
        id = "noto_sans",
        labelBn = "নোটো স্যান্স বাংলা",
        tagBn = "স্ট্যান্ডার্ড",
        sampleText = "স্পষ্ট, পরিষ্কার ও আরামদায়ক পাঠ",
    ),
    HIND_SILIGURI(
        id = "hind_siliguri",
        labelBn = "হিন্দ শিলিগুড়ি",
        tagBn = "আধুনিক",
        sampleText = "বোল্ড ও ঝকঝকে আধুনিক বাংলা",
    ),
    NOTO_SERIF(
        id = "noto_serif",
        labelBn = "নোটো সেরিফ বাংলা",
        tagBn = "সাহিত্য",
        sampleText = "অক্ষর যেন ছাপা কাগজের সুবাস",
    ),
    TIRO_BANGLA(
        id = "tiro_bangla",
        labelBn = "তিরো বাংলা",
        tagBn = "মুদ্রিত বই",
        sampleText = "উপন্যাসের ধ্রুপদী ছাপাখানার রূপ",
    ),
    BALOO_DA_2(
        id = "baloo_da_2",
        labelBn = "বালু দা ২",
        tagBn = "বোল্ড ও মসৃণ",
        sampleText = "উষ্ণ ও দৃশ্যমান শিরোনাম শৈলী",
    ),
    ;

    companion object {
        fun fromId(id: String): ReaderFontStyle =
            entries.firstOrNull { it.id == id } ?: NOTO_SANS
    }
}

enum class ShelfType(val id: String, val labelBn: String) {
    READING("reading", "পড়ছি"),
    WANT_TO_READ("want_to_read", "পড়তে চাই"),
    FINISHED("finished", "সমাপ্ত"),
    ;

    companion object {
        fun fromId(id: String): ShelfType =
            entries.firstOrNull { it.id == id } ?: WANT_TO_READ
    }
}

enum class MoodTag(val id: String, val labelBn: String) {
    ALL("all", "সব মেজাজ"),
    LIGHT("light", "হালকা"),
    EMOTIONAL("emotional", "আবেগঘন"),
    SUSPENSEFUL("suspenseful", "রহস্যময়"),
    NOSTALGIC("nostalgic", "নস্টালজিক"),
    ;

    companion object {
        fun fromId(id: String): MoodTag =
            entries.firstOrNull { it.id == id } ?: LIGHT
    }
}

enum class ReactionType(val id: String, val labelBn: String) {
    LOVE("love", "ভালো লেগেছে"),
    EMOTIONAL("emotional", "আবেগঘন"),
    THRILLING("thrilling", "রোমাঞ্চকর"),
    MASTERPIECE("masterpiece", "অসাধারণ"),
}

enum class HighlightColor(val hex: Long, val labelBn: String) {
    AMBER(0xFFFFD8A8, "সোনালী"),
    CORAL(0xFFFFC9B9, "পলাশ"),
    MINT(0xFFCDEFD8, "পান্না"),
    LAVENDER(0xFFE0D4FA, "নীলাভ"),
}

data class ReaderSettings(
    val themeMode: ReaderThemeMode = ReaderThemeMode.WARM_PAPER,
    val fontStyle: ReaderFontStyle = ReaderFontStyle.NOTO_SANS,
    val fontSizeSp: Float = 18.5f,
    val lineHeightMultiplier: Float = 1.95f,
    val paragraphSpacingDp: Float = 16f,
    val coins: Int = 60,
    val streakDays: Int = 7,
    val dailyGoalMinutes: Int = 30,
    val unlockedChapterIds: Set<Int> = emptySet(),
    val supporterBadgeActive: Boolean = false,
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val ttsRate: Float = 0.92f,
    val ttsPitch: Float = 1.06f,
    val ttsVoiceId: String = "gemini_enzo",
)
