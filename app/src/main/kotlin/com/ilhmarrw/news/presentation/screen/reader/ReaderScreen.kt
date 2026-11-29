package com.ilhmarrw.news.presentation.screen.reader

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ilhmarrw.news.R
import com.ilhmarrw.news.presentation.common.FullScreenMessage
import kotlinx.coroutines.launch

private const val PAGE_LOADED = 100

/**
 * Full-screen article page, no app chrome, so it reads as part of the app rather than a browser.
 * No ViewModel: everything here (progress, history, load errors) belongs to the WebView itself.
 * Rotation recreates the WebView and reloads the page; accepted, see README.
 */
@Composable
fun ReaderRoute(url: String, onBack: () -> Unit) {
  val context = LocalContext.current
  val snackbar = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val noAppMessage = stringResource(R.string.no_app_to_open)
  val focusManager = LocalFocusManager.current

  var webView by remember { mutableStateOf<WebView?>(null) }
  var progress by remember { mutableIntStateOf(0) }
  var failed by remember { mutableStateOf(false) }
  var canGoBack by remember { mutableStateOf(false) }

  HideStatusBar()

  // Drop focus before leaving: a focused web form otherwise hands its focus (and the keyboard)
  // to the previous screen's search box once the WebView is gone.
  val close = {
    webView?.clearFocus()
    focusManager.clearFocus(force = true)
    onBack()
  }

  // No back arrow on screen: system back walks the page history first, then closes the reader.
  BackHandler { if (canGoBack) webView?.goBack() else close() }

  Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { viewContext ->
        createReaderWebView(
            viewContext,
            client =
              ReaderWebViewClient(
                onPageStarted = {
                  failed = false
                  progress = 0
                },
                onMainFrameError = { failed = true },
                onHistoryChanged = { canGoBack = it },
                onExternalLink = { uri ->
                  if (!context.startViewIntent(uri)) scope.launch { snackbar.showSnackbar(noAppMessage) }
                },
              ),
            onProgress = { progress = it },
          )
          .also {
            it.loadUrl(url)
            webView = it
          }
      },
      // A WebView left alive keeps running scripts and holds the activity; release it with the screen.
      onRelease = { it.destroy() },
    )

    if (progress < PAGE_LOADED && !failed) {
      LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
    }

    if (failed) {
      Surface(Modifier.fillMaxSize()) {
        FullScreenMessage(
          title = stringResource(R.string.reader_error_title),
          message = stringResource(R.string.reader_error_message),
          onRetry = { webView?.reload() },
        )
      }
    }

    SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
  }
}

/** Hides the status bar while the reader is on screen; a swipe from the top shows it briefly. */
@Composable
private fun HideStatusBar() {
  val window = LocalActivity.current?.window ?: return
  DisposableEffect(window) {
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller.hide(WindowInsetsCompat.Type.statusBars())
    onDispose { controller.show(WindowInsetsCompat.Type.statusBars()) }
  }
}

// News sites need JavaScript to render; the page gets no bridge into the app and no file access.
@SuppressLint("SetJavaScriptEnabled")
private fun createReaderWebView(
  context: Context,
  client: ReaderWebViewClient,
  onProgress: (Int) -> Unit,
): WebView =
  WebView(context).apply {
    settings.javaScriptEnabled = true
    settings.domStorageEnabled = true
    settings.allowFileAccess = false
    settings.allowContentAccess = false
    webViewClient = client
    webChromeClient =
      object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) = onProgress(newProgress)
      }
  }

/** False when no installed app can open [uri] (no mail app for mailto:, for example). */
private fun Context.startViewIntent(uri: Uri): Boolean =
  try {
    startActivity(Intent(Intent.ACTION_VIEW, uri))
    true
  } catch (e: ActivityNotFoundException) {
    false
  }
