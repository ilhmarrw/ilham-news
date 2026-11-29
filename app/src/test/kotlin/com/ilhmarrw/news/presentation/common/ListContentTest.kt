package com.ilhmarrw.news.presentation.common

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.LoadStates
import com.ilhmarrw.news.domain.model.NewsError
import com.ilhmarrw.news.domain.model.NewsException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListContentTest {
  private val loading = LoadState.Loading
  private val done = LoadState.NotLoading(endOfPaginationReached = false)

  @Test
  fun firstLoadShowsLoading() {
    assertEquals(ListContent.Loading, listContent(states(source = loading, mediator = loading), 0, ""))
  }

  @Test
  fun networkDoneButRoomStillReadingShowsLoadingNotEmpty() {
    // The flash this guards against: mediator finished, Room hasn't delivered the new rows yet.
    assertEquals(ListContent.Loading, listContent(states(source = loading, mediator = done), 0, ""))
  }

  @Test
  fun refreshOverCachedItemsKeepsTheList() {
    assertEquals(ListContent.Items(), listContent(states(source = done, mediator = loading), 3, ""))
  }

  @Test
  fun offlineWithoutCacheIsFullScreenWithRetry() {
    val content = listContent(states(source = done, mediator = failed(NewsError.NoConnection)), 0, "")

    assertEquals(ListContent.Error(NewsError.NoConnection), content)
    assertTrue((content as ListContent.Error).canRetry)
  }

  @Test
  fun offlineWhileRoomStillReadingWaitsForTheCache() {
    assertEquals(
      ListContent.Loading,
      listContent(states(source = loading, mediator = failed(NewsError.NoConnection)), 0, ""),
    )
  }

  @Test
  fun offlineWithCacheShowsTheListWithBanner() {
    assertEquals(
      ListContent.Items(cachedBecause = NewsError.NoConnection),
      listContent(states(source = done, mediator = failed(NewsError.NoConnection)), 3, ""),
    )
  }

  @Test
  fun rateLimitedWithCacheShowsTheListWithBanner() {
    assertEquals(
      ListContent.Items(cachedBecause = NewsError.RateLimited),
      listContent(states(source = done, mediator = failed(NewsError.RateLimited)), 3, ""),
    )
  }

  @Test
  fun invalidKeyIsFullScreenWithoutRetryEvenWithCache() {
    val content = listContent(states(source = done, mediator = failed(NewsError.InvalidApiKey)), 3, "")

    assertEquals(ListContent.Error(NewsError.InvalidApiKey), content)
    assertFalse((content as ListContent.Error).canRetry)
  }

  @Test
  fun unexpectedThrowableIsUnknown() {
    assertEquals(
      ListContent.Error(NewsError.Unknown),
      listContent(states(source = done, mediator = LoadState.Error(IllegalStateException())), 0, ""),
    )
  }

  @Test
  fun noMatchesShowsTheQuery() {
    assertEquals(ListContent.Empty("bbc"), listContent(states(source = done, mediator = done), 0, "bbc"))
  }

  @Test
  fun loadedItemsShowTheList() {
    assertEquals(ListContent.Items(), listContent(states(source = done, mediator = done), 3, ""))
  }

  private fun failed(error: NewsError) = LoadState.Error(NewsException(error))

  private fun states(source: LoadState, mediator: LoadState): CombinedLoadStates {
    val end = LoadState.NotLoading(endOfPaginationReached = true)
    return CombinedLoadStates(
      refresh = mediator,
      prepend = end,
      append = end,
      source = LoadStates(source, end, end),
      mediator = LoadStates(mediator, end, end),
    )
  }
}
