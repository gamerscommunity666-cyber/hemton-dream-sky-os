package ai.hemton.dreamsky.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Dream Sky Palette
val SkyZenith = Color(0xFF4CA5E8)
val SkyMid = Color(0xFF7EC8F8)
val SkyHorizon = Color(0xFFCDEEFF)
val CyanMist = Color(0xFFE5F7FF)
val CloudPure = Color(0xFFFFFFFF)
val SkyInkPrimary = Color(0xFF0C2742)
val SkyInkSecondary = Color(0xFF2B5278)
val GlassHighlight = Color(0xCCFFFFFF)
val GlassBorder = Color(0x99FFFFFF)
val GlassFillLight = Color(0x52FFFFFF)
val GlassFillElevated = Color(0x78FFFFFF)
val OrbCoreCyan = Color(0xFF56C2FF)
val OrbDeepBlue = Color(0xFF1E78D6)

private val DreamSkyColorScheme = lightColorScheme(
    primary = Color(0xFF1976D2),
    onPrimary = CloudPure,
    primaryContainer = CyanMist,
    onPrimaryContainer = SkyInkPrimary,
    secondary = Color(0xFF3898EC),
    onSecondary = CloudPure,
    background = Color.Transparent,
    onBackground = SkyInkPrimary,
    surface = GlassFillLight,
    onSurface = SkyInkPrimary,
    surfaceVariant = GlassFillElevated,
    onSurfaceVariant = SkyInkSecondary
)

val DreamSkyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraLight,
        fontSize = 72.sp,
        lineHeight = 76.sp,
        letterSpacing = (-2).sp,
        color = SkyInkPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        color = SkyInkPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = SkyInkPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = SkyInkSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = SkyInkPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = SkyInkSecondary
    )
)

@Composable
fun HemtonDreamSkyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DreamSkyColorScheme,
        typography = DreamSkyTypography,
        content = content
    )
}

