package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ToySunny,
    onPrimary = ToyInk,
    primaryContainer = ToyBlue,
    onPrimaryContainer = Color.White,
    secondary = NbFiveCyan,
    onSecondary = ToyInk,
    tertiary = NbEightPink,
    background = Color(0xFF0B132B),
    surface = ToySurfaceDark,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = ToyOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = ToyBlue,
    onPrimary = Color.White,
    primaryContainer = ToyBlueContainer,
    onPrimaryContainer = ToyInk,
    secondary = NbFourGreen,
    onSecondary = Color.White,
    tertiary = NbTwoOrange,
    onTertiary = Color.White,
    background = ToyCream,
    surface = ToySurfaceLight,
    onSurface = ToyInk,
    surfaceVariant = Color(0xFFEFF6FF),
    onSurfaceVariant = Color(0xFF334155),
    outline = ToyOutline
)

@Composable
fun BlockPlayTheme(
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
        typography = Typography,
        content = content
    )
}
