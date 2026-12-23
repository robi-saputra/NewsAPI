package robi.saputra.newsapi.core.data.mapper

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test
import robi.saputra.newsapi.data.mapper.toDomain
import robi.saputra.newsapi.data.remote.NewsApiResponseDto
import robi.saputra.newsapi.data.remote.NewsArticleDto
import robi.saputra.newsapi.data.remote.NewsSourceDto
import robi.saputra.newsapi.domain.model.NewsTopic

class NewsMapperTest {

    @Test
    fun gson_parsesNewsApiResponseAndArticleFields() {
        val json = """
            {
              "status": "ok",
              "totalResults": 1,
              "articles": [{
                "source": {"id": "bbc-news", "name": "BBC News"},
                "title": "A headline",
                "description": "Summary",
                "url": "https://example.com/story",
                "urlToImage": "https://example.com/image.jpg",
                "publishedAt": "2026-12-23T08:00:00Z"
              }]
            }
        """.trimIndent()

        val response = Gson().fromJson(json, NewsApiResponseDto::class.java)

        assertEquals("ok", response.status)
        assertEquals(1, response.totalResults)
        assertEquals("A headline", response.articles?.single()?.title)
        assertEquals("BBC News", response.articles?.single()?.source?.name)
    }

    @Test
    fun toDomain_mapsAndTrimsUsableArticle() {
        val article = NewsArticleDto(
            source = NewsSourceDto(id = "bbc", name = " BBC News "),
            title = " A headline ",
            description = "Summary",
            url = " https://example.com/story ",
            urlToImage = " https://example.com/image.jpg ",
            publishedAt = "2026-12-23T08:00:00Z",
        ).toDomain(NewsTopic.WORLD)

        assertNotNull(article)
        assertEquals("A headline", article?.title)
        assertEquals("BBC News", article?.source)
        assertEquals("https://example.com/story", article?.url)
        assertEquals("https://example.com/image.jpg", article?.imageUrl)
        assertEquals(NewsTopic.WORLD, article?.topic)
    }

    @Test
    fun toDomain_dropsBlankTitleBlankUrlAndRemovedArticle() {
        assertNull(
            NewsArticleDto(
                title = "  ",
                url = "https://example.com/story",
            ).toDomain(NewsTopic.WORLD),
        )
        assertNull(
            NewsArticleDto(
                title = "A headline",
                url = " ",
            ).toDomain(NewsTopic.WORLD),
        )
        assertNull(
            NewsArticleDto(
                title = "[rEmOvEd]",
                url = "https://example.com/story",
            ).toDomain(NewsTopic.WORLD),
        )
    }

    @Test
    fun toDomain_normalizesBlankImageUrlToNull() {
        val article = NewsArticleDto(
            title = "A headline",
            url = "https://example.com/story",
            urlToImage = "   ",
        ).toDomain(NewsTopic.WORLD)

        assertNotNull(article)
        assertNull(article?.imageUrl)
    }
}
