package robi.saputra.newsapi.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import robi.saputra.newsapi.data.repository.NewsRepositoryImpl
import robi.saputra.newsapi.domain.repository.NewsRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNewsRepository(
        implementation: NewsRepositoryImpl,
    ): NewsRepository
}
