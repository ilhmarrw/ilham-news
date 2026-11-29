package com.ilhmarrw.news

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.presentation.screen.categories.CategoriesScreen
import com.ilhmarrw.news.presentation.screen.categories.labelRes
import kotlinx.serialization.Serializable

@Serializable data object CategoriesRoute : NavKey

@Serializable data class SourcesRoute(val category: Category) : NavKey

// NavDisplay keeps the old screen clickable during the transition; a second tap would push twice.
private fun NavBackStack<NavKey>.navigate(from: NavKey, to: NavKey) {
  if (lastOrNull() == from) add(to)
}

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(CategoriesRoute)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    // Without these, every screen's ViewModel is scoped to the Activity and never cleared.
    entryDecorators =
      listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),
      ),
    entryProvider =
      entryProvider {
        entry<CategoriesRoute> {
          CategoriesScreen(
            onCategoryClick = { backStack.navigate(from = CategoriesRoute, to = SourcesRoute(it)) }
          )
        }
        entry<SourcesRoute> { route ->
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(route.category.labelRes))
          }
        }
      },
  )
}
