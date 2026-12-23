package robi.saputra.newsapi.feature.detail

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import robi.saputra.newsapi.app.navigation.isSafePublisherUrl

@Composable
internal fun NewsArticleWebView(
    url: String?,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit,
    onBackAvailabilityChanged: (Boolean) -> Unit,
) {
    key(url) {
        var webView: WebView? = null
        AndroidView(
            modifier = modifier,
            factory = { viewContext ->
                WebView(viewContext).apply {
                    settings.javaScriptEnabled = false
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest,
                        ): Boolean = !request.url.toString().isSafePublisherUrl()

                        override fun doUpdateVisitedHistory(
                            view: WebView,
                            url: String?,
                            isReload: Boolean,
                        ) {
                            onBackAvailabilityChanged(view.canGoBack())
                        }

                        override fun onPageFinished(view: WebView, url: String?) {
                            onBackAvailabilityChanged(view.canGoBack())
                        }
                    }
                    webView = this
                    onWebViewCreated(this)
                    url?.takeIf(String?::isSafePublisherUrl)?.let(::loadUrl)
                }
            },
            update = {},
        )
        DisposableEffect(url) {
            onDispose {
                webView?.apply {
                    stopLoading()
                    webViewClient = WebViewClient()
                    destroy()
                }
            }
        }
    }
}
