package robi.saputra.newsapi.app.navigation

import com.google.gson.Gson
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class NewsDetailRouteData(
    val title: String,
    val imageUrl: String?,
    val source: String,
    val publishedAt: String,
    val description: String?,
    val articleUrl: String?,
    val category: String? = null,
) {
    fun toRoute(): String {
        val json = Gson().toJson(this)
        // A plus is literal inside a navigation path; use percent-20 for spaces.
        val payload = URLEncoder.encode(json, StandardCharsets.UTF_8.name())
            .replace("+", "%20")
        return "$NEWS_DETAIL_ROUTE/$payload"
    }
}

fun decodeNewsDetailRoute(route: String): NewsDetailRouteData? {
    val payload = route.removePrefix("$NEWS_DETAIL_ROUTE/")
        .takeIf { it != route && it.isNotBlank() }
        ?: return null
    return runCatching {
        // Navigation may already have URI-decoded the route argument.
        val json = if (payload.startsWith("{")) {
            payload
        } else {
            URLDecoder.decode(payload, StandardCharsets.UTF_8.name())
        }
        Gson().fromJson(json, NewsDetailRouteData::class.java)
    }.getOrNull()?.takeIf {
        it.title.isNotBlank() && it.source.isNotBlank() && it.publishedAt.isNotBlank()
    }
}

fun String?.isSafePublisherUrl(): Boolean {
    if (this.isNullOrBlank()) return false
    return runCatching {
        val uri = URI(trim())
        (uri.scheme.equals("http", ignoreCase = true) ||
            uri.scheme.equals("https", ignoreCase = true)) &&
            !uri.host.isNullOrBlank()
    }.getOrDefault(false)
}

fun shouldShowBottomBar(route: String?): Boolean =
    route?.startsWith("$NEWS_DETAIL_ROUTE/") != true

const val NEWS_DETAIL_ROUTE = "news-detail"
