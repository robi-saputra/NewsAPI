package robi.saputra.newsapi.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import robi.saputra.newsapi.domain.repository.NewsLibraryRepository

class ObserveBookmarkedUrlsUseCase @Inject constructor(
    private val repository: NewsLibraryRepository,
) {
    operator fun invoke(): Flow<Set<String>> = repository.observeBookmarkedUrls()
}
