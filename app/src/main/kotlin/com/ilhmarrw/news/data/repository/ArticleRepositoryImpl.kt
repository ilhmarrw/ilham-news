package com.ilhmarrw.news.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.ilhmarrw.news.data.local.dao.ArticleDao
import com.ilhmarrw.news.data.mapper.toDomain
import com.ilhmarrw.news.data.paging.ARTICLES_PAGE_SIZE
import com.ilhmarrw.news.data.paging.ArticlesRemoteMediator
import com.ilhmarrw.news.data.remote.NewsApi
import com.ilhmarrw.news.domain.model.Article
import com.ilhmarrw.news.domain.repository.ArticleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val ARTICLES_PREFETCH_DISTANCE = 5

class ArticleRepositoryImpl @Inject constructor(private val api: NewsApi, private val dao: ArticleDao) :
  ArticleRepository {

  @OptIn(ExperimentalPagingApi::class)
  override fun articles(sourceId: String, query: String): Flow<PagingData<Article>> =
    Pager(
        // Paging's defaults (first load 3 pages, prefetch a page ahead) made one search cost
        // 4 requests before any scrolling; the free plan allows 100 a day.
        config =
          PagingConfig(
            pageSize = ARTICLES_PAGE_SIZE,
            initialLoadSize = ARTICLES_PAGE_SIZE,
            prefetchDistance = ARTICLES_PREFETCH_DISTANCE,
          ),
        remoteMediator = ArticlesRemoteMediator(sourceId, query, api, dao),
        pagingSourceFactory = { dao.pagingSource(sourceId, query) },
      )
      .flow
      .map { page -> page.map { it.toDomain() } }
}
