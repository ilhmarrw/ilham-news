package com.ilhmarrw.news.data.remote

import com.ilhmarrw.news.data.remote.dto.SourcesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {
  /** Returns the whole category in one response; this endpoint has no paging or search. */
  @GET("v2/top-headlines/sources")
  suspend fun getSources(@Query("category") category: String): SourcesResponse
}
