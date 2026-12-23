package robi.saputra.newsapi.core.data.repository

import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import robi.saputra.newsapi.data.remote.NewsApiResponseDto
import robi.saputra.newsapi.data.remote.NewsApiService
import robi.saputra.newsapi.data.remote.NewsArticleDto
import robi.saputra.newsapi.data.remote.NewsSourceDto
import robi.saputra.newsapi.data.repository.NewsApiKeyConfig
import robi.saputra.newsapi.data.repository.NewsRepositoryImpl
import robi.saputra.newsapi.domain.model.NewsTopic
import robi.saputra.newsapi.domain.repository.NewsFeedResult

class NewsRepositoryImplTest {

    @Test
    fun blankKey_returnsFailureWithoutCallingApi() = runBlocking {
        val service = RecordingNewsApiService()
        val repository = NewsRepositoryImpl(service, NewsApiKeyConfig(""))

        val result = repository.getHomeFeed(NewsTopic.SPORTS, query = "")

        assertTrue(result is NewsFeedResult.Failure)
        assertEquals(0, service.topHeadlinesCalls)
        assertEquals(0, service.everythingCalls)
    }

    @Test
    fun categoryTopics_callTopHeadlinesWithUsAndExpectedCategory() = runBlocking {
        val service = RecordingNewsApiService()
        val repository = NewsRepositoryImpl(service, NewsApiKeyConfig("key"))

        listOf(
            NewsTopic.SPORTS to "sports",
            NewsTopic.BUSINESS to "business",
            NewsTopic.TECHNOLOGY to "technology",
        ).forEach { (topic, category) ->
            repository.getHomeFeed(topic, query = "")
            assertEquals("us" to category, service.lastTopHeadlinesArguments)
        }

        assertEquals(3, service.topHeadlinesCalls)
        assertEquals(0, service.everythingCalls)
    }

    @Test
    fun worldAndPolitics_useEverythingWithTopicQuery() = runBlocking {
        val service = RecordingNewsApiService()
        val repository = NewsRepositoryImpl(service, NewsApiKeyConfig("key"))

        repository.getHomeFeed(NewsTopic.WORLD, query = "")
        assertEquals(Triple("world", "en", "publishedAt"), service.lastEverythingArguments)
        repository.getHomeFeed(NewsTopic.POLITICS, query = "")
        assertEquals(Triple("politics", "en", "publishedAt"), service.lastEverythingArguments)
    }

    @Test
    fun nonBlankSearch_overridesSelectedTopicAndIsTrimmed() = runBlocking {
        val service = RecordingNewsApiService()
        val repository = NewsRepositoryImpl(service, NewsApiKeyConfig("key"))

        repository.getHomeFeed(NewsTopic.SPORTS, query = "  climate change  ")

        assertEquals(Triple("climate change", "en", "publishedAt"), service.lastEverythingArguments)
        assertEquals(0, service.topHeadlinesCalls)
    }

    @Test
    fun httpAndApiFailures_returnSafeFailure() = runBlocking {
        val service = RecordingNewsApiService().apply {
            nextResponse = Response.error(
                401,
                "invalid api key".toResponseBody("text/plain".toMediaType()),
            )
        }
        val repository = NewsRepositoryImpl(service, NewsApiKeyConfig("key"))

        val httpResult = repository.getHomeFeed(NewsTopic.SPORTS, query = "")
        assertTrue(httpResult is NewsFeedResult.Failure)
        assertFalse((httpResult as NewsFeedResult.Failure).message.contains("invalid api key"))

        service.nextResponse = Response.success(
            NewsApiResponseDto(status = "error", message = "API key invalid"),
        )
        val apiResult = repository.getHomeFeed(NewsTopic.SPORTS, query = "")
        assertTrue(apiResult is NewsFeedResult.Failure)
        assertFalse((apiResult as NewsFeedResult.Failure).message.contains("API key invalid"))
    }

    @Test
    fun success_mapsValidArticlesAndEmptyResponseIsSuccess() = runBlocking {
        val service = RecordingNewsApiService().apply {
            nextResponse = Response.success(
                NewsApiResponseDto(
                    status = "ok",
                    totalResults = 1,
                    articles = listOf(
                        NewsArticleDto(
                            source = NewsSourceDto(name = "BBC"),
                            title = "World headline",
                            url = "https://example.com/world",
                        ),
                    ),
                ),
            )
        }
        val repository = NewsRepositoryImpl(service, NewsApiKeyConfig("key"))

        val result = repository.getHomeFeed(NewsTopic.WORLD, query = "")
        assertTrue(result is NewsFeedResult.Success)
        assertEquals("World headline", (result as NewsFeedResult.Success).articles.single().title)

        service.nextResponse = Response.success(
            NewsApiResponseDto(status = "ok", totalResults = 0, articles = emptyList()),
        )
        val emptyResult = repository.getHomeFeed(NewsTopic.WORLD, query = "")
        assertTrue(emptyResult is NewsFeedResult.Success)
        assertTrue((emptyResult as NewsFeedResult.Success).articles.isEmpty())
    }

    private class RecordingNewsApiService : NewsApiService {
        var topHeadlinesCalls = 0
        var everythingCalls = 0
        var lastTopHeadlinesArguments: Pair<String, String>? = null
        var lastEverythingArguments: Triple<String, String, String>? = null
        var nextResponse: Response<NewsApiResponseDto> =
            Response.success(NewsApiResponseDto(status = "ok", articles = emptyList()))

        override suspend fun getTopHeadlines(
            country: String,
            category: String,
            pageSize: Int,
        ): Response<NewsApiResponseDto> {
            topHeadlinesCalls++
            lastTopHeadlinesArguments = country to category
            return nextResponse
        }

        override suspend fun searchEverything(
            query: String,
            language: String,
            sortBy: String,
            pageSize: Int,
        ): Response<NewsApiResponseDto> {
            everythingCalls++
            lastEverythingArguments = Triple(query, language, sortBy)
            return nextResponse
        }
    }
}
