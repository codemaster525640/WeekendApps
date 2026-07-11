package com.weekendapps.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ------------------------------------------------------------------
 * Palette — grounded in the Malaysian night market, not a stock theme.
 * ------------------------------------------------------------------ */
val Ink       = Color(0xFF14101F)   // malam — the night-market sky
val Ink2      = Color(0xFF221C33)
val Ink3      = Color(0xFF332B47)
val Marigold  = Color(0xFFFFB02E)   // lantern light
val Hibiscus  = Color(0xFFE8344E)   // bunga raya — purchase + scarcity only
val Pandan    = Color(0xFF00B295)   // free, success, positive deltas
val Cream     = Color(0xFFFBF6EE)   // kopitiam paper
val Cream2    = Color(0xFFF1E9DC)
val Mute      = Color(0xFF8B8399)
val Line      = Color(0x1A14101F)

/* Category "photo" stand-ins — real gradients, so the app runs with zero network. */
object Photos {
    val Food   = Brush.linearGradient(listOf(Color(0xFFE8344E), Color(0xFFFF8A3D), Color(0xFFFFB02E)))
    val Music  = Brush.linearGradient(listOf(Color(0xFF5B2BD9), Color(0xFFB429A8), Color(0xFFE8344E)))
    val Sport  = Brush.linearGradient(listOf(Color(0xFF0B6FD8), Color(0xFF00B295)))
    val Family = Brush.linearGradient(listOf(Color(0xFFFFB02E), Color(0xFFFF6F3D)))
    val Outdoor= Brush.linearGradient(listOf(Color(0xFF0E6B4F), Color(0xFF00B295), Color(0xFF9BD86F)))
    val Craft  = Brush.linearGradient(listOf(Color(0xFF7A4B2A), Color(0xFFC88A4E), Color(0xFFFFB02E)))
    val Tech   = Brush.linearGradient(listOf(Color(0xFF14101F), Color(0xFF3B2E7A), Color(0xFF00B295)))
    val Shop   = Brush.linearGradient(listOf(Color(0xFFB429A8), Color(0xFFFF6F91)))

    fun of(key: String): Brush = when (key) {
        "food" -> Food; "music" -> Music; "sport" -> Sport; "family" -> Family
        "outdoor" -> Outdoor; "craft" -> Craft; "tech" -> Tech; else -> Shop
    }
}

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    secondary = Marigold,
    onSecondary = Ink,
    tertiary = Hibiscus,
    onTertiary = Color.White,
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Cream2,
    onSurfaceVariant = Mute,
    outline = Line,
    error = Hibiscus
)

private val DarkColors = darkColorScheme(
    primary = Marigold,
    onPrimary = Ink,
    secondary = Marigold,
    tertiary = Hibiscus,
    background = Ink,
    onBackground = Color.White,
    surface = Ink2,
    onSurface = Color.White,
    surfaceVariant = Ink3,
    onSurfaceVariant = Color(0xFFA79DBE),
    outline = Color(0x1AFFFFFF)
)

/**
 * Type scale. Swap [FontFamily.Default] for Bricolage Grotesque / Plus Jakarta Sans
 * by dropping the TTFs into res/font and setting them here — everything else follows.
 */
val WeekendType = Typography(
    displayLarge = TextStyle(fontSize = 34.sp, lineHeight = 37.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp),
    headlineLarge = TextStyle(fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.7).sp),
    headlineMedium = TextStyle(fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 13.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal, color = Mute),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    // "eyebrow" — the mono-ish utility label used for dates, codes, section markers
    labelSmall = TextStyle(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp)
)

object Dims {
    val gutter = 20.dp
    val radius = 18.dp
    val radiusSm = 12.dp
}

@Composable
fun WeekendTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = WeekendType,
        content = content
    )
}
