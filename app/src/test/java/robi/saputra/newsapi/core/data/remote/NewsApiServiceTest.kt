package robi.saputra.newsapi.core.data.remote

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import robi.saputra.newsapi.data.remote.NewsApiKeyInterceptor
import robi.saputra.newsapi.data.remote.NewsApiService

class NewsApiServiceTest {

    @Test
    fun searchEverything_encodesQueryAndAddsApiKeyHeader() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse().setBody("""{"status":"ok","totalResults":0,"articles":[]}"""),
            )
            val service = createService(server, apiKey = "test-key")

            service.searchEverything("climate change", "en", "publishedAt", 20)

            val request = server.takeRequest()
            assertEquals(
                "/everything?q=climate%20change&language=en&sortBy=publishedAt&pageSize=20",
                request.path,
            )
            assertEquals("test-key", request.getHeader("X-Api-Key"))
        }
    }

    @Test
    fun topHeadlines_usesCountryAndCategoryQueryParameters() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse().setBody("""{"status":"ok","totalResults":0,"articles":[]}"""),
            )
            val service = createService(server, apiKey = "test-key")

            service.getTopHeadlines("us", "sports", 20)

            val request = server.takeRequest()
            assertEquals("/top-headlines?country=us&category=sports&pageSize=20", request.path)
        }
    }

    @Test
    fun blankApiKey_omitsHeader() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse().setBody("""{"status":"ok","totalResults":0,"articles":[]}"""),
            )
            val service = createService(server, apiKey = "  ")

            service.getTopHeadlines("us", "business", 20)

            assertNull(server.takeRequest().getHeader("X-Api-Key"))
        }
    }

    private fun createService(server: MockWebServer, apiKey: String): NewsApiService =
        Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(NewsApiKeyInterceptor(apiKey))
                    .build(),
            )
            .addConverterFactory(GsonConverterFactory.create(Gson()))
            .build()
            .create(NewsApiService::class.java)
}
