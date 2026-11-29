package com.ilhmarrw.news.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

interface NetworkMonitor {
  val isOnline: Flow<Boolean>
}

class ConnectivityNetworkMonitor @Inject constructor(@ApplicationContext private val context: Context) :
  NetworkMonitor {

  override val isOnline: Flow<Boolean> =
    callbackFlow {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val callback =
          object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
              trySend(true)
            }

            override fun onLost(network: Network) {
              trySend(false)
            }
          }
        // With no network at all the callback never fires, so send the current state first.
        trySend(manager.activeNetwork != null)
        manager.registerDefaultNetworkCallback(callback)
        awaitClose { manager.unregisterNetworkCallback(callback) }
      }
      .distinctUntilChanged()
}

/** Emits each time the device goes from offline to online; being online at start doesn't count. */
fun Flow<Boolean>.reconnects(): Flow<Unit> = flow {
  var wasOnline = true
  collect { online ->
    if (online && !wasOnline) emit(Unit)
    wasOnline = online
  }
}
