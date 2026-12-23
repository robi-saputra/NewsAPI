package robi.saputra.newsapi.data.remote

data class NewsApiResponseDto(
    val status: String? = null,
    val totalResults: Int? = null,
    val articles: List<NewsArticleDto>? = null,
    val code: String? = null,
    val message: String? = null,
)

data class NewsArticleDto(
    val source: NewsSourceDto? = null,
    val author: String? = null,
    val title: String? = null,
    val description: String? = null,
    val url: String? = null,
    val urlToImage: String? = null,
    val publishedAt: String? = null,
    val content: String? = null,
)

data class NewsSourceDto(
    val id: String? = null,
    val name: String? = null,
)
