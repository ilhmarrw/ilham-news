package com.ilhmarrw.news.presentation.screen.sources

import androidx.paging.PagingData
import com.ilhmarrw.news.core.FakeNetworkMonitor
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.Source
import com.ilhmarrw.news.domain.repository.SourceRepository
import com.ilhmarrw.news.domain.usecase.GetSourcesUseCase
import com.ilhmarrw.news.presentation.common.SEARCH_DEBOUNCE_MILLIS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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
class SourcesViewModelTest {
  private val dispatcher = StandardTestDispatcher()
  private val repository = RecordingSourceRepository()

  @Before fun setUp() = Dispatchers.setMain(dispatcher)

  @After fun tearDown() = Dispatchers.resetMain()

  @Test
  fun loadsTheFullListAtOnce() = runTest(dispatcher) {
    viewModel()

    assertEquals(listOf(""), repository.queries)
  }

  @Test
  fun typingWaitsForAPause() = runTest(dispatcher) {
    val vm = viewModel()

    vm.onQueryChange("b")
    advanceTimeBy(100)
    vm.onQueryChange("bb")
    advanceTimeBy(100)
    vm.onQueryChange("bbc")
    advanceTimeBy(SEARCH_DEBOUNCE_MILLIS - 1)
    runCurrent()
    assertEquals(listOf(""), repository.queries)

    advanceTimeBy(1)
    runCurrent()
    assertEquals(listOf("", "bbc"), repository.queries)
  }

  @Test
  fun clearingIsInstant() = runTest(dispatcher) {
    val vm = viewModel()
    vm.onQueryChange("bbc")
    settle()

    vm.onQueryChange("")
    runCurrent()

    assertEquals(listOf("", "bbc", ""), repository.queries)
  }

  @Test
  fun sameQueryDoesNotReload() = runTest(dispatcher) {
    val vm = viewModel()
    vm.onQueryChange("bbc")
    settle()

    vm.onQueryChange("bbc ")
    settle()

    assertEquals(listOf("", "bbc"), repository.queries)
  }

  @Test
  fun queryIsNormalized() = runTest(dispatcher) {
    val vm = viewModel()
    vm.onQueryChange("  BBC   News ")
    settle()

    assertEquals("bbc news", repository.queries.last())
  }

  // advanceUntilIdle() skips backgroundScope, where the collector runs; move the clock instead.
  private fun TestScope.settle() {
    advanceTimeBy(SEARCH_DEBOUNCE_MILLIS)
    runCurrent()
  }

  private fun TestScope.viewModel(): SourcesViewModel {
    val vm = SourcesViewModel(Category.Technology, GetSourcesUseCase(repository), FakeNetworkMonitor())
    backgroundScope.launch { vm.sources.collect {} }
    runCurrent()
    return vm
  }
}

private class RecordingSourceRepository : SourceRepository {
  val queries = mutableListOf<String>()

  override fun sources(category: Category, query: String): Flow<PagingData<Source>> {
    queries += query
    return flowOf(PagingData.empty())
  }
}
