package robi.saputra.newsapi.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import robi.saputra.newsapi.app.navigation.NewsDetailRouteData
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic
import robi.saputra.newsapi.domain.usecase.ObserveBookmarkedUrlsUseCase
import robi.saputra.newsapi.domain.usecase.RecordArticleOpenedUseCase
import robi.saputra.newsapi.domain.usecase.ToggleArticleBookmarkUseCase

@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    private val recordArticleOpened: RecordArticleOpenedUseCase,
    private val toggleArticleBookmark: ToggleArticleBookmarkUseCase,
    observeBookmarkedUrls: ObserveBookmarkedUrlsUseCase,
) : ViewModel() {

    private val currentArticleUrl = MutableStateFlow<String?>(null)
    val isBookmarked: StateFlow<Boolean> = combine(
        currentArticleUrl,
        observeBookmarkedUrls(),
    ) { url, bookmarkedUrls ->
        url != null && url in bookmarkedUrls
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private var lastRecordedUrl: String? = null

    fun onArticleOpened(data: NewsDetailRouteData) {
        val article = data.toDomainArticle() ?: return
        currentArticleUrl.value = article.url
        if (lastRecordedUrl == article.url) return
        lastRecordedUrl = article.url
        viewModelScope.launch { recordArticleOpened(article) }
    }

    fun onToggleBookmark(data: NewsDetailRouteData) {
        val article = data.toDomainArticle() ?: return
        currentArticleUrl.value = article.url
        viewModelScope.launch { toggleArticleBookmark(article) }
    }
}

private fun NewsDetailRouteData.toDomainArticle(): NewsArticle? {
    val url = articleUrl?.trim()?.takeIf(String::isNotEmpty) ?: return null
    return NewsArticle(
        id = url,
        title = title,
        description = description,
        imageUrl = imageUrl,
        source = source,
        publishedAt = publishedAt,
        url = url,
        topic = NewsTopic.entries.firstOrNull { it.name.equals(category, ignoreCase = true) }
            ?: NewsTopic.WORLD,
    )
}
