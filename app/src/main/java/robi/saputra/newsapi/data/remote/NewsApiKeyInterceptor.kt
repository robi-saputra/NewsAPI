package robi.saputra.newsapi.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class NewsApiKeyInterceptor(
    apiKey: String,
) : Interceptor {
    private val apiKey = apiKey.trim()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val authenticatedRequest = if (apiKey.isEmpty()) {
            request
        } else {
            request.newBuilder()
                .header("X-Api-Key", apiKey)
                .build()
        }
        return chain.proceed(authenticatedRequest)
    }
}
