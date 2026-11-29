package com.ilhmarrw.news.presentation.screen.sources

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.NewsError
import com.ilhmarrw.news.domain.model.NewsException
import com.ilhmarrw.news.domain.model.Source
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SourcesScreenTest {
  @get:Rule val compose = createComposeRule()

  private val wired = Source("wired", "Wired", "Tech news", "https://wired.com", "en", "us")

  @Test
  fun offlineWithoutCacheOffersRetry() {
    show(PagingData.empty(loaded(), failedWith(NewsError.NoConnection)))

    compose.onNodeWithText("No internet connection").assertIsDisplayed()
    compose.onNodeWithText("Retry").assertIsDisplayed()
  }

  @Test
  fun invalidKeyHasNoRetry() {
    show(PagingData.empty(loaded(), failedWith(NewsError.InvalidApiKey)))

    compose.onNodeWithText("NewsAPI key missing or invalid").assertIsDisplayed()
    compose.onNodeWithText("Retry").assertDoesNotExist()
  }

  @Test
  fun offlineWithCacheShowsListAndBanner() {
    show(PagingData.from(listOf(wired), loaded(), failedWith(NewsError.NoConnection)))

    compose.onNodeWithText("Wired").assertIsDisplayed()
    compose.onNodeWithText("You're offline. Showing saved results.").assertIsDisplayed()
  }

  @Test
  fun searchWithoutMatchesSaysSo() {
    show(PagingData.empty(loaded(), loaded()), query = "zzz")

    compose.onNodeWithText("No results for \"zzz\"").assertIsDisplayed()
  }

  private fun show(data: PagingData<Source>, query: String = "") {
    compose.setContent {
      SourcesScreen(
        category = Category.Technology,
        state = SourcesUiState(query = query),
        sources = flowOf(data).collectAsLazyPagingItems(),
        onQueryChange = {},
        onSourceClick = {},
        onBack = {},
      )
    }
  }

  private fun loaded() = states(LoadState.NotLoading(endOfPaginationReached = true))

  private fun failedWith(error: NewsError) = states(LoadState.Error(NewsException(error)))

  private fun states(refresh: LoadState) =
    LoadStates(refresh, LoadState.NotLoading(true), LoadState.NotLoading(true))
}
