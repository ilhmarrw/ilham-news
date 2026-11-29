package com.ilhmarrw.news.data.remote

import com.ilhmarrw.news.data.remote.dto.ArticlesResponse
import com.ilhmarrw.news.data.remote.dto.SourcesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
  /** Returns the whole category in one response; this endpoint has no paging or search. */
  @GET("v2/top-headlines/sources")
  suspend fun getSources(@Query("category") category: String): SourcesResponse

  /** [query] null means no search. The free plan stops at 100 results per query. */
  @GET("v2/everything")
  suspend fun getArticles(
    @Query("sources") sourceId: String,
    @Query("q") query: String?,
    @Query("page") page: Int,
    @Query("pageSize") pageSize: Int,
    @Query("sortBy") sortBy: String = "publishedAt",
  ): ArticlesResponse
}
