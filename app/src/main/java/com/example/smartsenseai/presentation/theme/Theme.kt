package com.example.smartsenseai.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Light color scheme ─────────────────────────────────────────────────────
private val LightColors = lightColorScheme(
    primary                = PrimaryLight,
    onPrimary              = OnPrimaryLight,
    primaryContainer       = PrimaryContainerLight,
    onPrimaryContainer     = OnPrimaryContainerLight,
    secondary              = Secondary,
    onSecondary            = OnSecondary,
    secondaryContainer     = SecondaryContainerLight,
    onSecondaryContainer   = OnSecondaryContainerLight,
    surface                = SurfaceLight,
    onSurface              = Color(0xFF1C1B1F),
    background             = SurfaceLight,
    onBackground           = Color(0xFF1C1B1F),
    surfaceVariant         = Color(0xFFE7E0EC),
    onSurfaceVariant       = Color(0xFF49454F),
    outline                = Color(0xFF79747E),
    outlineVariant         = Color(0xFFCAC4D0),
)

// ── Dark color scheme ──────────────────────────────────────────────────────
private val DarkColors = darkColorScheme(
    primary                = Primary,
    onPrimary              = OnPrimary,
    primaryContainer       = PrimaryContainerDark,       // dark blue — text will be light
    onPrimaryContainer     = OnPrimaryContainerDark,     // light blue text
    secondary              = Secondary,
    onSecondary            = OnSecondary,
    secondaryContainer     = SecondaryContainerDark,     // dark teal
    onSecondaryContainer   = OnSecondaryContainerDark,   // light cyan text
    surface                = SurfaceDark,
    onSurface              = Color(0xFFE6E1E5),
    background             = SurfaceDark,
    onBackground           = Color(0xFFE6E1E5),
    surfaceVariant         = Color(0xFF2B2B2B),
    onSurfaceVariant       = Color(0xFFCAC4D0),
    outline                = Color(0xFF938F99),
    outlineVariant         = Color(0xFF49454F),
)

@Composable
fun SmartSenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,     // disabled so manual toggle always works
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else      -> LightColors
    }

    // Sync status bar icon tint with theme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view)
                    .isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = SmartSenseTypography,
        content     = content
    )
}
