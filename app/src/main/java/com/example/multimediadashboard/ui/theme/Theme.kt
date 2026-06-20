package com.pkg.multimediadashboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Car dashboard always uses a dark theme
private val CarColorScheme = darkColorScheme(
    primary          = CarCyan,
    onPrimary        = CarBackground,
    secondary        = CarOrange,
    onSecondary      = CarBackground,
    tertiary         = CarPurple,
    background       = CarBackground,
    onBackground     = CarOnBackground,
    surface          = CarSurface,
    onSurface        = CarOnSurface,
    surfaceVariant   = CarSurfaceVariant,
    onSurfaceVariant = CarOnSurface,
    error            = CarRed,
)

@Composable
fun MultimediaDashboardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CarColorScheme,
        typography  = Typography,
        content     = content
    )
}
