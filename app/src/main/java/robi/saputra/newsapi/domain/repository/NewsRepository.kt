package robi.saputra.newsapi.domain.repository

import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic

sealed interface NewsFeedResult {
    data class Success(val articles: List<NewsArticle>) : NewsFeedResult

    data class Failure(
        val message: String,
        val cause: Throwable? = null,
    ) : NewsFeedResult
}

interface NewsRepository {
    suspend fun getHomeFeed(topic: NewsTopic, query: String): NewsFeedResult
}
