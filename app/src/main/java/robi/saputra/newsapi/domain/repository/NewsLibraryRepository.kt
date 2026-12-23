package robi.saputra.newsapi.domain.repository

import kotlinx.coroutines.flow.Flow
import robi.saputra.newsapi.domain.model.NewsArticle

interface NewsLibraryRepository {
    fun observeHistory(): Flow<List<NewsArticle>>
    fun observeBookmarks(): Flow<List<NewsArticle>>
    fun observeBookmarkedUrls(): Flow<Set<String>>
    suspend fun recordOpened(article: NewsArticle)
    suspend fun toggleBookmark(article: NewsArticle)
}
