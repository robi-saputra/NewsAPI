package robi.saputra.newsapi.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import robi.saputra.newsapi.core.common.UiState
import robi.saputra.newsapi.core.designsystem.error.ErrorItem
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

data class UiArticleCard(
    val title: String,
    val imageUrl: String?,
    val source: String,
    val publishedAt: String,
    val category: String? = null,
    val id: String = title,
    val description: String? = null,
    val articleUrl: String? = null,
)

@Composable
fun ArticleCard(
    uiState: UiState<UiArticleCard>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false,
    onBookmarkClick: (() -> Unit)? = null,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        when (uiState) {
            is UiState.Success -> ArticleCardContent(
                state = uiState.data,
                isBookmarked = isBookmarked,
                onBookmarkClick = onBookmarkClick,
            )

            is UiState.Error -> ErrorItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                title = "An error occurred",
                description = uiState.message,
            )

            else -> ArticleCardLoading()
        }
    }
}

@Composable
private fun ArticleCardContent(
    state: UiArticleCard,
    isBookmarked: Boolean,
    onBookmarkClick: (() -> Unit)?,
) {
    Column(modifier = Modifier.padding(10.dp)) {
        Box {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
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

            state.category?.let { category ->
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .background(
                            color = Color.Black.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            if (onBookmarkClick != null) {
                IconButton(
                    onClick = onBookmarkClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            shape = CircleShape,
                        )
                        .size(32.dp),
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
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = state.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = state.source,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = state.publishedAt,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ArticleCardLoading() {
    Column(modifier = Modifier.padding(10.dp)) {
        NewsSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            shape = RoundedCornerShape(14.dp),
        )

        Spacer(Modifier.height(12.dp))

        NewsSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NewsSkeleton(
                modifier = Modifier
                    .weight(1f)
                    .height(12.dp),
            )

            NewsSkeleton(
                modifier = Modifier
                    .width(60.dp)
                    .height(12.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ArticleCardLoadingPreview() {
    NewsAPITheme {
        ArticleCard(
            uiState = UiState.Loading,
            isBookmarked = false,
            onClick = {},
            onBookmarkClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ArticleCardErrorPreview() {
    NewsAPITheme {
        ArticleCard(
            uiState = UiState.Error("We couldn't load the latest articles. Please try again."),
            isBookmarked = false,
            onClick = {},
            onBookmarkClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ArticleCardSuccessPreview() {
    NewsAPITheme {
        ArticleCard(
            uiState = UiState.Success(
                UiArticleCard(
                    title = "AI-created images lose US copyrights in test for new technology",
                    imageUrl = "https://picsum.photos/seed/nova-hottest-ai/800/600",
                    source = "CNBCTV18",
                    publishedAt = "1 day ago",
                    category = "Technology",
                ),
            ),
            isBookmarked = false,
            onClick = {},
            onBookmarkClick = {},
        )
    }
}
