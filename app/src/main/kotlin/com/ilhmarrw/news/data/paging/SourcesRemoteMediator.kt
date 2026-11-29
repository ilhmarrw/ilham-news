package com.ilhmarrw.news.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.ilhmarrw.news.data.local.dao.SourceDao
import com.ilhmarrw.news.data.local.entity.SourceEntity
import com.ilhmarrw.news.data.mapper.toEntity
import com.ilhmarrw.news.data.remote.NewsApi
import com.ilhmarrw.news.data.remote.toNewsException
import com.ilhmarrw.news.domain.model.Category
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.hours

internal val SOURCES_TTL_MILLIS = 24.hours.inWholeMilliseconds

/**
 * The sources endpoint returns a whole category at once, so only REFRESH hits the network;
 * paging and search run on the Room copy.
 */
@OptIn(ExperimentalPagingApi::class)
class SourcesRemoteMediator(
  private val category: Category,
  private val api: NewsApi,
  private val dao: SourceDao,
  private val now: () -> Long = System::currentTimeMillis,
) : RemoteMediator<Int, SourceEntity>() {

  override suspend fun initialize(): InitializeAction {
    val cachedAt = dao.oldestCachedAt(category.apiValue)
    return if (cachedAt != null && now() - cachedAt < SOURCES_TTL_MILLIS) {
      InitializeAction.SKIP_INITIAL_REFRESH
    } else {
      InitializeAction.LAUNCH_INITIAL_REFRESH
    }
  }

  override suspend fun load(loadType: LoadType, state: PagingState<Int, SourceEntity>): MediatorResult {
    if (loadType != LoadType.REFRESH) return MediatorResult.Success(endOfPaginationReached = true)
    return try {
      val sources = api.getSources(category.apiValue).sources
      val cachedAt = now()
      // Replace only after the fetch succeeded: a failed refresh keeps the old cache on screen.
      dao.replaceCategory(category.apiValue, sources.map { it.toEntity(category.apiValue, cachedAt) })
      MediatorResult.Success(endOfPaginationReached = true)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      MediatorResult.Error(e.toNewsException())
    }
  }
}
