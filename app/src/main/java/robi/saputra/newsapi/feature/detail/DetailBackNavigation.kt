package robi.saputra.newsapi.feature.detail

internal fun dispatchDetailBack(
    canGoBackInWebView: Boolean,
    webViewBack: () -> Unit,
    appBack: () -> Unit,
) {
    if (canGoBackInWebView) {
        webViewBack()
    } else {
        appBack()
    }
}
