package com.ilhmarrw.news.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable data class SourcesResponse(val sources: List<SourceDto>)

@Serializable
data class SourceDto(
  val id: String,
  val name: String,
  val description: String? = null,
  val url: String? = null,
  val language: String? = null,
  val country: String? = null,
)

/** NewsAPI error body: `{"status":"error","code":"apiKeyInvalid","message":"..."}`. */
@Serializable data class ErrorBody(val code: String? = null, val message: String? = null)
