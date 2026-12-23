package robi.saputra.newsapi.feature.home

import robi.saputra.newsapi.core.designsystem.component.UiArticleCard
import robi.saputra.newsapi.core.designsystem.component.UiNewsItemCard

data class TopicItem(
    val id: String,
    val name: String,
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedTopic: String = "World",
    val hottestArticles: List<UiArticleCard> = emptyList(),
    val topics: List<TopicItem> = emptyList(),
    val feedArticles: List<UiNewsItemCard> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
    val bookmarkedUrls: Set<String> = emptySet(),
    val searchResultsAreRemote: Boolean = false,
) {
    val filteredFeedArticles: List<UiNewsItemCard>
        get() {
            val query = searchQuery.trim()
            return if (query.isEmpty()) {
                feedArticles.filter { it.category.equals(selectedTopic, ignoreCase = true) }
            } else if (searchResultsAreRemote) {
                feedArticles
            } else {
                feedArticles.filter { article ->
                    article.title.contains(query, ignoreCase = true) ||
                        article.source.contains(query, ignoreCase = true) ||
                        article.category.orEmpty().contains(query, ignoreCase = true)
                }
            }
        }

    fun toggleBookmark(articleId: String): HomeUiState = copy(
        bookmarkedIds = if (articleId in bookmarkedIds) {
            bookmarkedIds - articleId
        } else {
            bookmarkedIds + articleId
        },
    )
}

object HomeSampleData {

    fun defaultState(): HomeUiState = HomeUiState(
        isLoading = false,
        errorMessage = null,
        searchQuery = "",
        selectedTopic = "World",
        hottestArticles = listOf(
            UiArticleCard(
                title = "AI-created images lose US copyrights in test for new technology",
                imageUrl = "https://picsum.photos/seed/nova-hottest-ai/800/600",
                source = "CNBCTV18",
                publishedAt = "1 day ago",
                category = "Technology",
            ),
            UiArticleCard(
                title = "Zip losses balloon to $240m despite revenue surge",
                imageUrl = "https://picsum.photos/seed/nova-hottest-zip/800/600",
                source = "News.com.au",
                publishedAt = "2 days ago",
                category = "Business",
            ),
            UiArticleCard(
                title = "Markets rally as central banks signal steadier rates ahead",
                imageUrl = "https://picsum.photos/seed/nova-hottest-markets/800/600",
                source = "Reuters",
                publishedAt = "3 hours ago",
                category = "Business",
            ),
        ),
        topics = listOf(
            TopicItem(id = "world", name = "World"),
            TopicItem(id = "sports", name = "Sports"),
            TopicItem(id = "business", name = "Business"),
            TopicItem(id = "politics", name = "Politics"),
            TopicItem(id = "technology", name = "Technology"),
        ),
        feedArticles = listOf(
            UiNewsItemCard(
                id = "1",
                title = "The woman whose stolen images were used to scam men out of thousands",
                imageUrl = "https://picsum.photos/seed/nova-feed-bbc/400/400",
                source = "BBC",
                publishedAt = "7 hrs ago",
                category = "World",
                readingTime = "4 min read",
            ),
            UiNewsItemCard(
                id = "2",
                title = "Champions League semi-final delivers an instant classic in Madrid",
                imageUrl = "https://picsum.photos/seed/nova-feed-sports/400/400",
                source = "ESPN",
                publishedAt = "9 hrs ago",
                category = "Sports",
                readingTime = "6 min read",
            ),
            UiNewsItemCard(
                id = "3",
                title = "Zip losses balloon to $240m despite revenue surge",
                imageUrl = "https://picsum.photos/seed/nova-feed-zip/400/400",
                source = "News.com.au",
                publishedAt = "12 hrs ago",
                category = "Business",
                readingTime = "3 min read",
            ),
            UiNewsItemCard(
                id = "4",
                title = "Senators reach tentative deal on spending framework",
                imageUrl = "https://picsum.photos/seed/nova-feed-politics/400/400",
                source = "The Hill",
                publishedAt = "14 hrs ago",
                category = "Politics",
                readingTime = "5 min read",
            ),
            UiNewsItemCard(
                id = "5",
                title = "AI-created images lose US copyrights in test for new technology",
                imageUrl = "https://picsum.photos/seed/nova-feed-ai/400/400",
                source = "CNBCTV18",
                publishedAt = "1 day ago",
                category = "Technology",
                readingTime = "4 min read",
            ),
            UiNewsItemCard(
                id = "6",
                title = "Pacific island nations urge stronger climate commitments",
                imageUrl = "https://picsum.photos/seed/nova-feed-climate/400/400",
                source = "The Guardian",
                publishedAt = "1 day ago",
                category = "World",
                readingTime = "5 min read",
            ),
            UiNewsItemCard(
                id = "7",
                title = "Marathon world record falls in Berlin",
                imageUrl = "https://picsum.photos/seed/nova-feed-marathon/400/400",
                source = "AP News",
                publishedAt = "1 day ago",
                category = "Sports",
                readingTime = "3 min read",
            ),
            UiNewsItemCard(
                id = "8",
                title = "Retail giant beats forecasts as holiday spending holds firm",
                imageUrl = "https://picsum.photos/seed/nova-feed-retail/400/400",
                source = "Bloomberg",
                publishedAt = "2 days ago",
                category = "Business",
                readingTime = "4 min read",
            ),
        ),
    )
}
