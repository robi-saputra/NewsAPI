package robi.saputra.newsapi.feature.bookmark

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
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic

@RunWith(AndroidJUnit4::class)
class BookmarkScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bookmarkContent_showsEmptyState() {
        composeRule.setContent {
            NewsAPITheme {
                BookmarkContent(articles = emptyList(), onArticleClick = {}, onRemoveBookmark = {})
            }
        }

        composeRule.onNodeWithText("No bookmarks yet").assertIsDisplayed()
    }

    @Test
    fun bookmarkContent_opensArticleAndSupportsRemoval() {
        val article = sampleArticle()
        var opened: NewsArticle? = null
        var removed: NewsArticle? = null
        composeRule.setContent {
            NewsAPITheme {
                BookmarkContent(
                    articles = listOf(article),
                    onArticleClick = { opened = it },
                    onRemoveBookmark = { removed = it },
                )
            }
        }

        composeRule.onNodeWithText(article.title).assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription("Remove bookmark").performClick()
        assertEquals(article, opened)
        assertEquals(article, removed)
    }

    private fun sampleArticle() = NewsArticle(
        id = "https://example.com/bookmark",
        title = "Bookmarked headline",
        description = null,
        imageUrl = null,
        source = "Example",
        publishedAt = "Dec 24, 2026",
        url = "https://example.com/bookmark",
        topic = NewsTopic.TECHNOLOGY,
    )
}
