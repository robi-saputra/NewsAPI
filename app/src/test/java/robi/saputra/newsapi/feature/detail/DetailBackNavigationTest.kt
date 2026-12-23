package robi.saputra.newsapi.feature.detail

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DetailBackNavigationTest {
    @Test
    fun webHistoryIsUsedBeforeLeavingDetail() {
        var webBack = false
        var appBack = false

        dispatchDetailBack(
            canGoBackInWebView = true,
            webViewBack = { webBack = true },
            appBack = { appBack = true },
        )

        assertTrue(webBack)
        assertFalse(appBack)
    }

    @Test
    fun appBackIsUsedWhenWebViewHasNoHistory() {
        var webBack = false
        var appBack = false

        dispatchDetailBack(
            canGoBackInWebView = false,
            webViewBack = { webBack = true },
            appBack = { appBack = true },
        )

        assertFalse(webBack)
        assertTrue(appBack)
    }
}
