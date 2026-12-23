package com.inventsolutions.cineverse.feature.player.presentation

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun YouTubeTrailerScreen(
    videoId: String,
    title: String,
    onBack: () -> Unit
) {
    var isLoading by remember(videoId) { mutableStateOf(true) }
    var trailerWebView by remember(videoId) { mutableStateOf<WebView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isValidVideoId = videoId.matches(Regex("[A-Za-z0-9_-]{6,}"))

    DisposableEffect(lifecycleOwner, trailerWebView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> trailerWebView?.onResume()
                Lifecycle.Event.ON_STOP -> trailerWebView?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            trailerWebView?.onPause()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (isValidVideoId) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    createTrailerWebView(context, videoId) { isLoading = it }.also {
                        trailerWebView = it
                    }
                },
                update = { view ->
                    view.tag = videoId
                },
                onRelease = { view ->
                    view.stopLoading()
                    view.loadUrl("about:blank")
                    view.removeAllViews()
                    view.destroy()
                    if (trailerWebView === view) trailerWebView = null
                }
            )
            if (isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        } else {
            Text(
                text = "This trailer is unavailable.",
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Row(
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = title.ifBlank { "Trailer" },
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun createTrailerWebView(
    context: android.content.Context,
    videoId: String,
    onLoadingChanged: (Boolean) -> Unit
): WebView {
    return WebView(context).apply {
        setBackgroundColor(AndroidColor.BLACK)
        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = true
        settings.loadsImagesAutomatically = true
        webChromeClient = WebChromeClient()
        webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                onLoadingChanged(true)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                onLoadingChanged(false)
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                if (request?.isForMainFrame != true) return false
                val host = request.url.host.orEmpty()
                return !host.equals("youtube.com", true) &&
                    !host.endsWith(".youtube.com", true) &&
                    !host.equals("youtube-nocookie.com", true) &&
                    !host.endsWith(".youtube-nocookie.com", true)
            }
        }
        loadDataWithBaseURL(
            "https://www.youtube-nocookie.com/",
            youtubeTrailerHtml(videoId),
            "text/html",
            "UTF-8",
            null
        )
    }
}

private fun youtubeTrailerHtml(videoId: String): String = """
    <!doctype html>
    <html>
      <head>
        <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
        <style>
          html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000; overflow: hidden; }
          .player { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; }
          iframe { width: 100%; height: 100%; border: 0; }
        </style>
      </head>
      <body>
        <div class="player">
          <iframe
            src="https://www.youtube-nocookie.com/embed/$videoId?playsinline=1&rel=0&controls=1&autoplay=0&enablejsapi=1&origin=https://www.youtube-nocookie.com"
            title="Movie trailer"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
            referrerpolicy="origin"
            allowfullscreen>
          </iframe>
        </div>
      </body>
    </html>
""".trimIndent()
