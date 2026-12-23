package robi.saputra.newsapi.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import robi.saputra.newsapi.core.common.UiState
import robi.saputra.newsapi.core.designsystem.component.NewsItemCard
import robi.saputra.newsapi.core.designsystem.component.NewsSkeleton
import robi.saputra.newsapi.core.designsystem.error.ErrorScreen
import robi.saputra.newsapi.core.designsystem.error.ErrorType
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme
import robi.saputra.newsapi.domain.model.NewsTopic
import robi.saputra.newsapi.app.navigation.NewsDetailRouteData
import robi.saputra.newsapi.feature.home.component.HomeHeader
import robi.saputra.newsapi.feature.home.component.HomeSearchBar
import robi.saputra.newsapi.feature.home.component.HottestNewsSection
import robi.saputra.newsapi.feature.home.component.TopicsSection

@Composable
fun HomeRoute(
    onNavigateToBookmarks: () -> Unit,
    modifier: Modifier = Modifier,
    onArticleClick: (NewsDetailRouteData) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    HomeScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onTopicSelect = { topic ->
            val selected = NewsTopic.entries.firstOrNull {
                it.name.equals(topic, ignoreCase = true) ||
                    it.displayName().equals(topic, ignoreCase = true)
            } ?: NewsTopic.WORLD
            viewModel.onTopicSelected(selected)
        },
        onArticleClick = onArticleClick,
        onNotificationClick = {},
        onBookmarkActionClick = onNavigateToBookmarks,
        onBookmarkArticle = viewModel::toggleBookmark,
        onSeeMoreHottestClick = {},
        onSeeMoreTopicsClick = {},
        onRetry = viewModel::refresh,
        modifier = modifier,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSearchQueryChange: (String) -> Unit,
    onTopicSelect: (String) -> Unit,
    onArticleClick: (NewsDetailRouteData) -> Unit,
    onNotificationClick: () -> Unit,
    onBookmarkActionClick: () -> Unit,
    onBookmarkArticle: (String) -> Unit,
    onSeeMoreHottestClick: () -> Unit,
    onSeeMoreTopicsClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading && uiState.hottestArticles.isEmpty() && uiState.feedArticles.isEmpty() -> {
            HomeLoadingContent(modifier)
        }

        uiState.errorMessage != null &&
            uiState.hottestArticles.isEmpty() &&
            uiState.feedArticles.isEmpty() -> {
            ErrorScreen(
                modifier = modifier,
                onRetry = onRetry,
                errorType = ErrorType.NETWORK,
                descriptionOverride = uiState.errorMessage,
            )
        }

        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "header") {
                    HomeHeader()
                }
                item(key = "search") {
                    HomeSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                item(key = "hottest") {
                    HottestNewsSection(
                        articles = uiState.hottestArticles,
                        onArticleClick = {
                            onArticleClick(
                                NewsDetailRouteData(
                                    title = it.title,
                                    imageUrl = it.imageUrl,
                                    source = it.source,
                                    publishedAt = it.publishedAt,
                                    description = it.description,
                                    articleUrl = it.articleUrl,
                                    category = it.category,
                                ),
                            )
                        },
                        bookmarkedUrls = uiState.bookmarkedUrls,
                        onBookmarkClick = { onBookmarkArticle(it.id) },
                        onSeeMoreClick = onSeeMoreHottestClick,
                    )
                }
                item(key = "topics") {
                    TopicsSection(
                        topics = uiState.topics,
                        selectedTopic = uiState.selectedTopic,
                        onTopicClick = onTopicSelect,
                        onSeeMoreClick = onSeeMoreTopicsClick,
                    )
                }
                if (uiState.filteredFeedArticles.isEmpty()) {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No articles found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.filteredFeedArticles,
                        key = { it.id },
                    ) { article ->
                        NewsItemCard(
                            uiState = UiState.Success(article),
                            onClick = {
                                onArticleClick(
                                    NewsDetailRouteData(
                                        title = article.title,
                                        imageUrl = article.imageUrl,
                                        source = article.source,
                                        publishedAt = article.publishedAt,
                                        description = article.description,
                                        articleUrl = article.articleUrl,
                                        category = article.category,
                                    ),
                                )
                            },
                            isBookmarked = article.articleUrl?.let(uiState.bookmarkedUrls::contains) == true,
                            onBookmarkClick = { onBookmarkArticle(article.id) },
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeLoadingContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NewsSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(54.dp),
        )
        NewsSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(52.dp),
        )
        NewsSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(230.dp),
        )
        repeat(3) {
            NewsSkeleton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(76.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    NewsAPITheme {
        HomeScreen(
            uiState = HomeSampleData.defaultState(),
            onSearchQueryChange = {},
            onTopicSelect = {},
            onArticleClick = {},
            onNotificationClick = {},
            onBookmarkActionClick = {},
            onBookmarkArticle = {},
            onSeeMoreHottestClick = {},
            onSeeMoreTopicsClick = {},
            onRetry = {},
        )
    }
}

private fun NewsTopic.displayName(): String = when (this) {
    NewsTopic.WORLD -> "World"
    NewsTopic.SPORTS -> "Sports"
    NewsTopic.BUSINESS -> "Business"
    NewsTopic.POLITICS -> "Politics"
    NewsTopic.TECHNOLOGY -> "Technology"
}
