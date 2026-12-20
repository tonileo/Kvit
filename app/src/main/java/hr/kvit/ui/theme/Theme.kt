package hr.kvit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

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

@Composable
fun KvitTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalKvitColors provides KvitExtraColors(PositiveGreen, NegativeRed, HeroSand, HeroSandText)) {
        MaterialTheme(
            colorScheme = LightColors,
            typography = KvitTypography,
            shapes = KvitShapes,
            content = content
        )
    }
}
