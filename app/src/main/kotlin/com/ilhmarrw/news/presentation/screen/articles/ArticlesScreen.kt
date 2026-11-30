package com.ilhmarrw.news.presentation.screen.articles

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.ilhmarrw.news.R
import com.ilhmarrw.news.domain.model.Article
import com.ilhmarrw.news.presentation.base.ScreenHost
import com.ilhmarrw.news.presentation.common.AnimatedListContent
import com.ilhmarrw.news.presentation.common.AppScaffold
import com.ilhmarrw.news.presentation.common.AppendFooter
import com.ilhmarrw.news.presentation.common.CachedResultsBanner
import com.ilhmarrw.news.presentation.common.EmptyMessage
import com.ilhmarrw.news.presentation.common.ErrorMessage
import com.ilhmarrw.news.presentation.common.ListContent
import com.ilhmarrw.news.presentation.common.LoadingView
import com.ilhmarrw.news.presentation.common.SearchField
import com.ilhmarrw.news.presentation.common.listContent
import com.ilhmarrw.news.presentation.theme.AppTheme
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
fun ArticlesRoute(
  sourceId: String,
  sourceName: String,
  onOpenReader: (url: String) -> Unit,
  onBack: () -> Unit,
) {
  val viewModel =
    hiltViewModel<ArticlesViewModel, ArticlesViewModel.Factory>(
      creationCallback = { it.create(sourceId) }
    )
  val articles = viewModel.articles.collectAsLazyPagingItems()
  LaunchedEffect(viewModel) { viewModel.reconnects.collect { articles.retry() } }
  val snackbar = remember { SnackbarHostState() }
  val resources = LocalResources.current
  val scope = rememberCoroutineScope()

  ScreenHost(
    viewModel,
    onEvent = { event ->
      when (event) {
        is ArticlesEvent.NavigateToReader -> onOpenReader(event.url)
        is ArticlesEvent.ShowError ->
          scope.launch { snackbar.showSnackbar(resources.getString(event.messageRes)) }
      }
    },
  ) { state ->
    ArticlesScreen(
      sourceName = sourceName,
      state = state,
      articles = articles,
      snackbar = snackbar,
      onQueryChange = viewModel::onQueryChange,
      onArticleClick = viewModel::onArticleClick,
      onBack = onBack,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticlesScreen(
  sourceName: String,
  state: ArticlesUiState,
  articles: LazyPagingItems<Article>,
  snackbar: SnackbarHostState,
  onQueryChange: (String) -> Unit,
  onArticleClick: (Article) -> Unit,
  onBack: () -> Unit,
) {
  AppScaffold(title = sourceName, onBack = onBack, snackbarHostState = snackbar) { padding ->
    Column(Modifier.fillMaxSize().padding(padding)) {
      SearchField(state.query, onQueryChange, placeholder = stringResource(R.string.search_articles))

      AnimatedListContent(
        listContent(articles.loadState, articles.itemCount, state.query.trim())
      ) { content ->
        when (content) {
          ListContent.Loading -> LoadingView()
          is ListContent.Error -> ErrorMessage(content, onRetry = articles::retry)
          is ListContent.Empty -> EmptyMessage(content.query, stringResource(R.string.no_articles))
          is ListContent.Items ->
            Column {
              CachedResultsBanner(content.cachedBecause)
              // Pull to refresh always goes to the network, ignoring the 15-minute cache.
              PullToRefreshBox(
                isRefreshing = articles.loadState.mediator?.refresh is LoadState.Loading,
                onRefresh = articles::refresh,
              ) {
                ArticleList(articles, onArticleClick)
              }
            }
        }
      }
    }
  }
}

@Composable
private fun ArticleList(articles: LazyPagingItems<Article>, onArticleClick: (Article) -> Unit) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(count = articles.itemCount, key = articles.itemKey { it.url }) { index ->
      articles[index]?.let { article -> ArticleCard(article, onClick = { onArticleClick(article) }) }
    }
    item { AppendFooter(articles.loadState.append, onRetry = articles::retry) }
  }
}

@Composable
private fun ArticleCard(article: Article, onClick: () -> Unit) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
  ) {
    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          article.title,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
        if (article.description.isNotEmpty()) {
          Text(
            article.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        val meta = articleMeta(article)
        if (meta.isNotEmpty()) {
          Text(
            meta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      if (article.imageUrl != null) {
        AsyncImage(
          model =
            ImageRequest.Builder(LocalPlatformContext.current)
              .data(article.imageUrl)
              .crossfade(true)
              .build(),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(88.dp).clip(MaterialTheme.shapes.small),
        )
      }
    }
  }
}

/** "Jane Doe · 2 hours ago", leaving out whichever part is missing. */
private fun articleMeta(article: Article): String {
  val time =
    article.publishedAt?.let {
      DateUtils.getRelativeTimeSpanString(
          it.toEpochMilli(),
          System.currentTimeMillis(),
          DateUtils.MINUTE_IN_MILLIS,
        )
        .toString()
    }
  return listOfNotNull(article.author, time).joinToString(" · ")
}

private fun previewArticle(id: String) =
  Article(
    url = "https://example.com/$id",
    title = "Article $id headline that runs long enough to wrap onto a second line",
    description = "Short description for article $id.",
    author = "Jane Doe",
    imageUrl = null,
    publishedAt = null,
  )

@Preview(showSystemUi = true)
@Preview(showSystemUi = true, device = Devices.TABLET)
@Composable
private fun ArticlesScreenPreview() {
  val articles = List(5) { previewArticle("$it") }
  AppTheme {
    ArticlesScreen(
      sourceName = "Source Dummy",
      state = ArticlesUiState(),
      articles = flowOf(PagingData.from(articles)).collectAsLazyPagingItems(),
      snackbar = remember { SnackbarHostState() },
      onQueryChange = {},
      onArticleClick = {},
      onBack = {},
    )
  }
}

@Preview
@Composable
private fun ArticleCardPreview() {
  AppTheme { Box(Modifier.width(400.dp)) { ArticleCard(previewArticle("dummy"), onClick = {}) } }
}
