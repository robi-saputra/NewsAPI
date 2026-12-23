package robi.saputra.newsapi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_articles")
data class HistoryArticleEntity(
    @PrimaryKey val articleUrl: String,
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val source: String,
    val publishedAt: String,
    val category: String,
    val lastOpenedAt: Long,
)
