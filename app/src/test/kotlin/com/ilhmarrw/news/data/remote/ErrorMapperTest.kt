package com.ilhmarrw.news.data.remote

import com.ilhmarrw.news.di.createRetrofit
import com.ilhmarrw.news.domain.model.NewsError
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ErrorMapperTest {
  private val server = MockWebServer()
  private lateinit var api: NewsApi

  @Before
  fun setUp() {
    server.start()
    api = createRetrofit(server.url("/").toString(), OkHttpClient()).create(NewsApi::class.java)
  }

  @After fun tearDown() = server.close()

  // Bodies copied from real NewsAPI responses.
  @Test fun missingKey() = assertMaps(401, newsApiError("apiKeyMissing"), NewsError.InvalidApiKey)

  @Test fun invalidKey() = assertMaps(401, newsApiError("apiKeyInvalid"), NewsError.InvalidApiKey)

  @Test fun rateLimited() = assertMaps(429, newsApiError("rateLimited"), NewsError.RateLimited)

  @Test
  fun resultsLimit() = assertMaps(426, newsApiError("maximumResultsReached"), NewsError.ResultsLimitReached)

  @Test fun unknownCode() = assertMaps(500, newsApiError("unexpectedError"), NewsError.Unknown)

  @Test fun bodyNotJson() = assertMaps(502, "<html>Bad Gateway</html>", NewsError.Unknown)

  @Test
  fun serverUnreachable() = runTest {
    server.close()
    assertEquals(NewsError.NoConnection, errorOf { api.getSources("general") })
  }

  private fun assertMaps(status: Int, body: String, expected: NewsError) = runTest {
    server.enqueue(MockResponse.Builder().code(status).body(body).build())
    assertEquals(expected, errorOf { api.getSources("general") })
  }

  private suspend fun errorOf(call: suspend () -> Unit): NewsError =
    try {
      call()
      error("expected the call to fail")
    } catch (e: Exception) {
      e.toNewsException().error
    }

  private fun newsApiError(code: String) =
    """{"status":"error","code":"$code","message":"Message for $code."}"""
}
