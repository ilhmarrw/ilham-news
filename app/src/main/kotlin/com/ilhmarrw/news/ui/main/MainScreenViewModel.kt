package com.ilhmarrw.news.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ilhmarrw.news.data.DataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface MainScreenUiState {
  data object Loading : MainScreenUiState

  data object Error : MainScreenUiState

  data class Success(val data: List<String>) : MainScreenUiState
}

@HiltViewModel
class MainScreenViewModel @Inject constructor(dataRepository: DataRepository) : ViewModel() {
  val uiState: StateFlow<MainScreenUiState> =
    dataRepository.data
      .map<List<String>, MainScreenUiState>(MainScreenUiState::Success)
      .catch { emit(MainScreenUiState.Error) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainScreenUiState.Loading)
}
