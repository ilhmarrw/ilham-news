package com.ilhmarrw.news.data.remote

import com.ilhmarrw.news.data.remote.dto.ErrorBody
import com.ilhmarrw.news.domain.model.NewsError
import com.ilhmarrw.news.domain.model.NewsException
import java.io.IOException
import kotlinx.serialization.json.Json
import retrofit2.HttpException

private val json = Json { ignoreUnknownKeys = true }

fun Throwable.toNewsException(): NewsException =
  when (this) {
    is NewsException -> this
    is IOException -> NewsException(NewsError.NoConnection, this)
    is HttpException -> NewsException(errorFor(response()?.errorBody()?.string()), this)
    else -> NewsException(NewsError.Unknown, this)
  }

// NewsAPI reuses HTTP statuses (401 for both missing and invalid keys, 429 for two limits),
// so the body's `code` is what tells the cases apart.
private fun errorFor(body: String?): NewsError {
  val code = body?.let { runCatching { json.decodeFromString<ErrorBody>(it).code }.getOrNull() }
  return when (code) {
    "apiKeyMissing", "apiKeyInvalid", "apiKeyDisabled" -> NewsError.InvalidApiKey
    "rateLimited", "apiKeyExhausted" -> NewsError.RateLimited
    "maximumResultsReached" -> NewsError.ResultsLimitReached
    else -> NewsError.Unknown
  }
}
