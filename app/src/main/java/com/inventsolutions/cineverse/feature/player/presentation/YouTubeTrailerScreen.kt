package com.inventsolutions.cineverse.feature.player.presentation

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color as AndroidColor
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
    var trailerWebView by remember(videoId) { mutableStateOf<WebView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val validVideoId = videoId.matches(Regex("[A-Za-z0-9_-]{6,}"))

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

    AndroidView(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        factory = { context ->
            createTrailerHost(
                context = context,
                videoId = videoId,
                title = title,
                validVideoId = validVideoId,
                onBack = onBack,
                onWebViewCreated = { trailerWebView = it }
            )
        },
        onRelease = { host ->
            val webView = host.findViewWithTag<WebView>("cineverse-youtube-webview")
            webView?.let {
                it.stopLoading()
                it.loadUrl("about:blank")
                (it.parent as? ViewGroup)?.removeView(it)
                it.removeAllViews()
                it.destroy()
            }
            if (trailerWebView === webView) trailerWebView = null
        }
    )
}

private fun dp(context: Context, value: Int): Int =
    (value * context.resources.displayMetrics.density).toInt()

@SuppressLint("SetJavaScriptEnabled")
private fun createTrailerHost(
    context: Context,
    videoId: String,
    title: String,
    validVideoId: Boolean,
    onBack: () -> Unit,
    onWebViewCreated: (WebView?) -> Unit
): View {
    val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(AndroidColor.rgb(8, 11, 18))
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    val header = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(context, 8), 0, dp(context, 16), 0)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(context, 56)
        )
    }
    val back = TextView(context).apply {
        text = "‹"
        textSize = 36f
        gravity = Gravity.CENTER
        setTextColor(AndroidColor.WHITE)
        contentDescription = "Back"
        layoutParams = LinearLayout.LayoutParams(dp(context, 48), ViewGroup.LayoutParams.MATCH_PARENT)
        setOnClickListener { onBack() }
    }
    val heading = TextView(context).apply {
        text = title.ifBlank { "Trailer" }
        textSize = 18f
        maxLines = 1
        gravity = Gravity.CENTER_VERTICAL
        setTextColor(AndroidColor.WHITE)
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
    }
    header.addView(back)
    header.addView(heading)
    root.addView(header)

    if (!validVideoId) {
        root.addView(TextView(context).apply {
            text = "This trailer is unavailable."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(AndroidColor.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        })
        onWebViewCreated(null)
        return root
    }

    val videoFrame = AspectRatioFrameLayout(context).apply {
        setBackgroundColor(AndroidColor.BLACK)
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    val webView = WebView(context).apply {
        tag = "cineverse-youtube-webview"
        setBackgroundColor(AndroidColor.BLACK)
        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = true
        settings.loadsImagesAutomatically = true
        webChromeClient = WebChromeClient()
    }
    val progress = ProgressBar(context).apply {
        isIndeterminate = true
        visibility = View.VISIBLE
    }
    val message = TextView(context).apply {
        setTextColor(AndroidColor.WHITE)
        textSize = 14f
        gravity = Gravity.CENTER
        setPadding(dp(context, 24), dp(context, 24), dp(context, 24), dp(context, 24))
        visibility = View.GONE
    }
    videoFrame.addView(webView, FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
    ))
    videoFrame.addView(progress, FrameLayout.LayoutParams(
        dp(context, 44), dp(context, 44), Gravity.CENTER
    ))
    videoFrame.addView(message, FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
    ))
    root.addView(videoFrame)
    onWebViewCreated(webView)

    webView.webViewClient = object : WebViewClient() {
        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
            progress.visibility = View.VISIBLE
            message.visibility = View.GONE
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            progress.visibility = View.GONE
        }

        override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?
        ) {
            if (request?.isForMainFrame == true) {
                progress.visibility = View.GONE
                message.text = "Unable to load this trailer. Check your connection and try again."
                message.visibility = View.VISIBLE
            }
        }
    }
    webView.loadUrl(
        "https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&controls=1&autoplay=0",
        mapOf("Referer" to YOUTUBE_REFERER)
    )
    return root
}

private class AspectRatioFrameLayout(context: Context) : FrameLayout(context) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val videoHeight = (width * 9f / 16f).toInt()
        val exactHeight = MeasureSpec.makeMeasureSpec(videoHeight, MeasureSpec.EXACTLY)
        super.onMeasure(widthMeasureSpec, exactHeight)
    }
}
