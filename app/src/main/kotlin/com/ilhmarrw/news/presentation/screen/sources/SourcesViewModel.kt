package com.ilhmarrw.news.presentation.screen.sources

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.domain.model.Source
import com.ilhmarrw.news.domain.usecase.GetSourcesUseCase
import com.ilhmarrw.news.presentation.base.BaseViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

internal const val SEARCH_DEBOUNCE_MILLIS = 500L

data class SourcesUiState(val query: String = "")

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = SourcesViewModel.Factory::class)
class SourcesViewModel
@AssistedInject
constructor(@Assisted category: Category, getSources: GetSourcesUseCase) :
  BaseViewModel<SourcesUiState, Nothing>(SourcesUiState()) {

  val sources: Flow<PagingData<Source>> =
    state
      .map { it.query.trim() }
      // Clearing the box shows the full list at once; typing waits for a pause.
      .debounce { if (it.isEmpty()) 0L else SEARCH_DEBOUNCE_MILLIS }
      .distinctUntilChanged()
      .flatMapLatest { getSources(category, it) }
      .cachedIn(viewModelScope)

  fun onQueryChange(query: String) = setState { copy(query = query) }

  @AssistedFactory
  interface Factory {
    fun create(category: Category): SourcesViewModel
  }
}
