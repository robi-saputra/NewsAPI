package robi.saputra.newsapi.feature.home.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import robi.saputra.newsapi.core.common.UiState
import robi.saputra.newsapi.core.designsystem.component.ArticleCard
import robi.saputra.newsapi.core.designsystem.component.UiArticleCard

@Composable
fun HottestNewsSection(
    articles: List<UiArticleCard>,
    onArticleClick: (UiArticleCard) -> Unit,
    bookmarkedUrls: Set<String> = emptySet(),
    onBookmarkClick: (UiArticleCard) -> Unit = {},
    onSeeMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Hottest News",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "See more",
            modifier = Modifier.clickable(onClick = onSeeMoreClick),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(articles, key = { it.id }) { article ->
            ArticleCard(
                uiState = UiState.Success(article),
                onClick = { onArticleClick(article) },
                isBookmarked = article.articleUrl?.let(bookmarkedUrls::contains) == true,
                onBookmarkClick = { onBookmarkClick(article) },
                modifier = Modifier.width(260.dp),
            )
        }
    }
}
