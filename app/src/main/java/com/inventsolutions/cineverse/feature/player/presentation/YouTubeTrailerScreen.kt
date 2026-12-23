package com.inventsolutions.cineverse.feature.player.presentation

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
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
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
    var trailerHost by remember(videoId) { mutableStateOf<TrailerHostLayout?>(null) }
    var isFullscreen by remember(videoId) { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val validVideoId = videoId.matches(Regex("[A-Za-z0-9_-]{6,}"))

    BackHandler(enabled = isFullscreen) {
        trailerHost?.exitFullscreen()
    }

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
        modifier = if (isFullscreen) Modifier.fillMaxSize()
        else Modifier.fillMaxSize().statusBarsPadding(),
        factory = { context ->
            TrailerHostLayout(
                context = context,
                videoId = videoId,
                title = title,
                validVideoId = validVideoId,
                onBack = onBack,
                onWebViewCreated = { trailerWebView = it },
                onFullscreenChanged = { isFullscreen = it }
            ).also { trailerHost = it }
        },
        onRelease = { host ->
            host.dispose()
            if (trailerHost === host) trailerHost = null
            trailerWebView = null
            isFullscreen = false
        }
    )
}

private fun dp(context: Context, value: Int): Int =
    (value * context.resources.displayMetrics.density).toInt()

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@SuppressLint("SetJavaScriptEnabled")
private class TrailerHostLayout(
    context: Context,
    videoId: String,
    title: String,
    validVideoId: Boolean,
    private val onBack: () -> Unit,
    private val onWebViewCreated: (WebView?) -> Unit,
    private val onFullscreenChanged: (Boolean) -> Unit
) : FrameLayout(context) {

    private val activity = context.findActivity()
    private val mainContent = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(AndroidColor.rgb(8, 11, 18))
        layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
    }
    private val fullscreenContainer = FrameLayout(context).apply {
        setBackgroundColor(AndroidColor.BLACK)
        visibility = View.GONE
        layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
    }
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var previousRequestedOrientation: Int? = null
    private var previousSystemUiVisibility: Int? = null
    private var playerWebView: WebView? = null

    init {
        setBackgroundColor(AndroidColor.rgb(8, 11, 18))
        addView(mainContent)
        addView(fullscreenContainer)

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 8), 0, dp(context, 16), 0)
            layoutParams = LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(context, 56)
            )
        }
        val back = TextView(context).apply {
            text = "‹"
            textSize = 36f
            gravity = Gravity.CENTER
            setTextColor(AndroidColor.WHITE)
            contentDescription = "Back"
            layoutParams = LinearLayout.LayoutParams(dp(context, 48), LayoutParams.MATCH_PARENT)
            setOnClickListener { onBack() }
        }
        val heading = TextView(context).apply {
            text = title.ifBlank { "Trailer" }
            textSize = 18f
            maxLines = 1
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(AndroidColor.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
        }
        header.addView(back)
        header.addView(heading)
        mainContent.addView(header)

        // Keep the 16:9 player centered in the space below the header on portrait screens.
        val playerArea = FrameLayout(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        mainContent.addView(playerArea)

        if (!validVideoId) {
            playerArea.addView(TextView(context).apply {
                text = "This trailer is unavailable."
                textSize = 15f
                gravity = Gravity.CENTER
                setTextColor(AndroidColor.WHITE)
                layoutParams = FrameLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.MATCH_PARENT
                )
            })
            onWebViewCreated(null)
        } else {
            val videoFrame = AspectRatioFrameLayout(context).apply {
                setBackgroundColor(AndroidColor.BLACK)
                layoutParams = LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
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
            }
            playerWebView = webView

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
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
            videoFrame.addView(progress, FrameLayout.LayoutParams(
                dp(context, 44), dp(context, 44), Gravity.CENTER
            ))
            videoFrame.addView(message, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
            playerArea.addView(
                videoFrame,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
            )
            onWebViewCreated(webView)

            webView.webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                    enterFullscreen(view, callback)
                }

                override fun onHideCustomView() {
                    exitFullscreen()
                }
            }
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
        }
    }

    fun exitFullscreen() {
        val activeView = customView ?: return
        fullscreenContainer.removeView(activeView)
        fullscreenContainer.visibility = View.GONE
        mainContent.visibility = View.VISIBLE
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        restoreWindowAndOrientation()
        onFullscreenChanged(false)
    }

    private fun enterFullscreen(view: View, callback: WebChromeClient.CustomViewCallback) {
        if (customView != null) {
            callback.onCustomViewHidden()
            return
        }
        customView = view
        customViewCallback = callback
        (view.parent as? ViewGroup)?.removeView(view)
        fullscreenContainer.addView(
            view,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        mainContent.visibility = View.GONE
        fullscreenContainer.visibility = View.VISIBLE

        activity?.let { hostActivity ->
            previousRequestedOrientation = hostActivity.requestedOrientation
            previousSystemUiVisibility = hostActivity.window.decorView.systemUiVisibility
            hostActivity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            hostActivity.window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                )
        }
        onFullscreenChanged(true)
    }

    private fun restoreWindowAndOrientation() {
        activity?.let { hostActivity ->
            previousRequestedOrientation?.let { hostActivity.requestedOrientation = it }
            previousRequestedOrientation = null
            previousSystemUiVisibility?.let {
                hostActivity.window.decorView.systemUiVisibility = it
            }
            previousSystemUiVisibility = null
        }
    }

    fun dispose() {
        exitFullscreen()
        playerWebView?.let { webView ->
            webView.stopLoading()
            webView.loadUrl("about:blank")
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.removeAllViews()
            webView.destroy()
        }
        playerWebView = null
        onWebViewCreated(null)
    }
}

private class AspectRatioFrameLayout(context: Context) : FrameLayout(context) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val videoHeight = (width * 9f / 16f).toInt()
        val exactHeight = MeasureSpec.makeMeasureSpec(videoHeight, MeasureSpec.EXACTLY)
        super.onMeasure(widthMeasureSpec, exactHeight)
    }
}
