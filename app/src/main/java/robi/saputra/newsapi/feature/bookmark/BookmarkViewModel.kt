package robi.saputra.newsapi.feature.bookmark

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.usecase.ObserveBookmarksUseCase
import robi.saputra.newsapi.domain.usecase.ToggleArticleBookmarkUseCase

@HiltViewModel
class BookmarkViewModel @Inject constructor(
    observeBookmarks: ObserveBookmarksUseCase,
    private val toggleArticleBookmark: ToggleArticleBookmarkUseCase,
) : ViewModel() {
    val bookmarks: StateFlow<List<NewsArticle>> = observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun removeBookmark(article: NewsArticle) {
        viewModelScope.launch { toggleArticleBookmark(article) }
    }
}
