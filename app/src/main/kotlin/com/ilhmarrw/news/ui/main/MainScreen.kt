package com.ilhmarrw.news.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ilhmarrw.news.R
import com.ilhmarrw.news.ui.theme.AppTheme

private const val IMAGE_URL = "https://picsum.photos/seed/android/600/300"

@Composable
fun MainScreen(
  viewModel: MainScreenViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  MainContent(
    uiState,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainContent(
  uiState: MainScreenUiState,
) {
  Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }) { padding ->
    Column(Modifier.fillMaxSize().padding(padding)) {
      AsyncImage(
        model = IMAGE_URL,
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().aspectRatio(2f),
      )
      Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        when (uiState) {
          MainScreenUiState.Loading -> CircularProgressIndicator()
          MainScreenUiState.Error -> Text(stringResource(R.string.error_loading))
          is MainScreenUiState.Success ->
            Column {
              uiState.data.forEach {
                Text(
                  text = stringResource(R.string.greeting, it),
                  modifier = Modifier.padding(16.dp),
                  style = MaterialTheme.typography.bodyLarge,
                )
              }
            }
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun MainContentPreview() {
  AppTheme {
    MainContent(
      MainScreenUiState.Success(listOf("Android")),
    )
  }
}
