package robi.saputra.newsapi.domain.model

enum class NewsTopic(val apiCategory: String?) {
    WORLD(apiCategory = null),
    SPORTS(apiCategory = "sports"),
    BUSINESS(apiCategory = "business"),
    POLITICS(apiCategory = null),
    TECHNOLOGY(apiCategory = "technology"),
}

data class NewsArticle(
    val id: String,
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val source: String,
    val publishedAt: String,
    val url: String,
    val topic: NewsTopic,
)
