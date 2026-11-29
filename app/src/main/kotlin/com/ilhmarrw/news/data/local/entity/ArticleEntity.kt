package com.ilhmarrw.news.data.local.entity

import androidx.room.Entity
import androidx.room.Index

/** One row per article per list: the same article in a search and in the full list is two rows. */
@Entity(
  tableName = "articles",
  primaryKeys = ["url", "sourceId", "query"],
  indices = [Index("sourceId", "query", "position")],
)
data class ArticleEntity(
  val url: String,
  val sourceId: String,
  val query: String,
  val position: Int,
  val title: String,
  val description: String,
  val author: String?,
  val imageUrl: String?,
  val publishedAtMillis: Long?,
)

/** Paging bookmark per list: the next page to fetch (null at the end) and when page 1 was fetched. */
@Entity(tableName = "remote_keys", primaryKeys = ["sourceId", "query"])
data class ArticleRemoteKeyEntity(
  val sourceId: String,
  val query: String,
  val nextPage: Int?,
  val cachedAt: Long,
)
