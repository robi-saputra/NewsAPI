package robi.saputra.newsapi.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.repository.NewsLibraryRepository

class ObserveBookmarksUseCase @Inject constructor(
    private val repository: NewsLibraryRepository,
) {
    operator fun invoke(): Flow<List<NewsArticle>> = repository.observeBookmarks()
}
