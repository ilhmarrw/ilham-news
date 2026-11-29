package com.ilhmarrw.news.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.ilhmarrw.news.data.local.dao.SourceDao
import com.ilhmarrw.news.data.mapper.toDomain
import com.ilhmarrw.news.data.paging.SourcesRemoteMediator
import com.ilhmarrw.news.data.remote.NewsApi
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.Source
import com.ilhmarrw.news.domain.repository.SourceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val SOURCES_PAGE_SIZE = 15

class SourceRepositoryImpl @Inject constructor(private val api: NewsApi, private val dao: SourceDao) :
  SourceRepository {

  @OptIn(ExperimentalPagingApi::class)
  override fun sources(category: Category, query: String): Flow<PagingData<Source>> =
    Pager(
        config = PagingConfig(pageSize = SOURCES_PAGE_SIZE),
        remoteMediator = SourcesRemoteMediator(category, api, dao),
        pagingSourceFactory = { dao.pagingSource(category.apiValue, query) },
      )
      .flow
      .map { page -> page.map { it.toDomain() } }
}
