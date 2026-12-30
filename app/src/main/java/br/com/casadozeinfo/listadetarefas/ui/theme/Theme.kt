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
    primary = Color(0xFF1E6FE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E6FF),
    onPrimaryContainer = Color(0xFF0B2A5B),
    secondary = Color(0xFF10428F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3EDFF),
    onSecondaryContainer = Color(0xFF0B2A5B),
    tertiary = Color(0xFFFF8A1F),
    onTertiary = Color(0xFF07142E),
    background = Color(0xFFF4F7FC),
    onBackground = Color(0xFF0B2A5B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B2A5B),
    surfaceVariant = Color(0xFFE8EFFA),
    onSurfaceVariant = Color(0xFF4F6285),
    error = Color(0xFFA4433D),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF601410),
    outline = Color(0xFF8FA6C9),
    outlineVariant = Color(0xFFC9D7EE),
    // Fundos de janelas, menus e cartões; sem eles o Material usa tons lilás.
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFE),
    surfaceContainer = Color(0xFFF1F5FC),
    surfaceContainerHigh = Color(0xFFEAF0FA),
    surfaceContainerHighest = Color(0xFFE2EAF7)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF5AA2FF),
    onPrimary = Color(0xFF07142E),
    primaryContainer = Color(0xFF10428F),
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = Color(0xFFC9D7EE),
    onSecondary = Color(0xFF0B2A5B),
    secondaryContainer = Color(0xFF17376B),
    onSecondaryContainer = Color(0xFFD6E6FF),
    tertiary = Color(0xFFFF8A1F),
    onTertiary = Color(0xFF07142E),
    background = Color(0xFF07142E),
    onBackground = Color(0xFFD6E6FF),
    surface = Color(0xFF0C1D3F),
    onSurface = Color(0xFFD6E6FF),
    surfaceVariant = Color(0xFF142B52),
    onSurfaceVariant = Color(0xFF8FA6C9),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF5C2320),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF3D5782),
    outlineVariant = Color(0xFF263F69),
    surfaceContainerLowest = Color(0xFF050E21),
    surfaceContainerLow = Color(0xFF0A1937),
    surfaceContainer = Color(0xFF0E2144),
    surfaceContainerHigh = Color(0xFF132950),
    surfaceContainerHighest = Color(0xFF19325D)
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
