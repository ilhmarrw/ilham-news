package com.ilhmarrw.news.presentation.common

import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal const val SEARCH_DEBOUNCE_MILLIS = 500L

/** Search box text to the queries worth loading: trimmed, after a typing pause, no repeats. */
@OptIn(FlowPreview::class)
fun Flow<String>.searchQueries(): Flow<String> =
  map { it.trim() }
    // Clearing the box shows the full list at once; typing waits for a pause.
    .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MILLIS }
    .distinctUntilChanged()
