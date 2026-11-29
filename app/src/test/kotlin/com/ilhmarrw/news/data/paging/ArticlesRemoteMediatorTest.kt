package com.ilhmarrw.news.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.InitializeAction
import androidx.paging.RemoteMediator.MediatorResult
import androidx.paging.testing.TestPager
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.ilhmarrw.news.data.FakeNewsApi
import com.ilhmarrw.news.data.local.NewsDatabase
import com.ilhmarrw.news.data.local.entity.ArticleEntity
import com.ilhmarrw.news.data.local.entity.ArticleRemoteKeyEntity
import com.ilhmarrw.news.data.remote.dto.ArticleDto
import com.ilhmarrw.news.data.remote.dto.ArticlesResponse
import com.ilhmarrw.news.domain.model.NewsError
import com.ilhmarrw.news.domain.model.NewsException
import java.io.IOException
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val NOW = 1_000_000_000L
private const val BBC = "bbc-news"

@OptIn(ExperimentalPagingApi::class)
@RunWith(RobolectricTestRunner::class)
class ArticlesRemoteMediatorTest {
  private val db =
    Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), NewsDatabase::class.java)
      .allowMainThreadQueries()
      .build()
  private val dao = db.articleDao()
  private val api = FakeNewsApi()

  @After fun tearDown() = db.close()

  @Test
  fun refreshReplacesTheListWithPageOne() = runTest {
    cache(query = "", "old")
    api.articles = { response(total = 40, "a", "b") }

    val result = mediator().load(LoadType.REFRESH, emptyState())

    assertEquals(false, (result as MediatorResult.Success).endOfPaginationReached)
    assertEquals(listOf("a", "b"), urls())
    assertEquals(ArticleRemoteKeyEntity(BBC, "", nextPage = 2, cachedAt = NOW), dao.remoteKey(BBC, ""))
  }

  @Test
  fun failedRefreshKeepsTheCache() = runTest {
    cache(query = "", "old")
    api.articles = { throw IOException("offline") }

    val result = mediator().load(LoadType.REFRESH, emptyState())

    assertEquals(NewsError.NoConnection, ((result as MediatorResult.Error).throwable as NewsException).error)
    assertEquals(listOf("old"), urls())
  }

  @Test
  fun appendContinuesAfterPageOne() = runTest {
    api.articles = { page -> response(total = 100, *names("p$page", ARTICLES_PAGE_SIZE)) }
    val mediator = mediator()

    mediator.load(LoadType.REFRESH, emptyState())
    mediator.load(LoadType.APPEND, emptyState())

    assertEquals(names("p1", ARTICLES_PAGE_SIZE).toList() + names("p2", ARTICLES_PAGE_SIZE), urls())
    assertEquals(listOf(1, 2), api.articleCalls.map { it.page })
    assertEquals(3, dao.remoteKey(BBC, "")?.nextPage)
  }

  @Test
  fun appendKeepsTheRefreshTimeForTheTtl() = runTest {
    var now = NOW
    api.articles = { page -> response(total = 100, *names("p$page", ARTICLES_PAGE_SIZE)) }
    val mediator = ArticlesRemoteMediator(BBC, "", api, dao, now = { now })

    mediator.load(LoadType.REFRESH, emptyState())
    now += 10.minutes.inWholeMilliseconds
    mediator.load(LoadType.APPEND, emptyState())

    assertEquals(NOW, dao.remoteKey(BBC, "")?.cachedAt)
  }

  @Test
  fun listEndsAtTotalResults() = runTest {
    api.articles = { response(total = 2, "a", "b") }
    val mediator = mediator()

    val refresh = mediator.load(LoadType.REFRESH, emptyState())
    val append = mediator.load(LoadType.APPEND, emptyState())

    assertTrue((refresh as MediatorResult.Success).endOfPaginationReached)
    assertTrue((append as MediatorResult.Success).endOfPaginationReached)
    assertEquals(1, api.articleCalls.size)
  }

  @Test
  fun freePlanResultLimitEndsTheListInsteadOfFailing() = runTest {
    api.articles = { page ->
      if (page == 1) response(total = 500, *names("p1", ARTICLES_PAGE_SIZE))
      else throw NewsException(NewsError.ResultsLimitReached)
    }
    val mediator = mediator()
    mediator.load(LoadType.REFRESH, emptyState())

    val result = mediator.load(LoadType.APPEND, emptyState())

    assertTrue((result as MediatorResult.Success).endOfPaginationReached)
    assertNull(dao.remoteKey(BBC, "")?.nextPage)
  }

  @Test
  fun removedAndUrlLessArticlesAreSkipped() = runTest {
    api.articles = {
      ArticlesResponse(
        totalResults = 3,
        articles = listOf(dto("a"), dto("gone", title = "[Removed]"), ArticleDto(url = null, title = "No link")),
      )
    }

    mediator().load(LoadType.REFRESH, emptyState())

    assertEquals(listOf("a"), urls())
  }

  @Test
  fun searchIsCachedSeparatelyFromTheFullList() = runTest {
    cache(query = "", "full")
    api.articles = { response(total = 1, "ai-story") }

    mediator(query = "ai").load(LoadType.REFRESH, emptyState())

    assertEquals(listOf("full"), urls(query = ""))
    assertEquals(listOf("ai-story"), urls(query = "ai"))
    assertEquals("ai*", api.articleCalls.single().query)
  }

  @Test
  fun queryEndingInAQuoteIsSentAsTyped() = runTest {
    mediator(query = "\"kina kaller\"").load(LoadType.REFRESH, emptyState())

    assertEquals("\"kina kaller\"", api.articleCalls.single().query)
  }

  @Test
  fun fullListSendsNoSearchParameter() = runTest {
    mediator().load(LoadType.REFRESH, emptyState())

    assertNull(api.articleCalls.single().query)
  }

  @Test
  fun emptyCacheLaunchesRefresh() = runTest {
    assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator().initialize())
  }

  @Test
  fun cacheYoungerThanTtlSkipsRefresh() = runTest {
    dao.upsertKey(ArticleRemoteKeyEntity(BBC, "", nextPage = 2, cachedAt = NOW - 10.minutes.inWholeMilliseconds))

    assertEquals(InitializeAction.SKIP_INITIAL_REFRESH, mediator().initialize())
  }

  @Test
  fun cacheOlderThanTtlLaunchesRefresh() = runTest {
    dao.upsertKey(ArticleRemoteKeyEntity(BBC, "", nextPage = 2, cachedAt = NOW - 20.minutes.inWholeMilliseconds))

    assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator().initialize())
  }

  private fun mediator(query: String = "") = ArticlesRemoteMediator(BBC, query, api, dao, now = { NOW })

  private suspend fun cache(query: String, vararg urls: String) {
    dao.replaceWithFirstPage(
      urls.mapIndexed { i, url -> ArticleEntity(url, BBC, query, i, url, "", null, null, null) },
      ArticleRemoteKeyEntity(BBC, query, nextPage = null, cachedAt = NOW),
    )
  }

  private suspend fun urls(query: String = ""): List<String> {
    val page = TestPager(PagingConfig(pageSize = 100), dao.pagingSource(BBC, query)).refresh()
    return (page as PagingSource.LoadResult.Page).data.map { it.url }
  }

  private fun emptyState() =
    PagingState<Int, ArticleEntity>(listOf(), null, PagingConfig(ARTICLES_PAGE_SIZE), 0)

  private fun names(prefix: String, count: Int) = Array(count) { "$prefix-$it" }

  private fun response(total: Int, vararg urls: String) =
    ArticlesResponse(totalResults = total, articles = urls.map { dto(it) })

  private fun dto(url: String, title: String = "Title $url") = ArticleDto(url = url, title = title)
}
