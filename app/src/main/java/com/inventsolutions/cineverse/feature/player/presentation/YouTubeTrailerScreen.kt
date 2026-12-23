package com.inventsolutions.cineverse.feature.player.presentation

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.CookieManager
import android.webkit.ConsoleMessage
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Trailer playback failed", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text(message, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Please share this error code/message so we can fix the actual cause.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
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
    onLoadingChanged: (Boolean) -> Unit,
    onDiagnostic: (String) -> Unit
): WebView {
    return WebView(context).apply {
        setBackgroundColor(AndroidColor.BLACK)
        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = true
        settings.loadsImagesAutomatically = true
        webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                    onDiagnostic("Web error: ${message.message().take(180)}")
                }
                return true
            }
        }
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
                    onDiagnostic("Page load error ${error?.errorCode}: ${error?.description}")
                }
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
            "https://com.inventsolutions.cineverse/",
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
        <meta name="referrer" content="strict-origin-when-cross-origin">
        <style>
          html, body, #player { margin: 0; padding: 0; width: 100%; height: 100%; background: #000; overflow: hidden; }
          #error { display: none; position: absolute; inset: 0; box-sizing: border-box; padding: 24px; color: white; background: #000; font: 16px sans-serif; align-content: center; text-align: center; }
        </style>
        <script>
          function showError(code) {
            var messages = {
              2: "Invalid video ID or request parameter (YouTube error 2).",
              5: "The video cannot be played in the HTML5 player (YouTube error 5).",
              100: "The video was removed or is private (YouTube error 100).",
              101: "The owner does not allow embedded playback (YouTube error 101).",
              150: "The owner does not allow embedded playback (YouTube error 150).",
              153: "YouTube did not receive a valid HTTP Referer or client identity (YouTube error 153)."
            };
            document.getElementById("player").style.display = "none";
            var panel = document.getElementById("error");
            panel.style.display = "grid";
            panel.textContent = messages[code] || ("YouTube player error: " + code);
            if (window.CineversePlayer) CineversePlayer.onPlayerError(String(code));
          }
          function onYouTubeIframeAPIReady() {
            new YT.Player("player", {
              videoId: "$videoId",
              playerVars: { playsinline: 1, rel: 0, controls: 1, autoplay: 0 },
              events: {
                onReady: function() {
                  if (window.CineversePlayer) CineversePlayer.onPlayerReady();
                },
                onError: function(event) { showError(event.data); },
                onStateChange: function(event) {
                  if (event.data === 1 && window.CineversePlayer) CineversePlayer.onPlaybackStarted();
                }
              }
            });
          }
          var api = document.createElement("script");
          api.src = "https://www.youtube.com/iframe_api";
          api.onerror = function() {
            document.getElementById("error").style.display = "grid";
            document.getElementById("error").textContent = "Could not load YouTube's official player API.";
          };
          document.head.appendChild(api);
          setTimeout(function() {
            if (!window.YT || !window.YT.Player) {
              var panel = document.getElementById("error");
              if (panel.style.display === "none") {
                panel.style.display = "grid";
                panel.textContent = "YouTube player API did not initialize. Check network access or WebView compatibility.";
              }
            }
          }, 15000);
        </script>
      </head>
      <body>
        <div id="player"></div>
        <div id="error"></div>
      </body>
    </html>
""".trimIndent()
