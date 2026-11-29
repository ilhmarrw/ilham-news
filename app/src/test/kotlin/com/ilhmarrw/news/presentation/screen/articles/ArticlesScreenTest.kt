package com.ilhmarrw.news.presentation.screen.articles

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.ilhmarrw.news.domain.model.Article
import com.ilhmarrw.news.domain.model.NewsError
import com.ilhmarrw.news.domain.model.NewsException
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ArticlesScreenTest {
  @get:Rule val compose = createComposeRule()

  private val story =
    Article("https://www.bbc.com/news/1", "Big story", "What happened", "Jane Doe", null, null)

  @Test
  fun cardShowsTitleAndAuthorAndReportsClicks() {
    var clicked: Article? = null
    show(PagingData.from(listOf(story)), onArticleClick = { clicked = it })

    compose.onNodeWithText("Jane Doe").assertIsDisplayed()
    compose.onNodeWithText("Big story").performClick()

    assertEquals(story, clicked)
  }

  @Test
  fun failedNextPageOffersRetryUnderTheList() {
    val end = LoadState.NotLoading(endOfPaginationReached = true)
    val appendFailed =
      LoadStates(
        refresh = LoadState.NotLoading(endOfPaginationReached = false),
        prepend = end,
        append = LoadState.Error(NewsException(NewsError.NoConnection)),
      )
    show(PagingData.from(listOf(story), sourceLoadStates = appendFailed))

    compose.onNodeWithText("Couldn't load more").assertIsDisplayed()
    compose.onNodeWithText("Retry").assertIsDisplayed()
  }

  private fun show(data: PagingData<Article>, onArticleClick: (Article) -> Unit = {}) {
    compose.setContent {
      ArticlesScreen(
        sourceName = "BBC News",
        state = ArticlesUiState(),
        articles = flowOf(data).collectAsLazyPagingItems(),
        snackbar = SnackbarHostState(),
        onQueryChange = {},
        onArticleClick = onArticleClick,
        onBack = {},
      )
    }
  }
}
