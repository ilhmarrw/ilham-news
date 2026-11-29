package com.ilhmarrw.news

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.ilhmarrw.news.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NavigationTest {
  @get:Rule val compose = createComposeRule()

  @Test
  fun secondTapDuringTransitionIsIgnored() {
    lateinit var backStack: NavBackStack<NavKey>
    compose.setContent {
      backStack = rememberNavBackStack(AppRoute.Categories)
      MainNavigation(backStack)
    }

    // Frozen clock: no frame runs, so Categories is still on screen for the second tap.
    // The clock stays frozen to the end, which also keeps the Hilt-backed Sources screen from composing.
    compose.mainClock.autoAdvance = false
    compose.onNodeWithText("General").performClick()
    compose.onNodeWithText("Business").performClick()

    assertEquals(listOf(AppRoute.Categories, AppRoute.Sources(Category.General)), backStack.toList())
  }
}
