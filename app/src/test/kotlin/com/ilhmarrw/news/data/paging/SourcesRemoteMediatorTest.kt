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
import com.ilhmarrw.news.data.local.NewsDatabase
import com.ilhmarrw.news.data.local.SourceEntity
import com.ilhmarrw.news.data.remote.NewsApi
import com.ilhmarrw.news.data.remote.dto.SourceDto
import com.ilhmarrw.news.data.remote.dto.SourcesResponse
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.NewsError
import com.ilhmarrw.news.domain.model.NewsException
import java.io.IOException
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val NOW = 1_000_000_000L

@OptIn(ExperimentalPagingApi::class)
@RunWith(RobolectricTestRunner::class)
class SourcesRemoteMediatorTest {
  private val db =
    Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), NewsDatabase::class.java)
      .allowMainThreadQueries()
      .build()
  private val dao = db.sourceDao()
  private val api = FakeNewsApi()
  private val mediator = SourcesRemoteMediator(Category.Technology, api, dao, now = { NOW })

  @After fun tearDown() = db.close()

  @Test
  fun refreshReplacesTheCategoryCache() = runTest {
    dao.replaceCategory("technology", listOf(entity("old", "technology")))
    api.response = { SourcesResponse(listOf(dto("wired"), dto("the-verge"))) }

    val result = mediator.load(LoadType.REFRESH, emptyState())

    assertTrue(result is MediatorResult.Success)
    assertEquals(listOf("the-verge", "wired"), ids("technology"))
  }

  @Test
  fun refreshLeavesOtherCategoriesAlone() = runTest {
    dao.replaceCategory("sports", listOf(entity("espn", "sports")))
    api.response = { SourcesResponse(listOf(dto("wired"))) }

    mediator.load(LoadType.REFRESH, emptyState())

    assertEquals(listOf("espn"), ids("sports"))
  }

  @Test
  fun failedRefreshKeepsTheCache() = runTest {
    dao.replaceCategory("technology", listOf(entity("wired", "technology")))
    api.response = { throw IOException("offline") }

    val result = mediator.load(LoadType.REFRESH, emptyState())

    val error = (result as MediatorResult.Error).throwable as NewsException
    assertEquals(NewsError.NoConnection, error.error)
    assertEquals(listOf("wired"), ids("technology"))
  }

  @Test
  fun appendEndsWithoutNetwork() = runTest {
    api.response = { error("append must not hit the network") }

    val result = mediator.load(LoadType.APPEND, emptyState())

    assertTrue((result as MediatorResult.Success).endOfPaginationReached)
  }

  @Test
  fun emptyCacheLaunchesRefresh() = runTest {
    assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator.initialize())
  }

  @Test
  fun freshCacheSkipsRefresh() = runTest {
    val oneHourAgo = NOW - 1.hours.inWholeMilliseconds
    dao.replaceCategory("technology", listOf(entity("wired", "technology", cachedAt = oneHourAgo)))

    assertEquals(InitializeAction.SKIP_INITIAL_REFRESH, mediator.initialize())
  }

  @Test
  fun staleCacheLaunchesRefresh() = runTest {
    val dayAndHourAgo = NOW - 25.hours.inWholeMilliseconds
    dao.replaceCategory("technology", listOf(entity("wired", "technology", cachedAt = dayAndHourAgo)))

    assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator.initialize())
  }

  @Test
  fun searchMatchesNameOrDescriptionIgnoringCase() = runTest {
    dao.replaceCategory(
      "technology",
      listOf(
        entity("wired", "technology", name = "Wired"),
        entity("ars", "technology", name = "Ars Technica", description = "Read by WIRED fans"),
        entity("verge", "technology", name = "The Verge"),
      ),
    )

    assertEquals(listOf("ars", "wired"), ids("technology", query = "wired"))
  }

  private suspend fun ids(category: String, query: String = ""): List<String> {
    val page = TestPager(PagingConfig(pageSize = 15), dao.pagingSource(category, query)).refresh()
    return (page as PagingSource.LoadResult.Page).data.map { it.id }
  }

  private fun emptyState() =
    PagingState<Int, SourceEntity>(listOf(), null, PagingConfig(pageSize = 15), 0)

  private fun dto(id: String) = SourceDto(id = id, name = id.replace('-', ' '))

  private fun entity(
    id: String,
    category: String,
    name: String = id,
    description: String = "",
    cachedAt: Long = NOW,
  ) = SourceEntity(id, name, description, "", category, "en", "us", cachedAt)
}

private class FakeNewsApi : NewsApi {
  var response: () -> SourcesResponse = { SourcesResponse(emptyList()) }

  override suspend fun getSources(category: String) = response()
}
