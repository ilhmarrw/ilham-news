package com.ilhmarrw.news.presentation.screen.articles

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.ilhmarrw.news.R
import com.ilhmarrw.news.core.NetworkMonitor
import com.ilhmarrw.news.core.reconnects
import com.ilhmarrw.news.domain.model.Article
import com.ilhmarrw.news.domain.usecase.GetArticlesUseCase
import com.ilhmarrw.news.presentation.base.BaseViewModel
import com.ilhmarrw.news.presentation.common.searchQueries
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

data class ArticlesUiState(val query: String = "")

sealed interface ArticlesEvent {
  data class NavigateToReader(val url: String) : ArticlesEvent

  data class ShowError(@StringRes val messageRes: Int) : ArticlesEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = ArticlesViewModel.Factory::class)
class ArticlesViewModel
@AssistedInject
constructor(
  @Assisted sourceId: String,
  getArticles: GetArticlesUseCase,
  networkMonitor: NetworkMonitor,
) :
  BaseViewModel<ArticlesUiState, ArticlesEvent>(ArticlesUiState()) {

  val articles: Flow<PagingData<Article>> =
    state
      .map { it.query }
      .searchQueries()
      .flatMapLatest { getArticles(sourceId, it) }
      .cachedIn(viewModelScope)

  val reconnects: Flow<Unit> = networkMonitor.isOnline.reconnects()

  fun onQueryChange(query: String) = setState { copy(query = query) }

  fun onArticleClick(article: Article) {
    sendEvent(
      if (article.canOpen) ArticlesEvent.NavigateToReader(article.url)
      else ArticlesEvent.ShowError(R.string.error_article_unavailable)
    )
  }

  @AssistedFactory
  interface Factory {
    fun create(sourceId: String): ArticlesViewModel
  }
}
