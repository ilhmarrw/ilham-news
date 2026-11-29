package com.ilhmarrw.news.presentation.screen.sources

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.ilhmarrw.news.R
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.Source
import com.ilhmarrw.news.presentation.base.ScreenHost
import com.ilhmarrw.news.presentation.common.AppScaffold
import com.ilhmarrw.news.presentation.common.CachedResultsBanner
import com.ilhmarrw.news.presentation.common.ErrorMessage
import com.ilhmarrw.news.presentation.common.FullScreenMessage
import com.ilhmarrw.news.presentation.common.ListContent
import com.ilhmarrw.news.presentation.common.LoadingView
import com.ilhmarrw.news.presentation.common.listContent
import com.ilhmarrw.news.presentation.screen.categories.labelRes

@Composable
fun SourcesRoute(category: Category, onBack: () -> Unit) {
  val viewModel =
    hiltViewModel<SourcesViewModel, SourcesViewModel.Factory>(
      creationCallback = { it.create(category) }
    )
  val sources = viewModel.sources.collectAsLazyPagingItems()

  ScreenHost(viewModel) { state ->
    SourcesScreen(
      category = category,
      state = state,
      sources = sources,
      onQueryChange = viewModel::onQueryChange,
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
  onBack: () -> Unit,
) {
  AppScaffold(title = stringResource(category.labelRes), onBack = onBack) { padding ->
    Column(Modifier.fillMaxSize().padding(padding)) {
      SearchField(state.query, onQueryChange)

      when (val content = listContent(sources.loadState, sources.itemCount, state.query.trim())) {
        ListContent.Loading -> LoadingView()
        is ListContent.Error -> ErrorMessage(content, onRetry = sources::retry)
        is ListContent.Empty -> EmptyMessage(content.query)
        is ListContent.Items -> {
          content.cachedBecause?.let { CachedResultsBanner(it) }
          SourceList(sources)
        }
      }
    }
  }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
  val keyboard = LocalSoftwareKeyboardController.current
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    placeholder = { Text(stringResource(R.string.search_sources)) },
    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(onClick = { onQueryChange("") }) {
          Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear_search))
        }
      }
    },
    singleLine = true,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
  )
}

@Composable
private fun EmptyMessage(query: String) {
  val title =
    if (query.isEmpty()) stringResource(R.string.no_sources)
    else stringResource(R.string.no_results, query)
  FullScreenMessage(title = title, message = null)
}

@Composable
private fun SourceList(sources: LazyPagingItems<Source>) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(count = sources.itemCount, key = sources.itemKey { it.id }) { index ->
      sources[index]?.let { SourceCard(it) }
    }
  }
}

@Composable
private fun SourceCard(source: Source) {
  Card(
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
