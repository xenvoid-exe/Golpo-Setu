package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// GolpoSetu Brand Orange Gradient Palette
val OrangeStart = Color(0xFFFFB347)
val OrangeMid = Color(0xFFFF7A1A)
val OrangeDeep = Color(0xFFE85D04)
val OrangeAccent = Color(0xFFFF6B00)
val OrangePressed = Color(0xFFD14F00)

// Surfaces & Neutrals
val SoftSurfaceTint = Color(0xFFFFF6EE)
val SoftCardBg = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFFFE4CC)
val WarmDivider = Color(0xFFF3DFC8)
val WarmCanvas = Color(0xFFFDF8F2)
val SoftAmberChip = Color(0xFFFFEBD6)

// Accessible Text Tokens
val InkPrimary = Color(0xFF1A1412)
val InkSecondary = Color(0xFF5C4B42)
val InkMuted = Color(0xFF877368)
val OnOrangeWhite = Color(0xFFFFFFFF)

// Dark Theme Tokens
val DarkCanvas = Color(0xFF15110F)
val DarkSurface = Color(0xFF201A17)
val DarkSurfaceVariant = Color(0xFF2B231F)
val DarkBorder = Color(0xFF3A2F29)
val DarkInkPrimary = Color(0xFFF5ECE4)
val DarkInkSecondary = Color(0xFFC2B2A5)

// Status & Semantic
val SuccessSage = Color(0xFF2E7D5B)
val SuccessSageSoft = Color(0xFFE3F5EC)
val WarningGold = Color(0xFFD97706)
val StarGold = Color(0xFFF59E0B)
val ErrorCrimson = Color(0xFFC62828)

// Shared Hero Brushes
val GolpoHeroGradient = Brush.linearGradient(
    colors = listOf(OrangeStart, OrangeMid, OrangeDeep),
)

val GolpoButtonGradient = Brush.horizontalGradient(
    colors = listOf(OrangeMid, OrangeDeep),
)

val GolpoSoftBannerGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFFF3E6), Color(0xFFFFE6CE)),
)
