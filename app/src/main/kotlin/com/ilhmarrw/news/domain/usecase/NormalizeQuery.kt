package com.ilhmarrw.news.domain.usecase

private val WHITESPACE = Regex("\\s+")

/** "  BBC   News " and "bbc news" are the same search, so they share one cache entry. */
internal fun normalizeQuery(query: String): String = query.trim().replace(WHITESPACE, " ").lowercase()
