package com.ilhmarrw.news

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ilhmarrw.news.presentation.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // The app is dark-only; the default style follows the system theme and draws dark icons on light mode.
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    keepClearedFocusOutOfCompose()
    setContent { AppTheme { MainNavigation() } }
  }

  // On API 24-27, View.clearFocus() hands focus back to the root even in touch mode; the
  // ComposeView takes it and Compose gives it to the first focusable, the search box. That
  // happened whenever a focused field left the screen (opening a source from a search). Let the
  // window's root keep that focus instead. Taps still focus fields: they request it directly.
  private fun keepClearedFocusOutOfCompose() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) return
    (window.decorView as ViewGroup).apply {
      isFocusableInTouchMode = true
      descendantFocusability = ViewGroup.FOCUS_BEFORE_DESCENDANTS
    }
  }
}
