package robi.saputra.newsapi.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import robi.saputra.newsapi.data.local.BookmarkDao
import robi.saputra.newsapi.data.local.BookmarkedArticleEntity
import robi.saputra.newsapi.data.local.HistoryArticleEntity
import robi.saputra.newsapi.data.local.HistoryDao
import robi.saputra.newsapi.data.repository.NewsLibraryRepositoryImpl
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic

class NewsLibraryRepositoryImplTest {

    @Test
    fun recordOpenedTwice_keepsOneRowAndUpdatesLastOpened() = runBlocking {
        val historyDao = FakeHistoryDao()
        val repository = NewsLibraryRepositoryImpl(historyDao, FakeBookmarkDao())

        repository.recordOpened(article("one"))
        val firstOpenedAt = historyDao.observeHistory().first().single().lastOpenedAt
        Thread.sleep(2)
        repository.recordOpened(article("one", title = "Updated title"))
        val history = historyDao.observeHistory().first()

        assertEquals(1, history.size)
        assertEquals("Updated title", history.single().title)
        assertTrue(history.single().lastOpenedAt > firstOpenedAt)
    }

    @Test
    fun unbookmark_removesBookmarkButKeepsHistory() = runBlocking {
        val historyDao = FakeHistoryDao()
        val bookmarkDao = FakeBookmarkDao()
        val repository = NewsLibraryRepositoryImpl(historyDao, bookmarkDao)
        val article = article("saved")

        repository.recordOpened(article)
        repository.toggleBookmark(article)
        assertEquals(setOf(article.url), repository.observeBookmarkedUrls().first())

        repository.toggleBookmark(article)

        assertTrue(repository.observeBookmarks().first().isEmpty())
        assertEquals(1, repository.observeHistory().first().size)
    }

    @Test
    fun entityMapping_preservesOptionalMetadataAndTopic() = runBlocking {
        val repository = NewsLibraryRepositoryImpl(FakeHistoryDao(), FakeBookmarkDao())
        val article = article("nullable", imageUrl = null, description = null, topic = NewsTopic.POLITICS)

        repository.recordOpened(article)
        repository.toggleBookmark(article)

        val historyArticle = repository.observeHistory().first().single()
        val bookmarkedArticle = repository.observeBookmarks().first().single()
        assertNull(historyArticle.imageUrl)
        assertNull(bookmarkedArticle.description)
        assertEquals(NewsTopic.POLITICS, historyArticle.topic)
        assertEquals(article.url, bookmarkedArticle.url)
    }

    @Test
    fun bookmarkedUrls_flowTracksAddAndRemove() = runBlocking {
        val repository = NewsLibraryRepositoryImpl(FakeHistoryDao(), FakeBookmarkDao())
        val item = article("bookmark-flow")

        assertTrue(repository.observeBookmarkedUrls().first().isEmpty())
        repository.toggleBookmark(item)
        assertTrue(item.url in repository.observeBookmarkedUrls().first())
        repository.toggleBookmark(item)
        assertFalse(item.url in repository.observeBookmarkedUrls().first())
    }

    private fun article(
        suffix: String,
        title: String = "Headline $suffix",
        imageUrl: String? = "https://example.com/$suffix.jpg",
        description: String? = "Description",
        topic: NewsTopic = NewsTopic.WORLD,
    ) = NewsArticle(
        id = "https://example.com/$suffix",
        title = title,
        description = description,
        imageUrl = imageUrl,
        source = "Example",
        publishedAt = "2026-12-24T10:00:00Z",
        url = "https://example.com/$suffix",
        topic = topic,
    )

    private class FakeHistoryDao : HistoryDao {
        private val rows = kotlinx.coroutines.flow.MutableStateFlow<List<HistoryArticleEntity>>(emptyList())

        override fun observeHistory(): Flow<List<HistoryArticleEntity>> =
            rows.map { it.sortedByDescending(HistoryArticleEntity::lastOpenedAt) }

        override suspend fun upsert(entity: HistoryArticleEntity) {
            rows.value = rows.value.filterNot { it.articleUrl == entity.articleUrl } + entity
        }
    }

    private class FakeBookmarkDao : BookmarkDao {
        private val rows = kotlinx.coroutines.flow.MutableStateFlow<List<BookmarkedArticleEntity>>(emptyList())

        override fun observeBookmarks(): Flow<List<BookmarkedArticleEntity>> =
            rows.map { it.sortedByDescending(BookmarkedArticleEntity::bookmarkedAt) }

        override fun observeBookmarkedUrls(): Flow<List<String>> = rows.map { items ->
            items.map(BookmarkedArticleEntity::articleUrl)
        }

        override suspend fun findByUrl(url: String): BookmarkedArticleEntity? =
            rows.value.firstOrNull { it.articleUrl == url }

        override suspend fun upsert(entity: BookmarkedArticleEntity) {
            rows.value = rows.value.filterNot { it.articleUrl == entity.articleUrl } + entity
        }

        override suspend fun deleteByUrl(url: String) {
            rows.value = rows.value.filterNot { it.articleUrl == url }
        }
    }
}
