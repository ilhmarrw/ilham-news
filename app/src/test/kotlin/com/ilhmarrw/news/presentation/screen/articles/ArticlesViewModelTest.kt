package com.ilhmarrw.news.presentation.screen.articles

import androidx.paging.PagingData
import com.ilhmarrw.news.R
import com.ilhmarrw.news.core.FakeNetworkMonitor
import com.ilhmarrw.news.domain.model.Article
import com.ilhmarrw.news.domain.repository.ArticleRepository
import com.ilhmarrw.news.domain.usecase.GetArticlesUseCase
import com.ilhmarrw.news.presentation.common.SEARCH_DEBOUNCE_MILLIS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArticlesViewModelTest {
  private val dispatcher = StandardTestDispatcher()
  private val repository = RecordingArticleRepository()

  @Before fun setUp() = Dispatchers.setMain(dispatcher)

  @After fun tearDown() = Dispatchers.resetMain()

  @Test
  fun openableArticleNavigatesToReader() = runTest(dispatcher) {
    val vm = viewModel()

    vm.onArticleClick(article(url = "https://www.bbc.com/news/1"))

    assertEquals(ArticlesEvent.NavigateToReader("https://www.bbc.com/news/1"), vm.events.first())
  }

  @Test
  fun brokenUrlShowsAnErrorInstead() = runTest(dispatcher) {
    val vm = viewModel()

    vm.onArticleClick(article(url = "not a url"))

    assertEquals(ArticlesEvent.ShowError(R.string.error_article_unavailable), vm.events.first())
  }

  @Test
  fun nonWebUrlShowsAnErrorInstead() = runTest(dispatcher) {
    val vm = viewModel()

    vm.onArticleClick(article(url = "javascript:alert(1)"))

    assertEquals(ArticlesEvent.ShowError(R.string.error_article_unavailable), vm.events.first())
  }

  @Test
  fun offlineTapShowsAnErrorInsteadOfOpeningTheReader() = runTest(dispatcher) {
    val vm = viewModel(online = false)

    vm.onArticleClick(article(url = "https://www.bbc.com/news/1"))

    assertEquals(ArticlesEvent.ShowError(R.string.error_article_offline), vm.events.first())
  }

  @Test
  fun backOnlineTapOpensTheReader() = runTest(dispatcher) {
    val network = FakeNetworkMonitor(online = false)
    val vm = viewModel(network)
    network.isOnline.value = true
    runCurrent()

    vm.onArticleClick(article(url = "https://www.bbc.com/news/1"))

    assertEquals(ArticlesEvent.NavigateToReader("https://www.bbc.com/news/1"), vm.events.first())
  }

  @Test
  fun searchReachesTheRepositoryNormalized() = runTest(dispatcher) {
    val vm = viewModel()

    vm.onQueryChange("  AI   News ")
    advanceTimeBy(SEARCH_DEBOUNCE_MILLIS)
    runCurrent()

    assertEquals(listOf("", "ai news"), repository.queries)
  }

  private fun TestScope.viewModel(online: Boolean = true) = viewModel(FakeNetworkMonitor(online))

  private fun TestScope.viewModel(network: FakeNetworkMonitor): ArticlesViewModel {
    val vm = ArticlesViewModel("bbc-news", GetArticlesUseCase(repository), network)
    backgroundScope.launch { vm.articles.collect {} }
    runCurrent()
    return vm
  }

  private fun article(url: String) = Article(url, "Story", "", null, null, null)
}

private class RecordingArticleRepository : ArticleRepository {
  val queries = mutableListOf<String>()

  override fun articles(sourceId: String, query: String): Flow<PagingData<Article>> {
    queries += query
    return flowOf(PagingData.empty())
  }
}
