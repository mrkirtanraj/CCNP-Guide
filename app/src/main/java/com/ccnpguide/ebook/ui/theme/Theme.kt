package com.ccnpguide.ebook.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = DeepNavy,
    secondary = TealAccent,
    onSecondary = Color.White,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = AmberPro,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF451A03),
    background = WarmPaperBg,
    onBackground = InkText,
    surface = WarmPaperBg,
    onSurface = InkText,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedSlateText,
    surfaceContainerLowest = PureCardLight,
    surfaceContainerLow = PureCardLight,
    surfaceContainer = Color(0xFFF3F0E8),
    surfaceContainerHigh = WarmSurfaceVariant,
    outline = SubtleOutlineLight,
    error = ErrorRedLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltBright,
    onPrimary = DeepNavy,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = CobaltContainerLight,
    secondary = TealBright,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = TealContainerLight,
    tertiary = AmberBright,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberContainerLight,
    background = MidnightBg,
    onBackground = ChalkText,
    surface = MidnightBg,
    onSurface = ChalkText,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = MutedChalkText,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = MidnightCard,
    surfaceContainer = MidnightCard,
    surfaceContainerHigh = MidnightElevated,
    outline = SubtleOutlineDark,
    error = ErrorRedDark
)

val CcnpShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CcnpGuideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CcnpTypography,
        shapes = CcnpShapes,
        content = content
    )
}
