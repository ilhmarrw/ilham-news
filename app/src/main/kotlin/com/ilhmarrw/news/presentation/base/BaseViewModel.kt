package com.ilhmarrw.news.presentation.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Every screen ViewModel: one immutable [state] the UI renders, and one-shot [events]
 * (navigate, snackbar) for decisions the ViewModel makes. Screens without events use `Nothing`.
 */
abstract class BaseViewModel<S : Any, E : Any>(initialState: S) : ViewModel() {
  private val _state = MutableStateFlow(initialState)
  val state: StateFlow<S> = _state.asStateFlow()

  // Buffered: an event sent while the screen is in the background waits instead of being lost.
  private val _events = Channel<E>(Channel.BUFFERED)
  val events: Flow<E> = _events.receiveAsFlow()

  protected val currentState: S
    get() = _state.value

  protected fun setState(reduce: S.() -> S) = _state.update(reduce)

  protected fun sendEvent(event: E) {
    viewModelScope.launch { _events.send(event) }
  }
}
