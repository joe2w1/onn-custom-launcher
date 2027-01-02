package com.joe2w1.onnlauncher.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

/** TV-safe area: keeps content clear of overscan on older TVs (5% horizontal/vertical). */
object Overscan {
    val Horizontal = 48.dp
    val Vertical = 27.dp
}

private val LauncherColorScheme = darkColorScheme(
    primary = LauncherColors.Accent,
    onPrimary = LauncherColors.OnAccent,
    background = LauncherColors.Background,
    onBackground = LauncherColors.OnBackground,
    surface = LauncherColors.Surface,
    onSurface = LauncherColors.OnBackground,
    surfaceVariant = LauncherColors.SurfaceVariant,
    onSurfaceVariant = LauncherColors.OnSurfaceMuted,
    border = LauncherColors.Accent,
)

@Composable
fun LauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LauncherColorScheme, typography = LauncherTypography, content = content)
}
