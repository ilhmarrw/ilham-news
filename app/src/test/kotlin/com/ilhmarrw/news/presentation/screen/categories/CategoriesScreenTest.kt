package com.ilhmarrw.news.presentation.screen.categories

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.ilhmarrw.news.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CategoriesScreenTest {
  @get:Rule val compose = createComposeRule()

  @Test
  fun showsAllSevenCategories() {
    compose.setContent { CategoriesScreen(onCategoryClick = {}) }

    listOf("General", "Business", "Technology", "Science", "Health", "Sports", "Entertainment")
      .forEach { label ->
        compose.onNodeWithTag(CATEGORY_GRID_TAG).performScrollToNode(hasText(label))
        compose.onNodeWithText(label).assertIsDisplayed()
      }
  }

  @Test
  fun clickPassesCategory() {
    var clicked: Category? = null
    compose.setContent { CategoriesScreen(onCategoryClick = { clicked = it }) }

    compose.onNodeWithTag(CATEGORY_GRID_TAG).performScrollToNode(hasText("Technology"))
    compose.onNodeWithText("Technology").performClick()

    assertEquals(Category.Technology, clicked)
  }
}
