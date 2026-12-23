package robi.saputra.newsapi.app.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import robi.saputra.newsapi.data.local.BookmarkDao
import robi.saputra.newsapi.data.local.HistoryDao
import robi.saputra.newsapi.data.local.NewsDatabase
import robi.saputra.newsapi.data.repository.NewsLibraryRepositoryImpl
import robi.saputra.newsapi.domain.repository.NewsLibraryRepository

@Module
@InstallIn(SingletonComponent::class)
object LibraryDatabaseModule {
    @Provides
    @Singleton
    fun provideNewsDatabase(@ApplicationContext context: Context): NewsDatabase =
        Room.databaseBuilder(context, NewsDatabase::class.java, "news_library.db").build()

    @Provides
    fun provideHistoryDao(database: NewsDatabase): HistoryDao = database.historyDao()

    @Provides
    fun provideBookmarkDao(database: NewsDatabase): BookmarkDao = database.bookmarkDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NewsLibraryRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindNewsLibraryRepository(
        implementation: NewsLibraryRepositoryImpl,
    ): NewsLibraryRepository
}
