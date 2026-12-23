package robi.saputra.newsapi.feature.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import robi.saputra.newsapi.app.navigation.NewsDetailRouteData
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

@RunWith(AndroidJUnit4::class)
class NewsDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun detailScreen_keepsTitleAndBookmarkAndDisablesJavascriptInWebView() {
        var javascriptEnabled = true
        composeRule.setContent {
            NewsAPITheme {
                NewsDetailScreen(
                    data = NewsDetailRouteData(
                        title = "Headline detail",
                        imageUrl = null,
                        source = "Example News",
                        publishedAt = "Dec 23, 2026",
                        description = "Article summary",
                        articleUrl = "https://example.com/story",
                    ),
                    isBookmarked = false,
                    onBack = {},
                    onToggleBookmark = {},
                    onWebViewCreated = { javascriptEnabled = it.settings.javaScriptEnabled },
                    onBackAvailabilityChanged = {},
                )
            }
        }

        composeRule.onNodeWithText("Headline detail").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Add bookmark").assertIsDisplayed()
        composeRule.onNodeWithText("Article summary").assertDoesNotExist()
        composeRule.onNodeWithText("Read full story").assertDoesNotExist()
        composeRule.runOnIdle {
            assertFalse(javascriptEnabled)
        }
    }

    @Test
    fun detailScreen_keepsTitleForUnsafeArticleUrl() {
        composeRule.setContent {
            NewsAPITheme {
                NewsDetailScreen(
                    data = NewsDetailRouteData(
                        title = "Headline detail",
                        imageUrl = null,
                        source = "Example News",
                        publishedAt = "Dec 23, 2026",
                        description = null,
                        articleUrl = "javascript:alert(1)",
                    ),
                    isBookmarked = false,
                    onBack = {},
                    onToggleBookmark = {},
                    onWebViewCreated = {},
                    onBackAvailabilityChanged = {},
                )
            }
        }

        composeRule.onNodeWithText("Headline detail").assertIsDisplayed()
        composeRule.onNodeWithText("Read full story").assertDoesNotExist()
    }
}
