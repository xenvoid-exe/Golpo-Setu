package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ReaderFontStyle

// All 5 locally bundled FULL Bengali Google Fonts (verified U+0980-U+09FF glyphs)
val NotoSansBengaliFamily = FontFamily(
    Font(R.font.noto_sans_bengali, FontWeight.Normal),
    Font(R.font.noto_sans_bengali, FontWeight.Medium),
    Font(R.font.noto_sans_bengali_bold, FontWeight.SemiBold),
    Font(R.font.noto_sans_bengali_bold, FontWeight.Bold),
)

val BengaliSansFamily = FontFamily(
    Font(R.font.hind_siliguri, FontWeight.Normal),
    Font(R.font.hind_siliguri, FontWeight.Medium),
    Font(R.font.hind_siliguri_bold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold),
)

val BengaliSerifFamily = FontFamily(
    Font(R.font.noto_serif_bengali, FontWeight.Normal),
    Font(R.font.noto_serif_bengali, FontWeight.Medium),
    Font(R.font.noto_serif_bengali_bold, FontWeight.SemiBold),
    Font(R.font.noto_serif_bengali_bold, FontWeight.Bold),
)

val TiroBanglaFamily = FontFamily(
    Font(R.font.tiro_bangla, FontWeight.Normal),
    Font(R.font.tiro_bangla, FontWeight.Medium),
    Font(R.font.tiro_bangla, FontWeight.SemiBold),
    Font(R.font.tiro_bangla, FontWeight.Bold),
)

val BalooDa2Family = FontFamily(
    Font(R.font.baloo_da_2, FontWeight.Normal),
    Font(R.font.baloo_da_2, FontWeight.Medium),
    Font(R.font.baloo_da_2_bold, FontWeight.SemiBold),
    Font(R.font.baloo_da_2_bold, FontWeight.Bold),
)

fun fontFamilyForStyle(style: ReaderFontStyle): FontFamily = when (style) {
    ReaderFontStyle.NOTO_SANS -> NotoSansBengaliFamily
    ReaderFontStyle.HIND_SILIGURI -> BengaliSansFamily
    ReaderFontStyle.NOTO_SERIF -> BengaliSerifFamily
    ReaderFontStyle.TIRO_BANGLA -> TiroBanglaFamily
    ReaderFontStyle.BALOO_DA_2 -> BalooDa2Family
}

/**
 * Crisp, bold, standard Bengali Typography with generous line-heights so conjuncts (যুক্তাক্ষর)
 * and vowel signs never clip across any selected font family.
 */
fun buildGolpoTypography(style: ReaderFontStyle): Typography {
    val active = fontFamilyForStyle(style)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 46.sp,
            letterSpacing = 0.sp,
        ),
        headlineLarge = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Bold,
            fontSize = 27.sp,
            lineHeight = 39.sp,
            letterSpacing = 0.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Bold,
            fontSize = 23.sp,
            lineHeight = 33.sp,
            letterSpacing = 0.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Bold,
            fontSize = 19.5.sp,
            lineHeight = 29.sp,
            letterSpacing = 0.05.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Bold,
            fontSize = 16.5.sp,
            lineHeight = 26.sp,
            letterSpacing = 0.05.sp,
        ),
        titleSmall = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.1.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.12.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Medium,
            fontSize = 14.5.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.12.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            lineHeight = 19.sp,
            letterSpacing = 0.18.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.12.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.15.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = active,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.2.sp,
        ),
    )
}
