package robi.saputra.newsapi.feature.detail

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import robi.saputra.newsapi.app.navigation.NewsDetailRouteData
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.repository.NewsLibraryRepository
import robi.saputra.newsapi.domain.usecase.ObserveBookmarkedUrlsUseCase
import robi.saputra.newsapi.domain.usecase.RecordArticleOpenedUseCase
import robi.saputra.newsapi.domain.usecase.ToggleArticleBookmarkUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class NewsDetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    @Test
    fun sameArticleOpenedRepeatedly_recordsOnceForOneDetailViewModel() = runTest(dispatcher) {
        val repository = FakeNewsLibraryRepository()
        val viewModel = createViewModel(repository)
        val routeData = routeData()

        viewModel.onArticleOpened(routeData)
        viewModel.onArticleOpened(routeData)
        advanceUntilIdle()

        assertEquals(1, repository.openedArticles.size)
        assertEquals(routeData.articleUrl, repository.openedArticles.single().url)
    }

    @Test
    fun bookmarkStateReflectsPersistentFlowAndToggle() = runTest(dispatcher) {
        val repository = FakeNewsLibraryRepository()
        val viewModel = createViewModel(repository)
        val routeData = routeData()
        viewModel.onArticleOpened(routeData)
        advanceUntilIdle()
        assertFalse(viewModel.isBookmarked.value)

        viewModel.onToggleBookmark(routeData)
        advanceUntilIdle()

        assertTrue(viewModel.isBookmarked.value)
        assertEquals(1, repository.bookmarkedArticles.size)
    }

    private fun createViewModel(repository: FakeNewsLibraryRepository) = NewsDetailViewModel(
        RecordArticleOpenedUseCase(repository),
        ToggleArticleBookmarkUseCase(repository),
        ObserveBookmarkedUrlsUseCase(repository),
    )

    private fun routeData() = NewsDetailRouteData(
        title = "Detail headline",
        imageUrl = null,
        source = "Example",
        publishedAt = "2026-12-24",
        description = "Description",
        articleUrl = "https://example.com/story",
        category = "Technology",
    )

    private class FakeNewsLibraryRepository : NewsLibraryRepository {
        val openedArticles = mutableListOf<NewsArticle>()
        val bookmarkedArticles = mutableListOf<NewsArticle>()
        private val bookmarkedUrls = MutableStateFlow<Set<String>>(emptySet())

        override fun observeHistory() = MutableStateFlow(emptyList<NewsArticle>())
        override fun observeBookmarks() = MutableStateFlow(bookmarkedArticles.toList())
        override fun observeBookmarkedUrls() = bookmarkedUrls

        override suspend fun recordOpened(article: NewsArticle) {
            openedArticles += article
        }

        override suspend fun toggleBookmark(article: NewsArticle) {
            if (article.url in bookmarkedUrls.value) {
                bookmarkedUrls.value -= article.url
                bookmarkedArticles.removeAll { it.url == article.url }
            } else {
                bookmarkedUrls.value += article.url
                bookmarkedArticles += article
            }
        }
    }
}
