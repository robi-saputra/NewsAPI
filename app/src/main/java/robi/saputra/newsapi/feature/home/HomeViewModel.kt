package robi.saputra.newsapi.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import robi.saputra.newsapi.core.designsystem.component.UiArticleCard
import robi.saputra.newsapi.core.designsystem.component.UiNewsItemCard
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic
import robi.saputra.newsapi.domain.repository.NewsFeedResult
import robi.saputra.newsapi.domain.usecase.GetHomeFeedUseCase
import robi.saputra.newsapi.domain.usecase.ObserveBookmarkedUrlsUseCase
import robi.saputra.newsapi.domain.usecase.ToggleArticleBookmarkUseCase

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeFeed: GetHomeFeedUseCase,
    private val observeBookmarkedUrls: ObserveBookmarkedUrlsUseCase,
    private val toggleArticleBookmark: ToggleArticleBookmarkUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            isLoading = true,
            topics = NewsTopic.entries.map { TopicItem(id = it.name.lowercase(), name = it.toDisplayName()) },
            selectedTopic = NewsTopic.WORLD.toDisplayName(),
        ),
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var requestJob: Job? = null
    private var searchJob: Job? = null
    private var articlesById: Map<String, NewsArticle> = emptyMap()

    init {
        viewModelScope.launch {
            observeBookmarkedUrls().collect { urls ->
                _uiState.update { it.copy(bookmarkedUrls = urls) }
            }
        }
        loadFeed()
    }

    fun onTopicSelected(topic: NewsTopic) {
        searchJob?.cancel()
        _uiState.update { it.copy(selectedTopic = topic.toDisplayName()) }
        loadFeed()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchResultsAreRemote = false) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadFeed()
        }
    }

    fun refresh() {
        searchJob?.cancel()
        loadFeed()
    }

    fun toggleBookmark(articleId: String) {
        val article = articlesById[articleId] ?: return
        viewModelScope.launch {
            toggleArticleBookmark(article)
        }
    }

    private fun loadFeed() {
        requestJob?.cancel()
        requestJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value
            val topic = newsTopicFromDisplayName(state.selectedTopic)
            when (val result = getHomeFeed(topic, state.searchQuery.trim())) {
                is NewsFeedResult.Success -> {
                    articlesById = result.articles.associateBy(NewsArticle::id)
                    val feedItems = result.articles.map { it.toFeedCard() }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            hottestArticles = result.articles.take(HOTTEST_LIMIT).map { article ->
                                article.toArticleCard()
                            },
                            feedArticles = feedItems,
                            searchResultsAreRemote = state.searchQuery.isNotBlank(),
                        )
                    }
                }

                is NewsFeedResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    private fun NewsArticle.toFeedCard() = UiNewsItemCard(
        id = id,
        title = title,
        imageUrl = imageUrl,
        source = source,
        publishedAt = publishedAt.toDisplayDate(),
        category = topic.toDisplayName(),
        description = description,
        articleUrl = url,
    )

    private fun NewsArticle.toArticleCard() = UiArticleCard(
        id = id,
        title = title,
        imageUrl = imageUrl,
        source = source,
        publishedAt = publishedAt.toDisplayDate(),
        category = topic.toDisplayName(),
        description = description,
        articleUrl = url,
    )

    private fun String.toDisplayDate(): String =
        substringBefore('T').takeIf { it.isNotBlank() } ?: "Recently"

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 350L
        const val HOTTEST_LIMIT = 5
    }
}

private fun NewsTopic.toDisplayName(): String = when (this) {
    NewsTopic.WORLD -> "World"
    NewsTopic.SPORTS -> "Sports"
    NewsTopic.BUSINESS -> "Business"
    NewsTopic.POLITICS -> "Politics"
    NewsTopic.TECHNOLOGY -> "Technology"
}

private fun newsTopicFromDisplayName(name: String): NewsTopic =
    NewsTopic.entries.firstOrNull { it.toDisplayName().equals(name, ignoreCase = true) }
        ?: NewsTopic.WORLD
