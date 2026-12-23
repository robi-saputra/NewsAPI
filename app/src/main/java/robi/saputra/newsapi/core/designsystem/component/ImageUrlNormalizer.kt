package robi.saputra.newsapi.core.designsystem.component

/**
 * Normalizes a raw image URL: blank or whitespace-only values become `null`
 * so components render a sized placeholder instead of firing an invalid
 * network request or collapsing their layout.
 */
fun normalizeImageUrl(raw: String?): String? = raw?.trim()?.takeIf { it.isNotEmpty() }
