package robi.saputra.newsapi.app.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import robi.saputra.newsapi.BuildConfig
import robi.saputra.newsapi.data.remote.NewsApiKeyInterceptor
import robi.saputra.newsapi.data.remote.NewsApiService
import robi.saputra.newsapi.data.repository.NewsApiKeyConfig

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideNewsApiKeyConfig(): NewsApiKeyConfig =
        NewsApiKeyConfig(apiKey = BuildConfig.NEWS_API_KEY)

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideOkHttpClient(keyConfig: NewsApiKeyConfig): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(NewsApiKeyInterceptor(keyConfig.apiKey))
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, gson: Gson): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://newsapi.org/v2/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideNewsApiService(retrofit: Retrofit): NewsApiService =
        retrofit.create(NewsApiService::class.java)
}
