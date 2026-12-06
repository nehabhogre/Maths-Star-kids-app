package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MathStarColors(
    val isDark: Boolean,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val skyEnd: Color,
    val cloudColor: Color,
    val cardSurface: Color,
    val cardSubtleSurface: Color,
    val cardBorder: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val purpleAccent: Color,
    val purpleSoft: Color,
    val yellowSoft: Color,
    val pinkSoft: Color,
    val blueSoft: Color,
    val orangeSoft: Color,
    val greenSoft: Color,
    val royalSoft: Color,
    val tealSoft: Color,
    val plumSoft: Color,
    val correctBg: Color,
    val correctText: Color,
    val wrongBg: Color,
    val wrongText: Color,
    val ringTrack: Color,
    val optionDefaultBg: Color,
    val lockedCardBg: Color
)

private val LightMathStarColors = MathStarColors(
    isDark = false,
    skyTop = SkyLavenderTop.copy(alpha = 0.72f),
    skyMid = SkyLavenderMid.copy(alpha = 0.55f),
    skyBottom = SkyLavenderBottom,
    skyEnd = Color(0xFFFDFBFF),
    cloudColor = Color.White.copy(alpha = 0.45f),
    cardSurface = CardWhite,
    cardSubtleSurface = Color(0xFFF9F6FF),
    cardBorder = CardBorderLavender,
    inkPrimary = DeepInk,
    inkSecondary = SoftInk,
    purpleAccent = StarPurple,
    purpleSoft = StarPurpleLight,
    yellowSoft = StarYellowSoft,
    pinkSoft = CoralPinkSoft,
    blueSoft = SkyBlueSoft,
    orangeSoft = SunsetOrangeSoft,
    greenSoft = MintGreenSoft,
    royalSoft = RoyalBlueSoft,
    tealSoft = TealSoft,
    plumSoft = PlumSoft,
    correctBg = CorrectGreenBg,
    correctText = Color(0xFF146C38),
    wrongBg = WrongOrangeBg,
    wrongText = Color(0xFFB3261E),
    ringTrack = Color(0xFFE7DEFF),
    optionDefaultBg = Color(0xFFF6F2FF),
    lockedCardBg = Color(0xFFF6F3FC)
)

private val DarkMathStarColors = MathStarColors(
    isDark = true,
    skyTop = NightSkyTop,
    skyMid = NightSkyMid,
    skyBottom = NightSkyBottom,
    skyEnd = Color(0xFF0A0816),
    cloudColor = Color(0xFF493E85).copy(alpha = 0.28f),
    cardSurface = NightCardSurface,
    cardSubtleSurface = NightCardElevated,
    cardBorder = NightCardBorder,
    inkPrimary = MoonlightInk,
    inkSecondary = MoonlightSoftInk,
    purpleAccent = StarPurpleBright,
    purpleSoft = Color(0xFF2E2656),
    yellowSoft = StarYellowNightSoft,
    pinkSoft = CoralPinkNightSoft,
    blueSoft = SkyBlueNightSoft,
    orangeSoft = SunsetOrangeNightSoft,
    greenSoft = MintGreenNightSoft,
    royalSoft = RoyalBlueNightSoft,
    tealSoft = TealNightSoft,
    plumSoft = PlumNightSoft,
    correctBg = CorrectGreenNightBg,
    correctText = Color(0xFF7AF0A8),
    wrongBg = WrongOrangeNightBg,
    wrongText = Color(0xFFFF9E91),
    ringTrack = Color(0xFF2F2A54),
    optionDefaultBg = NightCardElevated,
    lockedCardBg = Color(0xFF191630)
)

val LocalMathStarColors = staticCompositionLocalOf { LightMathStarColors }

object MathStarTheme {
    val colors: MathStarColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMathStarColors.current
}

private val MathStarLightColorScheme = lightColorScheme(
    primary = StarPurple,
    onPrimary = Color.White,
    primaryContainer = StarPurpleLight,
    onPrimaryContainer = StarPurpleDark,
    secondary = CoralPink,
    onSecondary = Color.White,
    secondaryContainer = CoralPinkSoft,
    onSecondaryContainer = Color(0xFF8C1642),
    tertiary = StarYellow,
    onTertiary = DeepInk,
    tertiaryContainer = StarYellowSoft,
    onTertiaryContainer = Color(0xFF7C4D00),
    background = SkyLavenderBottom,
    onBackground = DeepInk,
    surface = CardWhite,
    onSurface = DeepInk,
    surfaceVariant = Color(0xFFF3EEFF),
    onSurfaceVariant = SoftInk,
    outline = CardBorderLavender,
    error = WrongOrange,
    onError = Color.White,
    errorContainer = WrongOrangeBg,
    onErrorContainer = Color(0xFF9E2514)
)

private val MathStarDarkColorScheme = darkColorScheme(
    primary = StarPurpleBright,
    onPrimary = Color(0xFF1A0F3B),
    primaryContainer = Color(0xFF2E2656),
    onPrimaryContainer = MoonlightInk,
    secondary = CoralPink,
    onSecondary = Color.White,
    secondaryContainer = CoralPinkNightSoft,
    onSecondaryContainer = Color(0xFFFFC1D4),
    tertiary = StarYellow,
    onTertiary = Color(0xFF261900),
    tertiaryContainer = StarYellowNightSoft,
    onTertiaryContainer = Color(0xFFFFE082),
    background = NightSkyBottom,
    onBackground = MoonlightInk,
    surface = NightCardSurface,
    onSurface = MoonlightInk,
    surfaceVariant = NightCardElevated,
    onSurfaceVariant = MoonlightSoftInk,
    outline = NightCardBorder,
    error = WrongOrange,
    onError = Color.White,
    errorContainer = WrongOrangeNightBg,
    onErrorContainer = Color(0xFFFFB4AB)
)

val MathStarShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun MathStarKidsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MathStarDarkColorScheme else MathStarLightColorScheme
    val extraColors = if (darkTheme) DarkMathStarColors else LightMathStarColors

    CompositionLocalProvider(LocalMathStarColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MathStarShapes,
            content = content
        )
    }
}
