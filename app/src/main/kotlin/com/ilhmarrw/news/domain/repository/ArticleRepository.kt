package com.ilhmarrw.news.domain.repository

import androidx.paging.PagingData
import com.ilhmarrw.news.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface ArticleRepository {
  fun articles(sourceId: String, query: String): Flow<PagingData<Article>>
}
