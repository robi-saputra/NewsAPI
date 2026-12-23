package robi.saputra.newsapi.core.designsystem.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePreferenceTest {
    @Test
    fun resolveDarkTheme_usesSavedChoiceWhenPresent() {
        assertTrue(resolveDarkTheme(savedDarkTheme = true, systemDarkTheme = false))
        assertFalse(resolveDarkTheme(savedDarkTheme = false, systemDarkTheme = true))
    }

    @Test
    fun resolveDarkTheme_followsSystemWhenNoChoiceIsSaved() {
        assertTrue(resolveDarkTheme(savedDarkTheme = null, systemDarkTheme = true))
        assertFalse(resolveDarkTheme(savedDarkTheme = null, systemDarkTheme = false))
    }
}
