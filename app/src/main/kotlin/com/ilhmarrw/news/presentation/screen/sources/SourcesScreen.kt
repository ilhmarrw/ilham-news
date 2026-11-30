package com.ilhmarrw.news.presentation.screen.sources

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.ilhmarrw.news.R
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.Source
import com.ilhmarrw.news.presentation.base.ScreenHost
import com.ilhmarrw.news.presentation.common.AnimatedListContent
import com.ilhmarrw.news.presentation.common.AppScaffold
import com.ilhmarrw.news.presentation.common.CachedResultsBanner
import com.ilhmarrw.news.presentation.common.EmptyMessage
import com.ilhmarrw.news.presentation.common.ErrorMessage
import com.ilhmarrw.news.presentation.common.ListContent
import com.ilhmarrw.news.presentation.common.LoadingView
import com.ilhmarrw.news.presentation.common.SearchField
import com.ilhmarrw.news.presentation.common.listContent
import com.ilhmarrw.news.presentation.screen.categories.labelRes
import com.ilhmarrw.news.presentation.theme.AppTheme
import kotlinx.coroutines.flow.flowOf

@Composable
fun SourcesRoute(category: Category, onSourceClick: (Source) -> Unit, onBack: () -> Unit) {
  val viewModel =
    hiltViewModel<SourcesViewModel, SourcesViewModel.Factory>(
      creationCallback = { it.create(category) }
    )
  val sources = viewModel.sources.collectAsLazyPagingItems()
  LaunchedEffect(viewModel) { viewModel.reconnects.collect { sources.retry() } }

  ScreenHost(viewModel) { state ->
    SourcesScreen(
      category = category,
      state = state,
      sources = sources,
      onQueryChange = viewModel::onQueryChange,
      onSourceClick = onSourceClick,
      onBack = onBack,
    )
  }
}

@Composable
fun SourcesScreen(
  category: Category,
  state: SourcesUiState,
  sources: LazyPagingItems<Source>,
  onQueryChange: (String) -> Unit,
  onSourceClick: (Source) -> Unit,
  onBack: () -> Unit,
) {
  AppScaffold(title = stringResource(category.labelRes), onBack = onBack) { padding ->
    Column(Modifier.fillMaxSize().padding(padding)) {
      SearchField(state.query, onQueryChange, placeholder = stringResource(R.string.search_sources))

      AnimatedListContent(
        listContent(sources.loadState, sources.itemCount, state.query.trim())
      ) { content ->
        when (content) {
          ListContent.Loading -> LoadingView()
          is ListContent.Error -> ErrorMessage(content, onRetry = sources::retry)
          is ListContent.Empty -> EmptyMessage(content.query, stringResource(R.string.no_sources))
          is ListContent.Items ->
            Column {
              CachedResultsBanner(content.cachedBecause)
              SourceList(sources, onSourceClick)
            }
        }
      }
    }
  }
}

@Composable
private fun SourceList(sources: LazyPagingItems<Source>, onSourceClick: (Source) -> Unit) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(count = sources.itemCount, key = sources.itemKey { it.id }) { index ->
      sources[index]?.let { source -> SourceCard(source, onClick = { onSourceClick(source) }) }
    }
  }
}

@Composable
private fun SourceCard(source: Source, onClick: () -> Unit) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(source.name, style = MaterialTheme.typography.titleMedium)
      if (source.description.isNotEmpty()) {
        Text(
          source.description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(source.language, source.country)
          .filter { it.isNotEmpty() }
          .forEach { InfoChip(it.uppercase()) }
      }
    }
  }
}

@Composable
private fun InfoChip(text: String) {
  Surface(color = MaterialTheme.colorScheme.surfaceContainerHighest, shape = MaterialTheme.shapes.small) {
    Text(
      text,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      style = MaterialTheme.typography.labelSmall,
    )
  }
}

private fun previewSource(id: String) =
    Source(
      id = "source-$id",
      name = "Source $id",
      description = "Short description for source $id.",
      url = "https://example.com",
      language = "en",
      country = "us",
    )


@Preview(showSystemUi = true)
@Preview(showSystemUi = true, device = Devices.TABLET)
@Composable
private fun SourcesScreenPreview() {
  val sources = List(5) { previewSource("$it") }
  AppTheme {
    SourcesScreen(
      category = Category.Technology,
      state = SourcesUiState(),
      sources = flowOf(PagingData.from(sources)).collectAsLazyPagingItems(),
      onQueryChange = {},
      onSourceClick = {},
      onBack = {},
    )
  }
}

@Preview
@Composable
private fun SourceCardPreview() {
  val source = Source(
    id = "source-dummy",
    name = "Source Dummy",
    description = "Short description for source dummy.",
    url = "https://example.com",
    language = "en",
    country = "us",
  )
  AppTheme { Box(Modifier.width(400.dp)) { SourceCard (source, onClick = {}) } }
}

@Preview
@Composable
private fun InfoChipPreview() {
  AppTheme { Box(Modifier.width(200.dp)) { InfoChip("INFO") } }
}


