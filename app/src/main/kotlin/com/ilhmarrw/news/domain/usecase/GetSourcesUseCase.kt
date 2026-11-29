package com.ilhmarrw.news.domain.usecase

import androidx.paging.PagingData
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.Source
import com.ilhmarrw.news.domain.repository.SourceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetSourcesUseCase @Inject constructor(private val repository: SourceRepository) {
  operator fun invoke(category: Category, query: String): Flow<PagingData<Source>> =
    repository.sources(category, normalizeQuery(query))
}
