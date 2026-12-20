package hr.kvit.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

data class KvitExtraColors(
    val positive: Color,
    val negative: Color,
    val heroContainer: Color,
    val onHeroContainer: Color
)

val LocalKvitColors = staticCompositionLocalOf {
    KvitExtraColors(PositiveGreen, NegativeRed, HeroSand, HeroSandText)
}

val MaterialTheme.kvitColors: KvitExtraColors
    @Composable get() = LocalKvitColors.current

private val LightColors = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = HeroSand,
    onPrimaryContainer = HeroSandText,
    secondary = AvatarPeachText,
    onSecondary = Color.White,
    secondaryContainer = AvatarPeach,
    onSecondaryContainer = AvatarPeachText,
    tertiary = PositiveGreen,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = BrownText,
    surface = Color.White,
    onSurface = BrownText,
    surfaceVariant = PeachTint,
    onSurfaceVariant = MutedBrown,
    surfaceTint = CoralPrimary,
    outline = PeachBorder,
    outlineVariant = PeachLine,
    error = NegativeRed,
    onError = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = PeachTint
)

private val DarkColors = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = Color(0xFF4A1A0C),
    primaryContainer = HeroSandText,
    onPrimaryContainer = HeroSand,
    secondary = AvatarPeach,
    onSecondary = AvatarPeachText,
    secondaryContainer = AvatarPeachText,
    onSecondaryContainer = AvatarPeach,
    tertiary = PositiveGreenDark,
    onTertiary = Color(0xFF00391F),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkMuted,
    surfaceTint = CoralPrimaryDark,
    outline = DarkLine,
    outlineVariant = DarkLine,
    error = NegativeRedDark,
    onError = Color(0xFF4A0A0D),
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkSurfaceHigh
)

private val LightExtra = KvitExtraColors(PositiveGreen, NegativeRed, HeroSand, HeroSandText)
private val DarkExtra = KvitExtraColors(PositiveGreenDark, NegativeRedDark, HeroSandText, HeroSand)

@Composable
fun KvitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    CompositionLocalProvider(LocalKvitColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KvitTypography,
            shapes = KvitShapes,
            content = content
        )
    }
}
