package robi.saputra.newsapi.app.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

@RunWith(AndroidJUnit4::class)
class NewsAppNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun newsApp_navigatesAcrossAllFourBottomTabsAndHeaderBookmarkAction() {
        composeRule.setContent {
            NewsAPITheme {
                NewsApp()
            }
        }
        composeRule.onNodeWithText("Good Morning").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("History").performClick()
        composeRule.onNodeWithText("Reading History").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Bookmark").performClick()
        composeRule.onNodeWithText("Saved Bookmarks").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Setting").performClick()
        composeRule.onNodeWithText("App Settings").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Home").performClick()
        composeRule.onNodeWithContentDescription("Bookmarks").performClick()
        composeRule.onNodeWithText("Saved Bookmarks").assertIsDisplayed()
    }

    @Test
    fun newsApp_restoresSelectedTopicWhenReturningToHome() {
        composeRule.setContent {
            NewsAPITheme {
                NewsApp()
            }
        }
        composeRule.onNodeWithText("Sports").performClick()
        composeRule.onNodeWithText("Champions League semi-final delivers an instant classic in Madrid")
            .assertIsDisplayed()

        composeRule.onNodeWithContentDescription("History").performClick()
        composeRule.onNodeWithContentDescription("Home").performClick()
        composeRule.onNodeWithText("Champions League semi-final delivers an instant classic in Madrid")
            .assertIsDisplayed()
    }
}
