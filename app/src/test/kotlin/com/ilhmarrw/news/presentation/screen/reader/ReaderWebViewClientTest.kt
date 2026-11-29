package com.ilhmarrw.news.presentation.screen.reader

import android.net.Uri
import android.webkit.WebResourceRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReaderWebViewClientTest {
  private var mainFrameErrors = 0
  private val externalLinks = mutableListOf<Uri>()
  private val client =
    ReaderWebViewClient(
      onPageStarted = {},
      onMainFrameError = { mainFrameErrors++ },
      onHistoryChanged = {},
      onExternalLink = { externalLinks += it },
    )

  @Test
  fun pageFailingIsAnError() {
    client.onReceivedError(null, request("https://www.bbc.com/news/1", mainFrame = true), null)

    assertEquals(1, mainFrameErrors)
  }

  @Test
  fun brokenImageOnThePageIsNotAnError() {
    client.onReceivedError(null, request("https://ads.example.com/banner.png", mainFrame = false), null)

    assertEquals(0, mainFrameErrors)
  }

  @Test
  fun webLinksStayInTheReader() {
    assertFalse(client.shouldOverrideUrlLoading(null, request("https://www.bbc.com/news/2")))
    assertTrue(externalLinks.isEmpty())
  }

  @Test
  fun otherSchemesGoToTheirApp() {
    assertTrue(client.shouldOverrideUrlLoading(null, request("mailto:news@bbc.co.uk")))
    assertEquals(listOf(Uri.parse("mailto:news@bbc.co.uk")), externalLinks)
  }

  private fun request(url: String, mainFrame: Boolean = true) =
    object : WebResourceRequest {
      override fun getUrl(): Uri = Uri.parse(url)

      override fun isForMainFrame() = mainFrame

      override fun isRedirect() = false

      override fun hasGesture() = true

      override fun getMethod() = "GET"

      override fun getRequestHeaders() = emptyMap<String, String>()
    }
}
