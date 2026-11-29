package com.ilhmarrw.news.core

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkMonitorTest {
  @Test
  fun droppedAndBackFiresOnce() = runTest { assertEquals(1, reconnectCount(true, false, true)) }

  @Test
  fun startingOfflineThenOnlineFires() = runTest { assertEquals(1, reconnectCount(false, true)) }

  @Test
  fun onlineAtStartDoesNotFire() = runTest { assertEquals(0, reconnectCount(true)) }

  @Test
  fun stayingOnlineDoesNotFire() = runTest { assertEquals(0, reconnectCount(true, true)) }

  @Test
  fun everyReconnectFires() = runTest { assertEquals(2, reconnectCount(false, true, false, true)) }

  private suspend fun reconnectCount(vararg states: Boolean) =
    flowOf(*states.toTypedArray()).reconnects().toList().size
}
