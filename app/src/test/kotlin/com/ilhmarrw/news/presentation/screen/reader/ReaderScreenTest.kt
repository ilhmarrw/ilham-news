package com.ilhmarrw.news.presentation.screen.reader

import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

private const val URL = "https://www.bbc.com/news/1"

@RunWith(RobolectricTestRunner::class)
class ReaderScreenTest {
  @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

  private var closed = 0

  @Before
  fun setUp() {
    compose.setContent { ReaderRoute(url = URL, onBack = { closed++ }) }
  }

  @Test
  fun loadsTheArticle() {
    compose.waitForIdle()

    assertEquals(URL, shadowOf(webView()).lastLoadedUrl)
  }

  @Test
  fun backWithNoPageHistoryClosesTheReader() {
    compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    compose.waitForIdle()

    assertEquals(1, closed)
  }

  private fun webView(): WebView = findWebView(compose.activity.window.decorView) ?: error("no WebView on screen")

  private fun findWebView(view: View): WebView? =
    when (view) {
      is WebView -> view
      is ViewGroup -> (0 until view.childCount).firstNotNullOfOrNull { findWebView(view.getChildAt(it)) }
      else -> null
    }
}
