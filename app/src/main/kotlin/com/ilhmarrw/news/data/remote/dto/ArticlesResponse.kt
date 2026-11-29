package com.ilhmarrw.news.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ArticlesResponse(val totalResults: Int = 0, val articles: List<ArticleDto> = emptyList())

@Serializable
data class ArticleDto(
  val url: String? = null,
  val title: String? = null,
  val description: String? = null,
  val author: String? = null,
  val urlToImage: String? = null,
  val publishedAt: String? = null,
)
