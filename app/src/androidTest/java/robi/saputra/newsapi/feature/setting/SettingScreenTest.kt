package robi.saputra.newsapi.feature.setting

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

@RunWith(AndroidJUnit4::class)
class SettingScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun darkThemeSwitch_showsCurrentChoiceAndReportsToggle() {
        var selectedDarkTheme: Boolean? = null
        composeRule.setContent {
            NewsAPITheme(darkTheme = false) {
                SettingScreen(
                    darkTheme = false,
                    onThemeChanged = { selectedDarkTheme = it },
                )
            }
        }

        composeRule.onNodeWithText("Light").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Dark theme").performClick()

        assertEquals(true, selectedDarkTheme)
    }

    @Test
    fun appearanceLabel_isClickableAndTogglesTheme() {
        var selectedDarkTheme: Boolean? = null
        composeRule.setContent {
            NewsAPITheme(darkTheme = false) {
                SettingScreen(
                    darkTheme = false,
                    onThemeChanged = { selectedDarkTheme = it },
                )
            }
        }

        composeRule.onNodeWithText("Appearance")
            .assertHasClickAction()
            .performClick()

        assertEquals(true, selectedDarkTheme)
    }
}
