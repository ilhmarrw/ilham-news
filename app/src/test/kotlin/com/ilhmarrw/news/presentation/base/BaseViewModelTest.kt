package com.ilhmarrw.news.presentation.base

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BaseViewModelTest {
  private val dispatcher = StandardTestDispatcher()

  @Before fun setUp() = Dispatchers.setMain(dispatcher)

  @After fun tearDown() = Dispatchers.resetMain()

  @Test
  fun eventSentWithNobodyCollectingIsDeliveredLater() = runTest(dispatcher) {
    val vm = CounterViewModel()
    vm.onIncrement()
    vm.onIncrement()
    runCurrent()

    assertEquals(listOf("1", "2"), vm.events.take(2).toList())
  }

  @Test
  fun setStateUpdatesState() = runTest(dispatcher) {
    val vm = CounterViewModel()
    vm.onIncrement()

    assertEquals(1, vm.state.first())
  }
}

private class CounterViewModel : BaseViewModel<Int, String>(0) {
  fun onIncrement() {
    setState { this + 1 }
    sendEvent(currentState.toString())
  }
}
