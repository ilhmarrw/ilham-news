package com.ilhmarrw.news.data.mapper

import com.ilhmarrw.news.data.local.entity.ArticleEntity
import com.ilhmarrw.news.data.remote.dto.ArticleDto
import com.ilhmarrw.news.domain.model.Article
import com.ilhmarrw.news.domain.model.isRemovedArticle
import java.time.Instant

/** Null for rows that can't be shown: no URL to key or open them, or taken down. */
fun ArticleDto.toEntityOrNull(sourceId: String, query: String, position: Int): ArticleEntity? {
  val url = url?.takeIf { it.isNotBlank() } ?: return null
  if (isRemovedArticle(title)) return null
  return ArticleEntity(
    url = url,
    sourceId = sourceId,
    query = query,
    position = position,
    title = title.orEmpty(),
    description = description.orEmpty(),
    author = author?.takeIf { it.isNotBlank() },
    imageUrl = urlToImage?.takeIf { it.isNotBlank() },
    publishedAtMillis = publishedAt?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() },
  )
}

fun ArticleEntity.toDomain() =
  Article(
    url = url,
    title = title,
    description = description,
    author = author,
    imageUrl = imageUrl,
    publishedAt = publishedAtMillis?.let(Instant::ofEpochMilli),
  )
