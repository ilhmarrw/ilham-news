package com.ilhmarrw.news.presentation.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

/** Connects a [BaseViewModel] to its screen: renders [state][BaseViewModel.state], handles events. */
@Composable
fun <S : Any, E : Any> ScreenHost(
  viewModel: BaseViewModel<S, E>,
  onEvent: (E) -> Unit = {},
  content: @Composable (S) -> Unit,
) {
  val state by viewModel.state.collectAsStateWithLifecycle()
  val lifecycle = LocalLifecycleOwner.current.lifecycle
  val currentOnEvent by rememberUpdatedState(onEvent)

  // A bare LaunchedEffect keeps collecting in the background and would navigate there;
  // repeatOnLifecycle pauses it, and the buffered channel holds events until the app is back.
  LaunchedEffect(viewModel, lifecycle) {
    lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
      viewModel.events.collect { currentOnEvent(it) }
    }
  }

  content(state)
}
