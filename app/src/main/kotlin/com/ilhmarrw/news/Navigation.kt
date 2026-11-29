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
import com.ilhmarrw.news.presentation.screen.articles.ArticlesRoute
import com.ilhmarrw.news.presentation.screen.categories.CategoriesScreen
import com.ilhmarrw.news.presentation.screen.reader.ReaderRoute
import com.ilhmarrw.news.presentation.screen.sources.SourcesRoute
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute : NavKey {
  @Serializable data object Categories : AppRoute

  @Serializable data class Sources(val category: Category) : AppRoute

  // sourceName travels with the route so the title shows before anything loads.
  @Serializable data class Articles(val sourceId: String, val sourceName: String) : AppRoute

  @Serializable data class Reader(val url: String) : AppRoute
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
          SourcesRoute(
            category = route.category,
            onSourceClick = { backStack.navigate(from = route, to = AppRoute.Articles(it.id, it.name)) },
            onBack = { backStack.back(from = route) },
          )
        }
        entry<AppRoute.Articles> { route ->
          ArticlesRoute(
            sourceId = route.sourceId,
            sourceName = route.sourceName,
            onOpenReader = { backStack.navigate(from = route, to = AppRoute.Reader(it)) },
            onBack = { backStack.back(from = route) },
          )
        }
        entry<AppRoute.Reader> { route ->
          ReaderRoute(url = route.url, onBack = { backStack.back(from = route) })
        }
      },
  )
}
