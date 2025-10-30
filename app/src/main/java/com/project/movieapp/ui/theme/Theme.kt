package com.project.movieapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MovieAppColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = DarkBlue,
    primaryContainer = DeepBlue,
    onPrimaryContainer = TextPrimary,
    
    secondary = LightBlue,
    onSecondary = TextPrimary,
    secondaryContainer = MidnightBlue,
    onSecondaryContainer = TextPrimary,
    
    tertiary = SkyBlue,
    onTertiary = DarkBlue,
    
    background = DarkBlue,
    onBackground = TextPrimary,
    
    surface = NavyBlue,
    onSurface = TextPrimary,
    surfaceVariant = CardBackground,
    onSurfaceVariant = TextSecondary,
    
    error = ErrorRed,
    onError = Color.White,
    
    outline = LightBlue,
    outlineVariant = DeepBlue
)

@Composable
fun MovieAppTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = NavyBlue.toArgb()
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = MovieAppColorScheme,
        typography = Typography,
        content = content
    )
}