package robi.saputra.newsapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import robi.saputra.newsapi.app.navigation.NewsApp
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme
import robi.saputra.newsapi.core.designsystem.theme.resolveDarkTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = getSharedPreferences(THEME_PREFERENCES, MODE_PRIVATE)
        val savedTheme = preferences.all[THEME_DARK_KEY] as? Boolean
        setContent {
            var selectedDarkTheme by remember { mutableStateOf(savedTheme) }
            val darkTheme = resolveDarkTheme(
                savedDarkTheme = selectedDarkTheme,
                systemDarkTheme = isSystemInDarkTheme(),
            )
            NewsAPITheme(darkTheme = darkTheme) {
                NewsApp(
                    darkTheme = darkTheme,
                    onThemeChanged = { isDark ->
                        preferences.edit().putBoolean(THEME_DARK_KEY, isDark).apply()
                        selectedDarkTheme = isDark
                    },
                )
            }
        }
    }

    private companion object {
        const val THEME_PREFERENCES = "news_api_preferences"
        const val THEME_DARK_KEY = "dark_theme"
    }
}
