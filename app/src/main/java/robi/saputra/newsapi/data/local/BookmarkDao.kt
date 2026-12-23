package robi.saputra.newsapi.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarked_articles ORDER BY bookmarkedAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkedArticleEntity>>

    @Query("SELECT articleUrl FROM bookmarked_articles")
    fun observeBookmarkedUrls(): Flow<List<String>>

    @Query("SELECT * FROM bookmarked_articles WHERE articleUrl = :url LIMIT 1")
    suspend fun findByUrl(url: String): BookmarkedArticleEntity?

    @Upsert
    suspend fun upsert(entity: BookmarkedArticleEntity)

    @Query("DELETE FROM bookmarked_articles WHERE articleUrl = :url")
    suspend fun deleteByUrl(url: String)
}
