package robi.saputra.newsapi.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_rendersMockupSectionsAndSupportsTopicAndSearchFiltering() {
        var bookmarkHeaderClicked = false
        composeRule.setContent {
            NewsAPITheme {
                HomeRoute(
                    onNavigateToBookmarks = { bookmarkHeaderClicked = true },
                )
            }
        }
        composeRule.onNodeWithText("Good Morning").assertIsDisplayed()
        composeRule.onNodeWithText("Your daily dose of news.").assertIsDisplayed()
        composeRule.onNodeWithText("Hottest News").assertIsDisplayed()
        composeRule.onNodeWithText("Topics").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Bookmarks").performClick()
        assertTrue(bookmarkHeaderClicked)

        composeRule.onNodeWithText("Search \"Sports\"").performTextInput("zzzz-no-match")
        composeRule.onNodeWithText("No articles found").assertIsDisplayed()
    }

    @Test
    fun homeScreen_feedBookmarkCanBeToggled() {
        composeRule.setContent {
            NewsAPITheme {
                HomeRoute(onNavigateToBookmarks = {})
            }
        }
        composeRule.onAllNodesWithContentDescription("Add bookmark")[0].performClick()
        composeRule.onNodeWithContentDescription("Remove bookmark").assertIsDisplayed()
    }

    @Test
    fun homeScreen_matchingSearchFindsSportsAcrossTopicsAndTopicSelectionFiltersFeed() {
        composeRule.setContent {
            NewsAPITheme {
                HomeRoute(onNavigateToBookmarks = {})
            }
        }
        composeRule.onNodeWithText("Sports").performClick()
        composeRule.onNodeWithText("Champions League semi-final delivers an instant classic in Madrid")
            .assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Clear search").assertDoesNotExist()
        composeRule.onNodeWithText("Search \"Sports\"").performTextInput("world")
        composeRule.onNodeWithText("The woman whose stolen images were used to scam men out of thousands")
            .assertIsDisplayed()
    }
}
