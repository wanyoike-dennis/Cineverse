package com.inventsolutions.cineverse.feature.player.presentation

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.content.res.ColorStateList
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.view.Gravity
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.webkit.ConsoleMessage
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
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

private const val RIVE_EMBED_ORIGIN = "https://watch.rivestream.app"

internal fun buildRiveEmbedUrl(
    tmdbId: Int,
    mediaType: String,
    season: Int?,
    episode: Int?
): String {
    require(tmdbId > 0) { "TMDB ID must be positive." }
    require(mediaType == "movie" || mediaType == "tv") { "Unsupported media type." }

    val builder = Uri.parse("$RIVE_EMBED_ORIGIN/embed/agg").buildUpon()
        .appendQueryParameter("type", mediaType)
        .appendQueryParameter("id", tmdbId.toString())

    if (mediaType == "tv") {
        require(season != null && season > 0 && episode != null && episode > 0) {
            "TV playback requires a valid season and episode."
        }
        builder.appendQueryParameter("season", season.toString())
            .appendQueryParameter("episode", episode.toString())
    }

    return builder.build().toString()
}

@Composable
fun RivePlaybackScreen(
    tmdbId: Int,
    mediaType: String,
    title: String,
    season: Int? = null,
    episode: Int? = null,
    onBack: () -> Unit
) {
    var playerWebView by remember(tmdbId, mediaType, season, episode) { mutableStateOf<WebView?>(null) }
    var playerHost by remember(tmdbId, mediaType, season, episode) { mutableStateOf<RivePlayerHostLayout?>(null) }
    var isFullscreen by remember(tmdbId, mediaType, season, episode) { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler(enabled = isFullscreen) {
        playerHost?.exitFullscreen()
    }

    DisposableEffect(lifecycleOwner, playerWebView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> playerWebView?.onResume()
                Lifecycle.Event.ON_PAUSE -> playerWebView?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            playerWebView?.onPause()
        }
    }

    AndroidView(
        modifier = if (isFullscreen) Modifier.fillMaxSize()
        else Modifier.fillMaxSize().statusBarsPadding(),
        factory = { context ->
            RivePlayerHostLayout(
                context = context,
                tmdbId = tmdbId,
                mediaType = mediaType,
                title = title,
                season = season,
                episode = episode,
                onWebViewCreated = { playerWebView = it },
                onFullscreenChanged = { isFullscreen = it },
                onBack = onBack
            ).also { playerHost = it }
        },
        onRelease = { host ->
            host.dispose()
            if (playerHost === host) playerHost = null
            playerWebView = null
            isFullscreen = false
        }
    )
}

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@SuppressLint("SetJavaScriptEnabled")
private class RivePlayerHostLayout(
    context: Context,
    tmdbId: Int,
    mediaType: String,
    title: String,
    season: Int?,
    episode: Int?,
    private val onWebViewCreated: (WebView?) -> Unit,
    private val onFullscreenChanged: (Boolean) -> Unit,
    private val onBack: () -> Unit
) : FrameLayout(context) {

    private val activity = context.findActivity()
    private val mainContent = FrameLayout(context).apply {
        setBackgroundColor(AndroidColor.BLACK)
        layoutParams = FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }
    private val fullscreenContainer = FrameLayout(context).apply {
        setBackgroundColor(AndroidColor.BLACK)
        visibility = View.GONE
        layoutParams = FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var previousRequestedOrientation: Int? = null
    private var previousSystemUiVisibility: Int? = null
    private var playerWebView: WebView? = null

    init {
        setBackgroundColor(AndroidColor.BLACK)
        addView(mainContent)
        addView(fullscreenContainer)

        val embedUrl = buildRiveEmbedUrl(
            tmdbId = tmdbId,
            mediaType = mediaType,
            season = season,
            episode = episode
        )

        val webView = WebView(context).apply {
            setBackgroundColor(AndroidColor.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.loadsImagesAutomatically = true

            // TV-only experiment: some providers serve a different startup player
            // to Android TV user agents. Add the standard mobile UA token while
            // retaining this WebView's actual Chromium version and platform details.
            val isTelevision = (context.resources.configuration.uiMode and
                Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
            if (isTelevision) {
                val defaultUserAgent = WebSettings.getDefaultUserAgent(context)
                settings.userAgentString = if (" Mobile " in defaultUserAgent) {
                    defaultUserAgent
                } else {
                    defaultUserAgent.replace(" Safari/", " Mobile Safari/")
                        .let { if (it == defaultUserAgent) "$defaultUserAgent Mobile" else it }
                }
            }
            // Keep the provider iframe working, but do not allow scripts to open
            // unsolicited browser-style windows from the player.
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
        }
        playerWebView = webView

        val videoFrame = RiveAspectRatioFrameLayout(context).apply {
            setBackgroundColor(AndroidColor.BLACK)
            layoutParams = FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }
        videoFrame.addView(webView, FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ))
        mainContent.addView(videoFrame)

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), 0, dp(16), 0)
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xE6101422.toInt(), 0x00101422)
            )
            layoutParams = FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(68),
                Gravity.TOP
            )

            val backButton = TextView(context).apply {
                text = "‹"
                textSize = 31f
                gravity = Gravity.CENTER
                setTextColor(AndroidColor.WHITE)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(0x33252D45)
                    setStroke(dp(1), 0x557F8BA8)
                }
                contentDescription = "Back"
                setOnClickListener { onBack() }
                layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            }
            addView(backButton)

            val titleView = TextView(context).apply {
                text = title
                textSize = 16f
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(AndroidColor.WHITE)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(dp(14), 0, 0, 0)
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
            }
            addView(titleView)
        }
        mainContent.addView(header)

        val loading = ProgressBar(context).apply {
            isIndeterminate = true
            indeterminateTintList = ColorStateList.valueOf(AndroidColor.rgb(139, 156, 255))
        }
        mainContent.addView(loading, FrameLayout.LayoutParams(dp(44), dp(44), Gravity.CENTER))

        webView.webChromeClient = object : WebChromeClient() {
            // Rive's player is embedded in the page. Reject target=_blank,
            // window.open(), and other popup-window requests instead of creating
            // an unmanaged WebView or sending users to an external browser.
            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message?
            ): Boolean = false

            override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                enterFullscreen(view, callback)
            }

            override fun onHideCustomView() {
                exitFullscreen()
            }

            override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                Log.w(
                    "CineverseRive",
                    "${consoleMessage.message()} (line ${consoleMessage.lineNumber()}: ${consoleMessage.sourceId()})"
                )
                return true
            }
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                if (request == null || !request.isForMainFrame) return false

                // The top-level document is our local wrapper page. The provider
                // remains loaded as a subframe, so its video, subtitles and controls
                // are unaffected by this top-level navigation guard.
                return request.url.host != "com.inventsolutions.cineverse"
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                loading.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                loading.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                Log.w(
                    "CineverseRive",
                    "WebView load error ${error?.errorCode}: ${error?.description} (${request?.url})"
                )
                if (request?.isForMainFrame == true) loading.visibility = View.GONE
            }

            override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: android.webkit.WebResourceResponse?
            ) {
                Log.w(
                    "CineverseRive",
                    "HTTP ${errorResponse?.statusCode} for ${request?.url}"
                )
            }
        }

        val html = """
            <!doctype html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
              <style>
                html, body { margin:0; padding:0; width:100%; height:100%; overflow:hidden; background:#000; }
                iframe { display:block; width:100%; height:100%; border:0; background:#000; }
              </style>
            </head>
            <body>
              <iframe id="rive-player" src="$embedUrl"
                allow="autoplay; encrypted-media; picture-in-picture; fullscreen"
                allowfullscreen webkitallowfullscreen></iframe>
            </body>
            </html>
        """.trimIndent()
        webView.loadDataWithBaseURL(
            "https://com.inventsolutions.cineverse/",
            html,
            "text/html",
            "UTF-8",
            null
        )
        onWebViewCreated(webView)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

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
            FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        )
        mainContent.visibility = View.GONE
        fullscreenContainer.visibility = View.VISIBLE
        activity?.let { host ->
            previousRequestedOrientation = host.requestedOrientation
            previousSystemUiVisibility = host.window.decorView.systemUiVisibility
            host.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            host.window.decorView.systemUiVisibility = (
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
        activity?.let { host ->
            previousRequestedOrientation?.let { host.requestedOrientation = it }
            previousRequestedOrientation = null
            previousSystemUiVisibility?.let { host.window.decorView.systemUiVisibility = it }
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

private class RiveAspectRatioFrameLayout(context: Context) : FrameLayout(context) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val availableWidth = MeasureSpec.getSize(widthMeasureSpec)
        val availableHeight = MeasureSpec.getSize(heightMeasureSpec)
        val width = minOf(availableWidth, (availableHeight * 16f / 9f).toInt())
        val height = (width * 9f / 16f).toInt()
        super.onMeasure(
            MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
        )
    }
}
