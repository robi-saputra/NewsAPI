package robi.saputra.newsapi.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_articles ORDER BY lastOpenedAt DESC")
    fun observeHistory(): Flow<List<HistoryArticleEntity>>

    @Upsert
    suspend fun upsert(entity: HistoryArticleEntity)
}
