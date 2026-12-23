package robi.saputra.newsapi.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class NewsDetailRouteCodecTest {

    @Test
    fun routeRoundTrip_preservesUnicodeAndReservedCharacters() {
        val expected = NewsDetailRouteData(
            title = "世界 / climate? & change",
            imageUrl = "https://example.com/image?a=one&b=two",
            source = "News / 世界",
            publishedAt = "Dec 23, 2026",
            description = "A description with /, ?, &, and Unicode 世界.",
            articleUrl = "https://example.com/story?x=one&y=two",
        )

        assertEquals(expected, decodeNewsDetailRoute(expected.toRoute()))
    }

    @Test
    fun routeDecodedByNavigation_preservesSpacesAndLiteralPlusSigns() {
        val expected = NewsDetailRouteData(
            title = "News + analysis for today",
            imageUrl = null,
            source = "Example News",
            publishedAt = "Dec 23, 2026",
            description = "A natural sentence with spaces + a literal plus.",
            articleUrl = "https://example.com/story?q=one+two",
        )
        val encodedPayload = expected.toRoute().substringAfter('/')
        val navigationDecodedPayload = URLDecoder.decode(
            encodedPayload.replace("+", "%2B"),
            StandardCharsets.UTF_8.name(),
        )

        assertEquals(
            expected,
            decodeNewsDetailRoute("$NEWS_DETAIL_ROUTE/$navigationDecodedPayload"),
        )
    }

    @Test
    fun safePublisherUrl_acceptsHttpAndHttpsOnly() {
        assertTrue("https://example.com/story".isSafePublisherUrl())
        assertTrue("http://example.com/story".isSafePublisherUrl())
        assertFalse("javascript:alert(1)".isSafePublisherUrl())
        assertFalse("file:///etc/passwd".isSafePublisherUrl())
        assertFalse("intent://example.com#Intent;scheme=https;end".isSafePublisherUrl())
        assertFalse("https:///missing-host".isSafePublisherUrl())
        assertFalse("not a url".isSafePublisherUrl())
        assertFalse(null.isSafePublisherUrl())
    }

    @Test
    fun decode_invalidPayloadReturnsNull() {
        assertNull(decodeNewsDetailRoute("news-detail/not-base64"))
    }

    @Test
    fun bottomBar_isHiddenOnlyOnDetailDestination() {
        assertFalse(shouldShowBottomBar("news-detail/payload"))
        assertTrue(shouldShowBottomBar("home"))
        assertTrue(shouldShowBottomBar(null))
    }
}
