package com.ilhmarrw.news.data

import com.ilhmarrw.news.data.remote.NewsApi
import com.ilhmarrw.news.data.remote.dto.ArticlesResponse
import com.ilhmarrw.news.data.remote.dto.SourcesResponse

class FakeNewsApi : NewsApi {
  var sources: () -> SourcesResponse = { SourcesResponse(emptyList()) }

  /** Answers by page number; throw from it to simulate a failure. */
  var articles: (page: Int) -> ArticlesResponse = { ArticlesResponse() }

  data class ArticlesCall(val sourceId: String, val query: String?, val page: Int, val pageSize: Int)

  val articleCalls = mutableListOf<ArticlesCall>()

  override suspend fun getSources(category: String) = sources()

  override suspend fun getArticles(
    sourceId: String,
    query: String?,
    page: Int,
    pageSize: Int,
    sortBy: String,
  ): ArticlesResponse {
    articleCalls += ArticlesCall(sourceId, query, page, pageSize)
    return articles(page)
  }
}
