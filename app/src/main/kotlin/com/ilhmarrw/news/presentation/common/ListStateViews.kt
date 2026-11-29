package com.ilhmarrw.news.presentation.common

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ilhmarrw.news.R
import com.ilhmarrw.news.domain.model.NewsError

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
  Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun FullScreenMessage(
  title: String,
  message: String?,
  modifier: Modifier = Modifier,
  onRetry: (() -> Unit)? = null,
) {
  Column(
    modifier = modifier.fillMaxSize().padding(32.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    if (message != null) {
      Text(
        message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
    if (onRetry != null) Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
  }
}

/** [emptyTitle] when the list itself is empty; "No results for …" when a search found nothing. */
@Composable
fun EmptyMessage(query: String, emptyTitle: String, modifier: Modifier = Modifier) {
  val title = if (query.isEmpty()) emptyTitle else stringResource(R.string.no_results, query)
  FullScreenMessage(title = title, message = null, modifier = modifier)
}

@Composable
fun ErrorMessage(content: ListContent.Error, onRetry: () -> Unit, modifier: Modifier = Modifier) {
  FullScreenMessage(
    title = stringResource(content.error.titleRes),
    message = stringResource(content.error.messageRes),
    modifier = modifier,
    onRetry = onRetry.takeIf { content.canRetry },
  )
}

/**
 * Crossfades between Loading, Error, Empty and Items. Keyed by kind, not value: a new
 * `cachedBecause` or query must not re-run the fade and drop the list's scroll position.
 */
@Composable
fun AnimatedListContent(
  content: ListContent,
  modifier: Modifier = Modifier,
  body: @Composable (ListContent) -> Unit,
) {
  AnimatedContent(
    targetState = content,
    modifier = modifier,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    contentKey = { it::class },
    label = "listContent",
  ) {
    body(it)
  }
}

/** Slides in when a refresh fails over a cached list, and out once it succeeds (e.g. back online). */
@Composable
fun CachedResultsBanner(error: NewsError?, modifier: Modifier = Modifier) {
  // `error` is already null while the banner animates out; keep the last one so its text stays.
  var shown by remember { mutableStateOf(error) }
  if (error != null) shown = error

  AnimatedVisibility(
    visible = error != null,
    modifier = modifier,
    enter = expandVertically() + fadeIn(),
    exit = shrinkVertically() + fadeOut(),
  ) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
      Text(
        stringResource((shown ?: NewsError.Unknown).bannerRes),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}

@get:StringRes
private val NewsError.titleRes: Int
  get() =
    when (this) {
      NewsError.NoConnection -> R.string.error_no_connection_title
      NewsError.InvalidApiKey -> R.string.error_invalid_key_title
      NewsError.RateLimited -> R.string.error_rate_limited_title
      NewsError.ResultsLimitReached,
      NewsError.Unknown -> R.string.error_unknown_title
    }

@get:StringRes
private val NewsError.messageRes: Int
  get() =
    when (this) {
      NewsError.NoConnection -> R.string.error_no_connection_message
      NewsError.InvalidApiKey -> R.string.error_invalid_key_message
      NewsError.RateLimited -> R.string.error_rate_limited_message
      NewsError.ResultsLimitReached,
      NewsError.Unknown -> R.string.error_unknown_message
    }

@get:StringRes
private val NewsError.bannerRes: Int
  get() =
    when (this) {
      NewsError.NoConnection -> R.string.banner_offline
      NewsError.RateLimited -> R.string.banner_rate_limited
      else -> R.string.banner_refresh_failed
    }
