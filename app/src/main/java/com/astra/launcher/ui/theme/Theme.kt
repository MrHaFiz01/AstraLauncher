package com.astra.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext

private val AstraDarkColorScheme = darkColorScheme(
    primary = AstraColors.Primary,
    onPrimary = Color.White,
    primaryContainer = AstraColors.PrimaryVariant,
    onPrimaryContainer = Color.White,
    secondary = AstraColors.Secondary,
    onSecondary = Color.Black,
    secondaryContainer = AstraColors.SecondaryVariant,
    onSecondaryContainer = Color.White,
    tertiary = AstraColors.Accent,
    onTertiary = Color.Black,
    background = AstraColors.Background,
    onBackground = AstraColors.TextPrimary,
    surface = AstraColors.Surface,
    onSurface = AstraColors.TextPrimary,
    surfaceVariant = AstraColors.SurfaceVariant,
    onSurfaceVariant = AstraColors.TextSecondary,
    error = AstraColors.Error,
    onError = Color.White,
    outline = AstraColors.TextTertiary,
    outlineVariant = AstraColors.Card,
    scrim = AstraColors.Scrim
)

@Composable
fun AstraTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current

    SideEffect {
        (context as? ComponentActivity)?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
    }

    MaterialTheme(
        colorScheme = AstraDarkColorScheme,
        typography = AstraTypography,
        content = content
    )
}
