package com.inventsolutions.cineverse.feature.player.presentation

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private const val YOUTUBE_REFERER = "https://com.inventsolutions.cineverse/"

@Composable
fun YouTubeTrailerScreen(
    videoId: String,
    title: String,
    onBack: () -> Unit
) {
    var isLoading by remember(videoId) { mutableStateOf(true) }
    var diagnostic by remember(videoId) { mutableStateOf<String?>(null) }
    var trailerWebView by remember(videoId) { mutableStateOf<WebView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val isValidVideoId = videoId.matches(Regex("[A-Za-z0-9_-]{6,}"))

    DisposableEffect(lifecycleOwner, trailerWebView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> trailerWebView?.onResume()
                Lifecycle.Event.ON_PAUSE -> trailerWebView?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            trailerWebView?.onPause()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF080B12))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = title.ifBlank { "Trailer" },
                modifier = Modifier.weight(1f),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (isValidVideoId) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        createTrailerWebView(
                            context = context,
                            videoId = videoId,
                            onLoadingChanged = { isLoading = it },
                            onDiagnostic = { diagnostic = it }
                        ).also { trailerWebView = it }
                    },
                    update = { view -> view.tag = videoId },
                    onRelease = { view ->
                        view.stopLoading()
                        view.loadUrl("about:blank")
                        view.removeAllViews()
                        view.destroy()
                        if (trailerWebView === view) trailerWebView = null
                    }
                )
                if (isLoading && diagnostic == null) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                diagnostic?.let { message ->
                    Text(
                        text = message,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Text("This trailer is unavailable.", color = Color.White)
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun createTrailerWebView(
    context: android.content.Context,
    videoId: String,
    onLoadingChanged: (Boolean) -> Unit,
    onDiagnostic: (String) -> Unit
): WebView {
    return WebView(context).apply {
        setBackgroundColor(AndroidColor.BLACK)
        // Keep WebView's default compositing: forcing a hardware layer can
        // prevent YouTube's video surface from appearing inside AndroidView.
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

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    onLoadingChanged(false)
                    onDiagnostic("YouTube page load error ${error?.errorCode}: ${error?.description}")
                }
            }
        }
        loadUrl(
            "https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&controls=1&autoplay=0",
            mapOf("Referer" to YOUTUBE_REFERER)
        )
    }
}
