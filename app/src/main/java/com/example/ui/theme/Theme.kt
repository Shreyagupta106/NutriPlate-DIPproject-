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
    primary = BentoPurpleContainer,
    onPrimary = BentoOnPurpleContainer,
    primaryContainer = BentoPurplePrimary,
    onPrimaryContainer = BentoPurpleContainer,
    secondary = BentoBlueContainer,
    onSecondary = BentoOnBlueContainer,
    secondaryContainer = Color(0xFF334155),
    onSecondaryContainer = BentoBlueContainer,
    tertiary = Color(0xFFD0BCFF),
    background = DarkSlateBg,
    surface = CardDarkBg,
    onBackground = Color(0xFFF4EFF4),
    onSurface = Color(0xFFF4EFF4)
)

private val LightColorScheme = lightColorScheme(
    primary = BentoPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = BentoPurpleContainer,
    onPrimaryContainer = BentoOnPurpleContainer,
    secondary = BentoBlueContainer,
    onSecondary = BentoOnBlueContainer,
    secondaryContainer = BentoSecondarySurface,
    onSecondaryContainer = Color(0xFF1C1B1F),
    tertiary = BentoRedContainer,
    background = SoftWhiteBg,
    surface = CardLightBg,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

@Composable
fun NutriPlateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to maintain our brand emerald identity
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

