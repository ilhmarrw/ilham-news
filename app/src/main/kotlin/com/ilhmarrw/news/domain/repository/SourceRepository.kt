package com.ilhmarrw.news.domain.repository

import androidx.paging.PagingData
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.Source
import kotlinx.coroutines.flow.Flow

interface SourceRepository {
  fun sources(category: Category, query: String): Flow<PagingData<Source>>
}
