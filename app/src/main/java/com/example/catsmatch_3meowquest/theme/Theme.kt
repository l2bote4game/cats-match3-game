package com.example.catsmatch_3meowquest.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary          = NeonPurple,
    onPrimary        = BackgroundDeep,
    primaryContainer = BackgroundSurface,
    secondary        = NeonBlue,
    onSecondary      = BackgroundDeep,
    tertiary         = NeonPink,
    background       = BackgroundDeep,
    onBackground     = TextPrimary,
    surface          = BackgroundSurface,
    onSurface        = TextPrimary,
    surfaceVariant   = GlassTint,
    onSurfaceVariant = TextSecondary,
    outline          = DividerColor,
    error            = NeonRed,
)

@Composable
fun CATSMatch3MeowQuestTheme(
    content: @Composable () -> Unit,
) {
    // Always dark — matches our Neon Dark aesthetic
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = Typography,
        content     = content,
    )
}
