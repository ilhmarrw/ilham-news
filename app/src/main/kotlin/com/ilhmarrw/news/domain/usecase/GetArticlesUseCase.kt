package com.ilhmarrw.news.domain.usecase

import androidx.paging.PagingData
import com.ilhmarrw.news.domain.model.Article
import com.ilhmarrw.news.domain.repository.ArticleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetArticlesUseCase @Inject constructor(private val repository: ArticleRepository) {
  operator fun invoke(sourceId: String, query: String): Flow<PagingData<Article>> =
    repository.articles(sourceId, normalizeQuery(query))
}
