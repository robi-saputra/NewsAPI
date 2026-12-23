package robi.saputra.newsapi.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import robi.saputra.newsapi.core.common.UiState
import robi.saputra.newsapi.core.designsystem.error.ErrorItem
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

data class UiNewsItemCard(
    val id: String,
    val title: String,
    val imageUrl: String?,
    val source: String,
    val publishedAt: String,
    val category: String? = null,
    val readingTime: String? = null,
    val description: String? = null,
    val articleUrl: String? = null,
)

@Composable
fun NewsItemCard(
    uiState: UiState<UiNewsItemCard>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false,
    onBookmarkClick: (() -> Unit)? = null,
) {
    when (uiState) {
        is UiState.Success -> NewsItemContent(
            state = uiState.data,
            onClick = onClick,
            isBookmarked = isBookmarked,
            onBookmarkClick = onBookmarkClick,
            modifier = modifier,
        )

        is UiState.Error -> ErrorItem(
            modifier = modifier
                .fillMaxWidth()
                .height(120.dp),
            title = "An error occurred",
            description = uiState.message,
        )

        else -> NewsItemCardLoading(modifier = modifier)
    }
}

@Composable
private fun NewsItemContent(
    state: UiNewsItemCard,
    onClick: () -> Unit,
    isBookmarked: Boolean,
    onBookmarkClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            val imageUrl = normalizeImageUrl(state.imageUrl)
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = state.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = "${state.source} · ${state.publishedAt}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (onBookmarkClick != null) {
            IconButton(
                onClick = onBookmarkClick,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = if (isBookmarked) {
                        Icons.Filled.Bookmark
                    } else {
                        Icons.Outlined.BookmarkBorder
                    },
                    contentDescription = if (isBookmarked) {
                        "Remove bookmark"
                    } else {
                        "Add bookmark"
                    },
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun NewsItemCardLoading(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NewsSkeleton(
            modifier = Modifier.size(76.dp),
            shape = RoundedCornerShape(14.dp),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NewsSkeleton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp),
            )

            NewsSkeleton(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(16.dp),
            )

            NewsSkeleton(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(12.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NewsItemCardLoadingPreview() {
    NewsAPITheme {
        NewsItemCard(
            uiState = UiState.Loading,
            isBookmarked = false,
            onClick = {},
            onBookmarkClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NewsItemCardErrorPreview() {
    NewsAPITheme {
        NewsItemCard(
            uiState = UiState.Error("We couldn't load the latest articles. Please try again."),
            isBookmarked = false,
            onClick = {},
            onBookmarkClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NewsItemCardSuccessPreview() {
    NewsAPITheme {
        NewsItemCard(
            uiState = UiState.Success(
                UiNewsItemCard(
                    id = "1",
                    title = "The woman whose stolen images were used to scam men out of thousands",
                    imageUrl = "https://picsum.photos/seed/nova-feed-bbc/400/400",
                    source = "BBC",
                    publishedAt = "7 hrs ago",
                    category = "World",
                    readingTime = "4 min read",
                ),
            ),
            isBookmarked = false,
            onClick = {},
            onBookmarkClick = {},
        )
    }
}
