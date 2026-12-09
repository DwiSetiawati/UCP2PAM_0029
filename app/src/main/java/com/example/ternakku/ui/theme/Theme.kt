package com.example.ternakku.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Green80,
    primaryContainer = GreenContainer80,
    onPrimaryContainer = OnGreenContainer80,
    secondary = GreenGrey80,
    secondaryContainer = GreenGreyContainer80,
    tertiary = Wheat80,
    tertiaryContainer = WheatContainer80,
    background = Background80,
    surface = Background80,
    surfaceVariant = SurfaceVariant80
)

private val LightColorScheme = lightColorScheme(
    primary = Green40,
    primaryContainer = GreenContainer40,
    onPrimaryContainer = OnGreenContainer40,
    secondary = GreenGrey40,
    secondaryContainer = GreenGreyContainer40,
    tertiary = Wheat40,
    tertiaryContainer = WheatContainer40,
    background = Background40,
    surface = Background40,
    surfaceVariant = SurfaceVariant40,
    surfaceContainerHighest = SurfaceVariant40
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color dimatikan agar warna aplikasi konsisten (tema hijau)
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
