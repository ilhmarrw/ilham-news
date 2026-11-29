package com.ilhmarrw.news.core

import kotlinx.coroutines.flow.MutableStateFlow

class FakeNetworkMonitor(online: Boolean = true) : NetworkMonitor {
  override val isOnline = MutableStateFlow(online)
}
