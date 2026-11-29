package com.ilhmarrw.news.presentation.common

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import com.ilhmarrw.news.domain.model.NewsError
import com.ilhmarrw.news.domain.model.NewsException

/** What a paged list screen shows; the error matrix lives here, not in the composables. */
sealed interface ListContent {
  data object Loading : ListContent

  data class Error(val error: NewsError) : ListContent {
    // Retrying with a missing or invalid key always fails; the user has to fix local.properties.
    val canRetry: Boolean
      get() = error != NewsError.InvalidApiKey
  }

  data class Empty(val query: String) : ListContent

  /** [cachedBecause] is set when the refresh failed and the list is the saved copy. */
  data class Items(val cachedBecause: NewsError? = null) : ListContent
}

// Reads the source (Room) and mediator (network) states separately: the combined `refresh`
// turns NotLoading as soon as the network call ends, while Room is still re-reading the new
// rows, which flashed the empty message before the list.
fun listContent(loadState: CombinedLoadStates, itemCount: Int, query: String): ListContent {
  val source = loadState.source.refresh
  val mediator = loadState.mediator?.refresh
  val failure = (mediator as? LoadState.Error) ?: (source as? LoadState.Error)
  val error = failure?.let { (it.error as? NewsException)?.error ?: NewsError.Unknown }

  return when {
    error == NewsError.InvalidApiKey -> ListContent.Error(error)
    itemCount > 0 -> ListContent.Items(cachedBecause = error)
    source is LoadState.Loading || mediator is LoadState.Loading -> ListContent.Loading
    error != null -> ListContent.Error(error)
    else -> ListContent.Empty(query)
  }
}
