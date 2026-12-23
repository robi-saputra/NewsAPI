package robi.saputra.newsapi.core.designsystem.component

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
import robi.saputra.newsapi.app.navigation.TopLevelDestination
import robi.saputra.newsapi.core.common.UiState
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

@RunWith(AndroidJUnit4::class)
class DesignSystemComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun newsBottomBar_showsLabelOnlyForSelectedTabAndExposesContentDescriptions() {
        var clicked: TopLevelDestination? = null
        composeRule.setContent {
            NewsAPITheme {
                NewsBottomBar(
                    destinations = TopLevelDestination.entries,
                    selectedDestination = TopLevelDestination.HOME,
                    onDestinationSelected = { clicked = it },
                )
            }
        }
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("History").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Bookmark").performClick()
        assertEquals(TopLevelDestination.BOOKMARK, clicked)
    }

    @Test
    fun articleCardAndNewsItemCard_renderWithBlankImageUrl() {
        composeRule.setContent {
            NewsAPITheme {
                ArticleCard(
                    uiState = UiState.Success(
                        UiArticleCard(
                            title = "AI-created images lose US copyrights",
                            imageUrl = "   ",
                            source = "CNBCTV18",
                            publishedAt = "1 day ago",
                            category = "Technology",
                        ),
                    ),
                    onClick = {},
                )
                NewsItemCard(
                    uiState = UiState.Success(
                        UiNewsItemCard(
                            id = "1",
                            title = "Stolen images scam story",
                            imageUrl = null,
                            source = "BBC",
                            publishedAt = "7 hrs ago",
                        ),
                    ),
                    onClick = {},
                )
            }
        }
        composeRule.onNodeWithText("Technology").assertIsDisplayed()
        composeRule.onNodeWithText("BBC · 7 hrs ago").assertIsDisplayed()
    }
}
