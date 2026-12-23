package robi.saputra.newsapi.feature.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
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
class HistoryScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun historyContent_showsEmptyState() {
        composeRule.setContent {
            NewsAPITheme {
                HistoryContent(articles = emptyList(), onArticleClick = {})
            }
        }

        composeRule.onNodeWithText("No reading history yet").assertIsDisplayed()
    }

    @Test
    fun historyContent_showsArticleAndOpensIt() {
        val article = sampleArticle()
        var opened: NewsArticle? = null
        composeRule.setContent {
            NewsAPITheme {
                HistoryContent(articles = listOf(article), onArticleClick = { opened = it })
            }
        }

        composeRule.onNodeWithText(article.title).assertIsDisplayed().performClick()
        assertEquals(article, opened)
    }

    private fun sampleArticle() = NewsArticle(
        id = "https://example.com/history",
        title = "History headline",
        description = null,
        imageUrl = null,
        source = "Example",
        publishedAt = "Dec 24, 2026",
        url = "https://example.com/history",
        topic = NewsTopic.WORLD,
    )
}
