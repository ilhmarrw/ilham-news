package com.ilhmarrw.news

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.presentation.screen.categories.CategoriesScreen
import com.ilhmarrw.news.presentation.screen.sources.SourcesRoute
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute : NavKey {
  @Serializable data object Categories : AppRoute

  @Serializable data class Sources(val category: Category) : AppRoute
}

// NavDisplay keeps the old screen clickable during the transition; a second tap would push
// (or pop) twice. Only the screen on top may navigate.
private fun NavBackStack<NavKey>.navigate(from: NavKey, to: NavKey) {
  if (lastOrNull() == from) add(to)
}

private fun NavBackStack<NavKey>.back(from: NavKey) {
  if (lastOrNull() == from) removeLastOrNull()
}

@Composable
fun MainNavigation(backStack: NavBackStack<NavKey> = rememberNavBackStack(AppRoute.Categories)) {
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
        entry<AppRoute.Categories> { route ->
          CategoriesScreen(
            onCategoryClick = { backStack.navigate(from = route, to = AppRoute.Sources(it)) }
          )
        }
        entry<AppRoute.Sources> { route ->
          SourcesRoute(category = route.category, onBack = { backStack.back(from = route) })
        }
      },
  )
}
