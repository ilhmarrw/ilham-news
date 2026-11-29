package com.ilhmarrw.news

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NavigationTest {
  @get:Rule val compose = createComposeRule()

  @Test
  fun secondTapDuringTransitionIsIgnored() {
    compose.setContent { MainNavigation() }

    // Frozen clock: the transition can't finish, so Categories is still on screen for the second tap.
    compose.mainClock.autoAdvance = false
    compose.onNodeWithText("General").performClick()
    compose.onNodeWithText("Science").performClick()
    compose.mainClock.autoAdvance = true
    compose.waitForIdle()

    compose.onNodeWithText("General").assertIsDisplayed()
    compose.onNodeWithText("Science").assertDoesNotExist()
  }
}
