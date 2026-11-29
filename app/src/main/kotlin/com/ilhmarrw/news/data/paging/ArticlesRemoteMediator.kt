package com.ilhmarrw.news.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.ilhmarrw.news.data.local.dao.ArticleDao
import com.ilhmarrw.news.data.local.entity.ArticleEntity
import com.ilhmarrw.news.data.local.entity.ArticleRemoteKeyEntity
import com.ilhmarrw.news.data.mapper.toEntityOrNull
import com.ilhmarrw.news.data.remote.NewsApi
import com.ilhmarrw.news.data.remote.toNewsException
import com.ilhmarrw.news.domain.model.NewsError
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.minutes

internal const val ARTICLES_PAGE_SIZE = 20
internal val ARTICLES_TTL_MILLIS = 15.minutes.inWholeMilliseconds

/** One list per (source, query): the full list and each search are cached separately. */
@OptIn(ExperimentalPagingApi::class)
class ArticlesRemoteMediator(
  private val sourceId: String,
  private val query: String,
  private val api: NewsApi,
  private val dao: ArticleDao,
  private val now: () -> Long = System::currentTimeMillis,
) : RemoteMediator<Int, ArticleEntity>() {

  override suspend fun initialize(): InitializeAction {
    val cachedAt = dao.remoteKey(sourceId, query)?.cachedAt
    return if (cachedAt != null && now() - cachedAt < ARTICLES_TTL_MILLIS) {
      InitializeAction.SKIP_INITIAL_REFRESH
    } else {
      InitializeAction.LAUNCH_INITIAL_REFRESH
    }
  }

  override suspend fun load(loadType: LoadType, state: PagingState<Int, ArticleEntity>): MediatorResult {
    val key = if (loadType == LoadType.REFRESH) null else dao.remoteKey(sourceId, query)
    val page =
      when (loadType) {
        LoadType.REFRESH -> 1
        LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
        LoadType.APPEND -> key?.nextPage ?: return MediatorResult.Success(endOfPaginationReached = true)
      }

    return try {
      val response = api.getArticles(sourceId, query.toSearchTerm(), page, ARTICLES_PAGE_SIZE)
      val end = response.articles.isEmpty() || page * ARTICLES_PAGE_SIZE >= response.totalResults
      // Positions follow the API's order across pages; skipped articles just leave a gap.
      val articles =
        response.articles.mapIndexedNotNull { index, dto ->
          dto.toEntityOrNull(sourceId, query, position = (page - 1) * ARTICLES_PAGE_SIZE + index)
        }
      val nextPage = if (end) null else page + 1

      if (loadType == LoadType.REFRESH) {
        // Replace only after the fetch succeeded: a failed refresh keeps the old cache on screen.
        dao.replaceWithFirstPage(articles, ArticleRemoteKeyEntity(sourceId, query, nextPage, now()))
      } else {
        // Appending doesn't make page 1 fresher, so the TTL clock keeps its refresh time.
        val cachedAt = key?.cachedAt ?: now()
        dao.appendPage(articles, ArticleRemoteKeyEntity(sourceId, query, nextPage, cachedAt))
      }
      MediatorResult.Success(endOfPaginationReached = end)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val error = e.toNewsException()
      if (error.error == NewsError.ResultsLimitReached) {
        // The free plan's 100-result cap: the list is as long as it can get, not broken.
        key?.let { dao.upsertKey(it.copy(nextPage = null)) }
        MediatorResult.Success(endOfPaginationReached = true)
      } else {
        MediatorResult.Error(error)
      }
    }
  }
}

// NewsAPI matches whole words, so "kalle" misses "kaller". A trailing `*` lets the word being
// typed match as a prefix; a query ending in a quote or operator is sent as typed.
// ponytail: `*` is undocumented (works as of 2026-11); drop it if the API starts rejecting it.
private fun String.toSearchTerm(): String? =
  ifEmpty { null }?.let { if (it.last().isLetterOrDigit()) "$it*" else it }
