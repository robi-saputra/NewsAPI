package robi.saputra.newsapi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [HistoryArticleEntity::class, BookmarkedArticleEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun bookmarkDao(): BookmarkDao
}
