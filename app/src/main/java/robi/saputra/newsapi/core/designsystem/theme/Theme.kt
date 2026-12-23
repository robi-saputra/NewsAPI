package robi.saputra.newsapi.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

internal fun resolveDarkTheme(
    savedDarkTheme: Boolean?,
    systemDarkTheme: Boolean,
): Boolean = savedDarkTheme ?: systemDarkTheme

private val LightColorScheme: ColorScheme = lightColorScheme(
    primary = NewsInk,
    onPrimary = NewsSurface,
    primaryContainer = NewsSurfaceVariant,
    onPrimaryContainer = NewsInk,
    secondary = NewsSubtleInk,
    onSecondary = NewsSurface,
    secondaryContainer = NewsSurfaceVariant,
    onSecondaryContainer = NewsInk,
    tertiary = NewsSubtleInk,
    onTertiary = NewsSurface,
    background = NewsBackground,
    onBackground = NewsInk,
    surface = NewsSurface,
    onSurface = NewsInk,
    surfaceVariant = NewsSurfaceVariant,
    onSurfaceVariant = NewsSubtleInk,
    outline = NewsOutline,
    outlineVariant = NewsOutline,
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
)

private val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = NewsInkNight,
    onPrimary = Color(0xFF18181B),
    primaryContainer = NewsSurfaceVariantNight,
    onPrimaryContainer = NewsInkNight,
    secondary = NewsSubtleInkNight,
    onSecondary = Color(0xFF18181B),
    secondaryContainer = NewsSurfaceVariantNight,
    onSecondaryContainer = NewsInkNight,
    tertiary = NewsSubtleInkNight,
    onTertiary = Color(0xFF18181B),
    background = NewsBackgroundNight,
    onBackground = NewsInkNight,
    surface = NewsSurfaceNight,
    onSurface = NewsInkNight,
    surfaceVariant = NewsSurfaceVariantNight,
    onSurfaceVariant = NewsSubtleInkNight,
    outline = NewsOutlineNight,
    outlineVariant = NewsOutlineNight,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFECACA),
)

@Composable
fun NewsAPITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color stays opt-in so the neutral news palette is the default look.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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
        content = content,
    )
}
