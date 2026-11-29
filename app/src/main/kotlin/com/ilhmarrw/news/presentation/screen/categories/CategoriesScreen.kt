package com.ilhmarrw.news.presentation.screen.categories

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ilhmarrw.news.R
import com.ilhmarrw.news.domain.model.Category
import com.ilhmarrw.news.presentation.common.AppScaffold
import com.ilhmarrw.news.presentation.theme.AppTheme

const val CATEGORY_GRID_TAG = "category_grid"

@Composable
fun CategoriesScreen(onCategoryClick: (Category) -> Unit) {
  AppScaffold(title = stringResource(R.string.app_name)) { padding ->
    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 160.dp),
      modifier = Modifier.fillMaxSize().padding(padding).testTag(CATEGORY_GRID_TAG),
      contentPadding = PaddingValues(8.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(Category.entries) { category ->
        CategoryCard(category, onClick = { onCategoryClick(category) })
      }
    }
  }
}

@Composable
private fun CategoryCard(category: Category, onClick: () -> Unit) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      // The icons are black glyphs; without the tint they vanish on the dark card.
      Icon(
        painter = painterResource(category.iconRes),
        contentDescription = null,
        modifier = Modifier.size(56.dp),
        tint = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(12.dp))
      Text(stringResource(category.labelRes), style = MaterialTheme.typography.titleMedium)
    }
  }
}

@Preview(showSystemUi = true)
@Preview(showSystemUi = true, device = Devices.TABLET)
@Composable
private fun CategoriesScreenPreview() {
  AppTheme { CategoriesScreen(onCategoryClick = {}) }
}

@Preview
@Composable
private fun CategoryCardPreview() {
  AppTheme { Box(Modifier.width(180.dp)) { CategoryCard(Category.Technology, onClick = {}) } }
}

@get:DrawableRes
private val Category.iconRes: Int
  get() =
    when (this) {
      Category.General -> R.drawable.ic_category_general
      Category.Business -> R.drawable.ic_category_business
      Category.Technology -> R.drawable.ic_category_technology
      Category.Science -> R.drawable.ic_category_science
      Category.Health -> R.drawable.ic_category_health
      Category.Sports -> R.drawable.ic_category_sports
      Category.Entertainment -> R.drawable.ic_category_entertainment
    }

@get:StringRes
val Category.labelRes: Int
  get() =
    when (this) {
      Category.General -> R.string.category_general
      Category.Business -> R.string.category_business
      Category.Technology -> R.string.category_technology
      Category.Science -> R.string.category_science
      Category.Health -> R.string.category_health
      Category.Sports -> R.string.category_sports
      Category.Entertainment -> R.string.category_entertainment
    }
