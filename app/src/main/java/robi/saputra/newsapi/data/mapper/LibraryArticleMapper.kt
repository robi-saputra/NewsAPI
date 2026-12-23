package robi.saputra.newsapi.data.mapper

import robi.saputra.newsapi.data.local.BookmarkedArticleEntity
import robi.saputra.newsapi.data.local.HistoryArticleEntity
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.domain.model.NewsTopic

fun NewsArticle.toHistoryEntity(lastOpenedAt: Long) = HistoryArticleEntity(
    articleUrl = url,
    title = title,
    description = description,
    imageUrl = imageUrl,
    source = source,
    publishedAt = publishedAt,
    category = topic.name,
    lastOpenedAt = lastOpenedAt,
)

fun NewsArticle.toBookmarkEntity(bookmarkedAt: Long) = BookmarkedArticleEntity(
    articleUrl = url,
    title = title,
    description = description,
    imageUrl = imageUrl,
    source = source,
    publishedAt = publishedAt,
    category = topic.name,
    bookmarkedAt = bookmarkedAt,
)

fun HistoryArticleEntity.toDomain() = NewsArticle(
    id = articleUrl,
    title = title,
    description = description,
    imageUrl = imageUrl,
    source = source,
    publishedAt = publishedAt,
    url = articleUrl,
    topic = category.toNewsTopic(),
)

fun BookmarkedArticleEntity.toDomain() = NewsArticle(
    id = articleUrl,
    title = title,
    description = description,
    imageUrl = imageUrl,
    source = source,
    publishedAt = publishedAt,
    url = articleUrl,
    topic = category.toNewsTopic(),
)

private fun String.toNewsTopic(): NewsTopic =
    NewsTopic.entries.firstOrNull { it.name.equals(this, ignoreCase = true) } ?: NewsTopic.WORLD
