package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GolpoExtraColors(
    val softSurface: Color,
    val cardBorder: Color,
    val amberChip: Color,
    val inkMuted: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
)

val LocalGolpoColors = staticCompositionLocalOf {
    GolpoExtraColors(
        softSurface = SoftSurfaceTint,
        cardBorder = SoftBorder,
        amberChip = SoftAmberChip,
        inkMuted = InkMuted,
        heroStart = OrangeStart,
        heroMid = OrangeMid,
        heroEnd = OrangeDeep,
    )
}

private val GolpoLightColorScheme = lightColorScheme(
    primary = OrangeAccent,
    onPrimary = OnOrangeWhite,
    primaryContainer = SoftAmberChip,
    onPrimaryContainer = Color(0xFF5A2100),
    secondary = OrangeDeep,
    onSecondary = OnOrangeWhite,
    secondaryContainer = SoftSurfaceTint,
    onSecondaryContainer = InkPrimary,
    tertiary = WarningGold,
    onTertiary = OnOrangeWhite,
    background = WarmCanvas,
    onBackground = InkPrimary,
    surface = SoftCardBg,
    onSurface = InkPrimary,
    surfaceVariant = SoftSurfaceTint,
    onSurfaceVariant = InkSecondary,
    outline = SoftBorder,
    outlineVariant = WarmDivider,
    error = ErrorCrimson,
    onError = OnOrangeWhite,
)

private val GolpoDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8F3D),
    onPrimary = Color(0xFF2B1200),
    primaryContainer = Color(0xFF5B2705),
    onPrimaryContainer = Color(0xFFFFDCC2),
    secondary = OrangeStart,
    onSecondary = Color(0xFF2B1200),
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkInkPrimary,
    tertiary = WarningGold,
    onTertiary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF332822),
    error = Color(0xFFEF5350),
    onError = Color(0xFF2B0000),
)

private val GolpoShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GolpoSetuTheme(
    darkTheme: Boolean = false,
    fontStyle: com.example.data.model.ReaderFontStyle = com.example.data.model.ReaderFontStyle.NOTO_SANS,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) GolpoDarkColorScheme else GolpoLightColorScheme
    val extras = if (darkTheme) {
        GolpoExtraColors(
            softSurface = DarkSurfaceVariant,
            cardBorder = DarkBorder,
            amberChip = Color(0xFF3E2614),
            inkMuted = Color(0xFF9F8D80),
            heroStart = Color(0xFFD97706),
            heroMid = Color(0xFFC85004),
            heroEnd = Color(0xFF9A3400),
        )
    } else {
        GolpoExtraColors(
            softSurface = SoftSurfaceTint,
            cardBorder = SoftBorder,
            amberChip = SoftAmberChip,
            inkMuted = InkMuted,
            heroStart = OrangeStart,
            heroMid = OrangeMid,
            heroEnd = OrangeDeep,
        )
    }

    val activeTypography = buildGolpoTypography(fontStyle)
    CompositionLocalProvider(LocalGolpoColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = activeTypography,
            shapes = GolpoShapes,
        ) {
            androidx.compose.material3.ProvideTextStyle(
                value = activeTypography.bodyMedium,
                content = content,
            )
        }
    }
}
