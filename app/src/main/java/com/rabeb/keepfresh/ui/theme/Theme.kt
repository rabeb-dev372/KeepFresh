package com.rabeb.keepfresh.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = BrandContainer,
    onPrimaryContainer = OnBrandContainer,
    secondary = InkSoft,
    onSecondary = Color.White,
    background = AppBackground,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = BrandContainer,
    onSurfaceVariant = InkSoft,
    outline = OutlineGray,
    error = Danger,
    onError = Color.White,
    errorContainer = DangerContainer,
    onErrorContainer = Danger
)

// Thème sombre simple, à peaufiner plus tard
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7BD9A1),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF1E5A3A),
    onPrimaryContainer = Color(0xFFDDEFE3),
    background = Color(0xFF121A15),
    onBackground = Color(0xFFE4EAE6),
    surface = Color(0xFF1C2820),
    onSurface = Color(0xFFE4EAE6),
    surfaceVariant = Color(0xFF26332B),
    onSurfaceVariant = Color(0xFFC3CCC6)
)

@Composable
fun KeepFreshTheme(
    darkTheme: Boolean = false,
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
        typography = Typography,
        content = content
    )
}