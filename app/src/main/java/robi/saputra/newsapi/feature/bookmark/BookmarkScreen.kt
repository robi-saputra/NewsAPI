package robi.saputra.newsapi.feature.bookmark

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import robi.saputra.newsapi.core.common.UiState
import robi.saputra.newsapi.core.designsystem.component.NewsItemCard
import robi.saputra.newsapi.core.designsystem.component.UiNewsItemCard
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic

@Composable
fun BookmarkScreen(
    onArticleClick: (NewsArticle) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: BookmarkViewModel = hiltViewModel(),
) {
    val articles by viewModel.bookmarks.collectAsState()
    BookmarkContent(
        articles = articles,
        onArticleClick = onArticleClick,
        onRemoveBookmark = viewModel::removeBookmark,
        modifier = modifier,
    )
}

@Composable
fun BookmarkContent(
    articles: List<NewsArticle>,
    onArticleClick: (NewsArticle) -> Unit,
    onRemoveBookmark: (NewsArticle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Saved Bookmarks",
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        if (articles.isEmpty()) {
            Text(
                text = "No bookmarks yet",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(articles, key = NewsArticle::url) { article ->
                    NewsItemCard(
                        uiState = UiState.Success(article.toCard()),
                        onClick = { onArticleClick(article) },
                        isBookmarked = true,
                        onBookmarkClick = { onRemoveBookmark(article) },
                    )
                }
            }
        }
    }
}

private fun NewsArticle.toCard() = UiNewsItemCard(
    id = url,
    title = title,
    imageUrl = imageUrl,
    source = source,
    publishedAt = publishedAt.substringBefore('T').takeIf(String::isNotBlank) ?: "Recently",
    category = topic.name.lowercase().replaceFirstChar(Char::uppercase),
    description = description,
    articleUrl = url,
)

private fun bookmarkPreviewArticle() = NewsArticle(
    id = "https://example.com/bookmark",
    title = "A saved article for later",
    description = "A short article description.",
    imageUrl = null,
    source = "Example News",
    publishedAt = "Dec 24, 2026",
    url = "https://example.com/bookmark",
    topic = NewsTopic.TECHNOLOGY,
)

@Preview(showBackground = true)
@Composable
private fun BookmarkScreenPreview() {
    NewsAPITheme {
        BookmarkContent(
            articles = listOf(bookmarkPreviewArticle()),
            onArticleClick = {},
            onRemoveBookmark = {},
        )
    }
}
