package robi.saputra.newsapi.domain.usecase

import javax.inject.Inject
import robi.saputra.newsapi.domain.model.NewsTopic
import robi.saputra.newsapi.domain.repository.NewsFeedResult
import robi.saputra.newsapi.domain.repository.NewsRepository

class GetHomeFeedUseCase @Inject constructor(
    private val repository: NewsRepository,
) {
    suspend operator fun invoke(topic: NewsTopic, query: String): NewsFeedResult =
        repository.getHomeFeed(topic, query)
}
