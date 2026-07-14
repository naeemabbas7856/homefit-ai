package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Custom Premium Dark Color Scheme with true AMOLED Black background
private val AmoledDarkColorScheme = darkColorScheme(
    primary = NeonGreenPrimary,
    secondary = NeonGreenSecondary,
    tertiary = DeepEmerald,
    background = PureBlack,
    surface = DarkCharcoal,
    surfaceVariant = CardBackground,
    onPrimary = PureBlack,
    onSecondary = PureBlack,
    onTertiary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextPrimary,
    outline = TextSecondary,
    error = StatusError
)

@Composable
fun HomeFitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We enforce Dark AMOLED theme by default as per elite design specifications.
    // If the user explicitly changes to standard light/dark, we can adapt, but for now we deliver the premium Dark AMOLED default.
    val colorScheme = AmoledDarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            // Since we are strictly using AMOLED Black theme, we want status/nav bar light labels
            windowInsetsController.isAppearanceLightStatusBars = false
            windowInsetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
