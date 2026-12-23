package robi.saputra.newsapi.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import robi.saputra.newsapi.data.local.BookmarkDao
import robi.saputra.newsapi.data.local.HistoryDao
import robi.saputra.newsapi.data.mapper.toBookmarkEntity
import robi.saputra.newsapi.data.mapper.toDomain
import robi.saputra.newsapi.data.mapper.toHistoryEntity
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.repository.NewsLibraryRepository

class NewsLibraryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao,
    private val bookmarkDao: BookmarkDao,
) : NewsLibraryRepository {

    override fun observeHistory(): Flow<List<NewsArticle>> =
        historyDao.observeHistory().map { entities -> entities.map { it.toDomain() } }

    override fun observeBookmarks(): Flow<List<NewsArticle>> =
        bookmarkDao.observeBookmarks().map { entities -> entities.map { it.toDomain() } }

    override fun observeBookmarkedUrls(): Flow<Set<String>> =
        bookmarkDao.observeBookmarkedUrls().map(List<String>::toSet)

    override suspend fun recordOpened(article: NewsArticle) {
        historyDao.upsert(article.toHistoryEntity(System.currentTimeMillis()))
    }

    override suspend fun toggleBookmark(article: NewsArticle) {
        if (bookmarkDao.findByUrl(article.url) != null) {
            bookmarkDao.deleteByUrl(article.url)
        } else {
            bookmarkDao.upsert(article.toBookmarkEntity(System.currentTimeMillis()))
        }
    }
}
