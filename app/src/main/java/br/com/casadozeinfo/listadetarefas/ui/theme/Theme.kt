package br.com.casadozeinfo.listadetarefas.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF32544C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD5E8E2),
    onPrimaryContainer = Color(0xFF132E27),
    secondary = Color(0xFF4F635B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEBF2ED),
    onSecondaryContainer = Color(0xFF20302C),
    background = Color(0xFFF5F8F5),
    onBackground = Color(0xFF20302C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF20302C),
    surfaceVariant = Color(0xFFEBF2ED),
    onSurfaceVariant = Color(0xFF667770),
    error = Color(0xFFA4433D),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF601410),
    outline = Color(0xFFC4D1CA),
    outlineVariant = Color(0xFFD5E0DA),
    // Fundos de janelas, menus e cartões; sem eles o Material usa tons lilás.
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7FAF8),
    surfaceContainer = Color(0xFFF2F6F3),
    surfaceContainerHigh = Color(0xFFEDF3EF),
    surfaceContainerHighest = Color(0xFFE6EEE9)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9ACBBF),
    onPrimary = Color(0xFF0A372E),
    primaryContainer = Color(0xFF1E443C),
    onPrimaryContainer = Color(0xFFD5E8E2),
    secondary = Color(0xFFB5C9C0),
    onSecondary = Color(0xFF21342D),
    secondaryContainer = Color(0xFF2A3B34),
    onSecondaryContainer = Color(0xFFEBF2ED),
    background = Color(0xFF111815),
    onBackground = Color(0xFFE3ECE7),
    surface = Color(0xFF19221E),
    onSurface = Color(0xFFE3ECE7),
    surfaceVariant = Color(0xFF24302B),
    onSurfaceVariant = Color(0xFFA3B4AC),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF5C2320),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF3E4D46),
    outlineVariant = Color(0xFF34423C),
    surfaceContainerLowest = Color(0xFF0C120F),
    surfaceContainerLow = Color(0xFF17201C),
    surfaceContainer = Color(0xFF1B2520),
    surfaceContainerHigh = Color(0xFF212C27),
    surfaceContainerHighest = Color(0xFF2B3731)
)

@Composable
fun ListaDeTarefasTheme(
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
        content = content
    )
}
