package com.ilhmarrw.news.domain.model

import java.net.URI
import java.time.Instant

data class Article(
  val url: String,
  val title: String,
  val description: String,
  val author: String?,
  val imageUrl: String?,
  val publishedAt: Instant?,
) {
  /** Only real web pages open in the reader; NewsAPI sometimes sends blank or malformed URLs. */
  val canOpen: Boolean
    get() {
      val uri = runCatching { URI(url) }.getOrNull() ?: return false
      return uri.scheme in setOf("http", "https") && !uri.host.isNullOrEmpty()
    }
}

/** NewsAPI keeps taken-down articles in results with the title "[Removed]"; they aren't news. */
fun isRemovedArticle(title: String?): Boolean = title == "[Removed]"
