package robi.saputra.newsapi.feature.detail

import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import robi.saputra.newsapi.app.navigation.NewsDetailRouteData
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NewsDetailRoute(
    data: NewsDetailRouteData,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewsDetailViewModel = hiltViewModel(),
) {
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    var webView by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    LaunchedEffect(data.articleUrl) {
        canGoBack = false
        viewModel.onArticleOpened(data)
    }
    BackHandler(enabled = canGoBack) {
        dispatchDetailBack(
            canGoBackInWebView = webView?.canGoBack() == true,
            webViewBack = { webView?.goBack() },
            appBack = onBack,
        )
    }
    NewsDetailScreen(
        data = data,
        isBookmarked = isBookmarked,
        onBack = {
            val currentWebView = webView
            dispatchDetailBack(
                canGoBackInWebView = currentWebView?.canGoBack() == true,
                webViewBack = { currentWebView?.goBack() },
                appBack = onBack,
            )
        },
        onToggleBookmark = { viewModel.onToggleBookmark(data) },
        onWebViewCreated = { webView = it },
        onBackAvailabilityChanged = { canGoBack = it },
        modifier = modifier,
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NewsDetailScreen(
    data: NewsDetailRouteData,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onWebViewCreated: (WebView) -> Unit,
    onBackAvailabilityChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        TopAppBar(
            title = {
                Text(
                    text = data.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }
            },
            actions = {
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) {
                            Icons.Filled.Bookmark
                        } else {
                            Icons.Outlined.BookmarkBorder
                        },
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Add bookmark",
                    )
                }
            },
        )
        NewsArticleWebView(
            url = data.articleUrl,
            modifier = Modifier.weight(1f),
            onWebViewCreated = onWebViewCreated,
            onBackAvailabilityChanged = onBackAvailabilityChanged,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NewsDetailScreenPreview() {
    NewsAPITheme {
        NewsDetailScreen(
            data = NewsDetailRouteData(
                title = "A sample article headline",
                imageUrl = null,
                source = "Example News",
                publishedAt = "Dec 24, 2026",
                description = "A short sample description for the article detail preview.",
                articleUrl = "https://example.com/story",
                category = "World",
            ),
            isBookmarked = true,
            onBack = {},
            onToggleBookmark = {},
            onWebViewCreated = {},
            onBackAvailabilityChanged = {},
        )
    }
}
