package com.ilhmarrw.news.presentation.screen.reader

import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class ReaderWebViewClient(
  private val onPageStarted: () -> Unit,
  private val onMainFrameError: () -> Unit,
  private val onHistoryChanged: (canGoBack: Boolean) -> Unit,
  private val onExternalLink: (Uri) -> Unit,
) : WebViewClient() {

  override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) = onPageStarted()

  // Only the page itself counts: a blocked ad or a broken image still leaves a readable article.
  override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
    if (request?.isForMainFrame == true) onMainFrameError()
  }

  override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
    onHistoryChanged(view?.canGoBack() == true)
  }

  // Web links stay in the reader; mailto:, tel:, intent: and the like go to the app that handles them
  // instead of being loaded (and failing) inside the WebView.
  override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
    val uri = request?.url ?: return false
    if (uri.scheme == "http" || uri.scheme == "https") return false
    onExternalLink(uri)
    return true
  }
}
