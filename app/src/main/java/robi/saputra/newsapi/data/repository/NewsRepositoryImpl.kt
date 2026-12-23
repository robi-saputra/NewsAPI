package robi.saputra.newsapi.data.repository

import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import robi.saputra.newsapi.data.mapper.toDomain
import robi.saputra.newsapi.data.remote.NewsApiService
import robi.saputra.newsapi.domain.model.NewsTopic
import robi.saputra.newsapi.domain.repository.NewsFeedResult
import robi.saputra.newsapi.domain.repository.NewsRepository

data class NewsApiKeyConfig(val apiKey: String)

class NewsRepositoryImpl @Inject constructor(
    private val api: NewsApiService,
    private val keyConfig: NewsApiKeyConfig,
) : NewsRepository {

    override suspend fun getHomeFeed(topic: NewsTopic, query: String): NewsFeedResult {
        if (keyConfig.apiKey.isBlank()) {
            return NewsFeedResult.Failure(
                message = "Add NEWS_API_KEY to local.properties to load news.",
            )
        }

        return try {
            val response = query.trim().takeIf { it.isNotEmpty() }?.let { searchQuery ->
                api.searchEverything(
                    query = searchQuery,
                    language = "en",
                    sortBy = "publishedAt",
                    pageSize = PAGE_SIZE,
                )
            } ?: if (topic.apiCategory != null) {
                api.getTopHeadlines(
                    country = COUNTRY,
                    category = topic.apiCategory,
                    pageSize = PAGE_SIZE,
                )
            } else {
                api.searchEverything(
                    query = topic.searchQuery,
                    language = "en",
                    sortBy = "publishedAt",
                    pageSize = PAGE_SIZE,
                )
            }

            if (!response.isSuccessful) {
                return NewsFeedResult.Failure(
                    message = "Couldn't load news. Check your API key or connection, then retry.",
                )
            }

            val body = response.body()
                ?: return NewsFeedResult.Failure("The news service returned an empty response.")
            if (body.status != "ok") {
                return NewsFeedResult.Failure(
                    message = "The news service rejected the request. Check your API key and try again.",
                )
            }

            NewsFeedResult.Success(
                articles = body.articles.orEmpty().mapNotNull { it.toDomain(topic) },
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (io: IOException) {
            NewsFeedResult.Failure(
                message = "Couldn't connect to the news service. Check your connection and retry.",
                cause = io,
            )
        } catch (exception: Exception) {
            NewsFeedResult.Failure(
                message = "Couldn't load news. Please retry.",
                cause = exception,
            )
        }
    }

    private companion object {
        const val COUNTRY = "us"
        const val PAGE_SIZE = 20
    }
}

private val NewsTopic.searchQuery: String
    get() = when (this) {
        NewsTopic.WORLD -> "world"
        NewsTopic.POLITICS -> "politics"
        else -> name.lowercase()
    }
