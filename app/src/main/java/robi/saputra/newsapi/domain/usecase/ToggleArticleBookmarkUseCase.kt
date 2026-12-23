package robi.saputra.newsapi.domain.usecase

import javax.inject.Inject
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.repository.NewsLibraryRepository

class ToggleArticleBookmarkUseCase @Inject constructor(
    private val repository: NewsLibraryRepository,
) {
    suspend operator fun invoke(article: NewsArticle) = repository.toggleBookmark(article)
}
