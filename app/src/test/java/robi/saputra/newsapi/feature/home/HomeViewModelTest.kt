package robi.saputra.newsapi.feature.home

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic
import robi.saputra.newsapi.domain.repository.NewsFeedResult
import robi.saputra.newsapi.domain.repository.NewsLibraryRepository
import robi.saputra.newsapi.domain.repository.NewsRepository
import robi.saputra.newsapi.domain.usecase.GetHomeFeedUseCase
import robi.saputra.newsapi.domain.usecase.ObserveBookmarkedUrlsUseCase
import robi.saputra.newsapi.domain.usecase.ToggleArticleBookmarkUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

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
    fun initialRefresh_loadsAndMapsArticles() = runTest(dispatcher) {
        val repository = FakeNewsRepository { topic, _ -> NewsFeedResult.Success(listOf(article(topic))) }
        val viewModel = createViewModel(repository)

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Headline", viewModel.uiState.value.feedArticles.single().title)
        assertEquals(NewsTopic.WORLD, repository.calls.single().first)
    }

    @Test
    fun search_isDebouncedAndUsesTrimmedQuery() = runTest(dispatcher) {
        val repository = FakeNewsRepository { topic, _ -> NewsFeedResult.Success(listOf(article(topic))) }
        val viewModel = createViewModel(repository)
        advanceUntilIdle()
        repository.calls.clear()

        viewModel.onSearchQueryChanged("  climate change  ")
        advanceTimeBy(349)
        runCurrent()
        assertTrue(repository.calls.isEmpty())

        advanceTimeBy(1)
        advanceUntilIdle()

        assertEquals("climate change", repository.calls.single().second)
        assertEquals("  climate change  ", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun selectedTopic_loadsTopicAndBookmarkCanBeToggled() = runTest(dispatcher) {
        val repository = FakeNewsRepository { topic, _ -> NewsFeedResult.Success(listOf(article(topic))) }
        val libraryRepository = FakeNewsLibraryRepository()
        val viewModel = createViewModel(repository, libraryRepository)
        advanceUntilIdle()

        viewModel.onTopicSelected(NewsTopic.SPORTS)
        advanceUntilIdle()
        val id = viewModel.uiState.value.feedArticles.single().id
        viewModel.toggleBookmark(id)
        advanceUntilIdle()
        assertTrue(id in viewModel.uiState.value.bookmarkedUrls)
        viewModel.toggleBookmark(id)
        advanceUntilIdle()
        assertFalse(id in viewModel.uiState.value.bookmarkedUrls)
        assertEquals(NewsTopic.SPORTS, repository.calls.last().first)
    }

    @Test
    fun failureShowsErrorAndRefreshRetries() = runTest(dispatcher) {
        var shouldFail = true
        val repository = FakeNewsRepository { topic, _ ->
            if (shouldFail) {
                NewsFeedResult.Failure("Couldn't load news. Please retry.")
            } else {
                NewsFeedResult.Success(listOf(article(topic)))
            }
        }
        val viewModel = createViewModel(repository)
        advanceUntilIdle()
        assertEquals("Couldn't load news. Please retry.", viewModel.uiState.value.errorMessage)

        shouldFail = false
        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.errorMessage)
        assertEquals("Headline", viewModel.uiState.value.feedArticles.single().title)
    }

    @Test
    fun newerSearchSupersedesSlowPreviousRequest() = runTest(dispatcher) {
        val repository = FakeNewsRepository { topic, query ->
            if (query == "old") delay(1_000)
            NewsFeedResult.Success(listOf(article(topic, title = query.ifBlank { "Headline" })))
        }
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.onSearchQueryChanged("old")
        advanceTimeBy(350)
        runCurrent()
        viewModel.onSearchQueryChanged("new")
        advanceTimeBy(350)
        advanceUntilIdle()

        assertEquals("new", viewModel.uiState.value.feedArticles.single().title)
    }

    private fun article(
        topic: NewsTopic,
        title: String = "Headline",
    ) = NewsArticle(
        id = "https://example.com/$title",
        title = title,
        description = null,
        imageUrl = null,
        source = "Example",
        publishedAt = "2026-12-23T08:00:00Z",
        url = "https://example.com/$title",
        topic = topic,
    )

    @Test
    fun bookmarkStateIsLoadedFromRepositoryAndTogglePersistsArticle() = runTest(dispatcher) {
        val repository = FakeNewsRepository { topic, _ -> NewsFeedResult.Success(listOf(article(topic))) }
        val libraryRepository = FakeNewsLibraryRepository()
        val id = article(NewsTopic.WORLD).id
        libraryRepository.bookmarkedUrls.value = setOf(id)
        val viewModel = HomeViewModel(
            GetHomeFeedUseCase(repository),
            ObserveBookmarkedUrlsUseCase(libraryRepository),
            ToggleArticleBookmarkUseCase(libraryRepository),
        )
        advanceUntilIdle()

        assertTrue(id in viewModel.uiState.value.bookmarkedUrls)
        viewModel.toggleBookmark(id)
        advanceUntilIdle()

        assertFalse(id in viewModel.uiState.value.bookmarkedUrls)
        assertEquals(id, libraryRepository.toggledArticles.single().url)
    }

    private fun createViewModel(
        repository: FakeNewsRepository,
        libraryRepository: FakeNewsLibraryRepository = FakeNewsLibraryRepository(),
    ) = HomeViewModel(
        GetHomeFeedUseCase(repository),
        ObserveBookmarkedUrlsUseCase(libraryRepository),
        ToggleArticleBookmarkUseCase(libraryRepository),
    )

    private class FakeNewsRepository(
        private val result: suspend (NewsTopic, String) -> NewsFeedResult,
    ) : NewsRepository {
        val calls = mutableListOf<Pair<NewsTopic, String>>()

        override suspend fun getHomeFeed(topic: NewsTopic, query: String): NewsFeedResult {
            calls += topic to query
            return result(topic, query)
        }
    }

    private class FakeNewsLibraryRepository : NewsLibraryRepository {
        val bookmarkedUrls = kotlinx.coroutines.flow.MutableStateFlow<Set<String>>(emptySet())
        val toggledArticles = mutableListOf<NewsArticle>()

        override fun observeHistory() = kotlinx.coroutines.flow.MutableStateFlow(emptyList<NewsArticle>())
        override fun observeBookmarks() = kotlinx.coroutines.flow.MutableStateFlow(emptyList<NewsArticle>())
        override fun observeBookmarkedUrls() = bookmarkedUrls
        override suspend fun recordOpened(article: NewsArticle) = Unit
        override suspend fun toggleBookmark(article: NewsArticle) {
            toggledArticles += article
            bookmarkedUrls.value = if (article.url in bookmarkedUrls.value) {
                bookmarkedUrls.value - article.url
            } else {
                bookmarkedUrls.value + article.url
            }
        }
    }
}
