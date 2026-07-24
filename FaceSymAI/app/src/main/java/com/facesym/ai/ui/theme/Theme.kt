package com.facesym.ai.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Palette ──────────────────────────────────────────────────────────────────
val NeonBlue        = Color(0xFF00D4FF)
val NeonPurple      = Color(0xFF9B59FF)
val NeonCyan        = Color(0xFF00FFDD)
val NeonPink        = Color(0xFFFF2D7E)
val DeepSpace       = Color(0xFF030812)
val SpaceNavy       = Color(0xFF060E1F)
val GlassPanel      = Color(0x1A4FC3F7)
val GlassBorder     = Color(0x334FC3F7)
val NeonBlueAlpha30 = Color(0x4D00D4FF)
val NeonPurpleAlpha30= Color(0x4D9B59FF)
val SeverityLow     = Color(0xFF00E676)
val SeverityMed     = Color(0xFFFFAB00)
val SeverityHigh    = Color(0xFFFF1744)
val ScanRed         = Color(0xFFFF4444)
val ScanGreen       = Color(0xFF44FF88)
val ScanYellow      = Color(0xFFFFDD00)
val TextPrimary     = Color(0xFFF0F8FF)
val TextSecondary   = Color(0xFF8BA0C0)
val TextMuted       = Color(0xFF445566)

// ── Typography ────────────────────────────────────────────────────────────────
// Using system fonts with custom weights (replace with actual downloaded fonts)
val RobotoMono = FontFamily.Default  // replace with actual Roboto Mono

val FaceSymTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Black,
        fontSize = 48.sp,
        letterSpacing = (-1).sp,
        color = TextPrimary
    ),
    displayMedium = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        letterSpacing = (-0.5).sp,
        color = TextPrimary
    ),
    displaySmall = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        color = TextPrimary
    ),
    headlineLarge = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = 0.5.sp,
        color = TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 1.sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.5.sp,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = TextSecondary
    ),
    bodyMedium = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        color = TextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 1.5.sp,
        color = NeonBlue
    ),
    labelMedium = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        letterSpacing = 1.sp,
        color = TextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = RobotoMono,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        letterSpacing = 1.sp,
        color = TextMuted
    )
)

// ── Color Scheme ──────────────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary           = NeonBlue,
    onPrimary         = DeepSpace,
    primaryContainer  = NeonBlueAlpha30,
    onPrimaryContainer= NeonBlue,
    secondary         = NeonPurple,
    onSecondary       = DeepSpace,
    secondaryContainer= NeonPurpleAlpha30,
    onSecondaryContainer = NeonPurple,
    tertiary          = NeonCyan,
    background        = DeepSpace,
    onBackground      = TextPrimary,
    surface           = SpaceNavy,
    onSurface         = TextPrimary,
    surfaceVariant    = GlassPanel,
    onSurfaceVariant  = TextSecondary,
    outline           = GlassBorder,
    error             = SeverityHigh,
    onError           = TextPrimary
)

@Composable
fun FaceSymAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = FaceSymTypography,
        content = content
    )
}
