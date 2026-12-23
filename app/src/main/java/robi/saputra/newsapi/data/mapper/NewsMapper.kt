package robi.saputra.newsapi.data.mapper

import robi.saputra.newsapi.data.remote.NewsArticleDto
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic

fun NewsArticleDto.toDomain(topic: NewsTopic): NewsArticle? {
    val cleanTitle = title?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (cleanTitle.equals("[Removed]", ignoreCase = true)) return null

    val cleanUrl = url?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return NewsArticle(
        id = cleanUrl,
        title = cleanTitle,
        description = description?.trim()?.takeIf { it.isNotEmpty() },
        imageUrl = urlToImage?.trim()?.takeIf { it.isNotEmpty() },
        source = source?.name?.trim()?.takeIf { it.isNotEmpty() } ?: "Unknown source",
        publishedAt = publishedAt?.trim().orEmpty(),
        url = cleanUrl,
        topic = topic,
    )
}
