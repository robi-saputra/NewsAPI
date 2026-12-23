package robi.saputra.newsapi.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DesignSystemContractsTest {

    @Test
    fun normalizeImageUrl_returnsNullForNullOrBlankAndTrimsValidUrls() {
        assertNull(normalizeImageUrl(null))
        assertNull(normalizeImageUrl(""))
        assertNull(normalizeImageUrl("   "))
        assertEquals("https://example.com/a.jpg", normalizeImageUrl(" https://example.com/a.jpg "))
    }
}
