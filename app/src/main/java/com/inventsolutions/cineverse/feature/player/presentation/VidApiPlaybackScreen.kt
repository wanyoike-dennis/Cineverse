package com.inventsolutions.cineverse.feature.player.presentation

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import dagger.hilt.android.EntryPointAccessors
import com.inventsolutions.cineverse.core.database.PlaybackProgressEntryPoint
import com.inventsolutions.cineverse.data.local.dao.PlaybackProgressDao
import com.inventsolutions.cineverse.data.local.entity.PlaybackProgressEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.pm.ActivityInfo
import android.content.res.ColorStateList
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private const val VIDAPI_EMBED_ORIGIN = "https://vaplayer.ru"
private const val VIDAPI_DOCUMENTATION_ORIGIN = "https://vidapi.ru"

internal fun buildVidApiEmbedUrl(
    tmdbId: Int,
    mediaType: String,
    season: Int?,
    episode: Int?,
    resumeAtSeconds: Long?
): String {
    require(tmdbId > 0) { "TMDB ID must be positive." }
    require(mediaType == "movie" || mediaType == "tv") { "Unsupported VidAPI media type." }
    val path = if (mediaType == "tv") {
        require(season != null && season > 0 && episode != null && episode > 0) {
            "TV playback requires a valid season and episode."
        }
        "/embed/tv/$tmdbId/$season/$episode"
    } else {
        "/embed/movie/$tmdbId"
    }
    return Uri.parse(VIDAPI_EMBED_ORIGIN + path).buildUpon()
        .appendQueryParameter("primaryColor", "#8B9CFF")
        .appendQueryParameter("autoplay", "0")
        .apply {
            if (!resumeAtSeconds.isNullOrZero()) {
                appendQueryParameter("resumeAt", resumeAtSeconds.toString())
            }
        }
        .build()
        .toString()
}

private fun Long?.isNullOrZero() = this == null || this <= 0L

@Composable
fun VidApiPlaybackScreen(
    tmdbId: Int,
    mediaType: String,
    title: String,
    season: Int? = null,
    episode: Int? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val screenScope = rememberCoroutineScope()
    val progressDao = remember(context) {
        EntryPointAccessors.fromApplication(context.applicationContext, PlaybackProgressEntryPoint::class.java)
            .playbackProgressDao()
    }
    val progressKey = if (mediaType == "tv") "tv_${tmdbId}_s${season}_e$episode" else "movie_$tmdbId"
    var savedProgress by remember(tmdbId, mediaType, season, episode) { mutableStateOf<PlaybackProgressEntity?>(null) }
    var progressLoaded by remember(tmdbId, mediaType, season, episode) { mutableStateOf(false) }
    var playbackDecisionMade by remember(tmdbId, mediaType, season, episode) { mutableStateOf(false) }
    LaunchedEffect(progressDao, progressKey) {
        savedProgress = VidApiWatchProgressStore.read(progressDao, progressKey)
        progressLoaded = true
        playbackDecisionMade = savedProgress == null
    }
    var playerWebView by remember(tmdbId, mediaType, season, episode) { mutableStateOf<WebView?>(null) }
    var playerHost by remember(tmdbId, mediaType, season, episode) { mutableStateOf<VidApiPlayerHostLayout?>(null) }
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

    if (!progressLoaded) {
        Box(Modifier.fillMaxSize().background(Color.Black))
    } else if (savedProgress != null && !playbackDecisionMade) {
        AlertDialog(
            onDismissRequest = { playbackDecisionMade = true },
            title = { Text("Continue watching?") },
            text = { Text("You have saved progress for this title. Would you like to resume where you left off or start from the beginning?") },
            confirmButton = {
                TextButton(onClick = { playbackDecisionMade = true }) {
                    Text("Resume")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    playbackDecisionMade = true
                    savedProgress = null
                    screenScope.launch {
                        withContext(Dispatchers.IO) {
                            progressDao.clearProgress(progressKey)
                        }
                    }
                }) {
                    Text("Start over")
                }
            }
        )
    } else AndroidView(
        modifier = if (isFullscreen) Modifier.fillMaxSize()
        else Modifier.fillMaxSize().statusBarsPadding(),
        factory = { viewContext ->
            VidApiPlayerHostLayout(
                context = viewContext,
                tmdbId = tmdbId,
                mediaType = mediaType,
                title = title,
                season = season,
                episode = episode,
                savedProgress = savedProgress,
                progressDao = progressDao,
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
private class VidApiPlayerHostLayout(
    context: Context,
    tmdbId: Int,
    mediaType: String,
    title: String,
    season: Int?,
    episode: Int?,
    savedProgress: PlaybackProgressEntity?,
    private val progressDao: PlaybackProgressDao,
    private val onWebViewCreated: (WebView?) -> Unit,
    private val onFullscreenChanged: (Boolean) -> Unit,
    private val onBack: () -> Unit
) : FrameLayout(context) {

    private val activity = context.findActivity()
    private val progressKey = if (mediaType == "tv") {
        "tv_${tmdbId}_s${season}_e$episode"
    } else {
        "movie_$tmdbId"
    }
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
    private var progressBridge: VidApiProgressBridge? = null
    private val hostScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var embedLoaded = false
    private val embedLoadTimeout = Runnable {
        if (!embedLoaded) showPlayerError("VidAPI is taking too long to respond. Check your connection and try again.")
    }

    init {
        setBackgroundColor(AndroidColor.BLACK)
        addView(mainContent)
        addView(fullscreenContainer)

        val embedUrl = buildVidApiEmbedUrl(
            tmdbId = tmdbId,
            mediaType = mediaType,
            season = season,
            episode = episode,
            resumeAtSeconds = savedProgress?.watchedSeconds
        )

        val webView = WebView(context).apply {
            setBackgroundColor(AndroidColor.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.loadsImagesAutomatically = true
            // Keep Chromium's native device identity. Spoofing a mobile user-agent
            // on Android TV can make providers select an incompatible player layout.
            id = View.generateViewId()
            isFocusable = true
            isFocusableInTouchMode = true
            descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            // Keep the provider iframe working, but do not allow scripts to open
            // unsolicited browser-style windows from the player.
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            progressBridge = VidApiProgressBridge(
                progressDao, progressKey, tmdbId, mediaType, season, episode,
                onEmbedLoadedCallback = { handleEmbedLoaded() }
            )
            addJavascriptInterface(progressBridge!!, "CineverseBridge")
        }
        playerWebView = webView

        val videoFrame = VidApiAspectRatioFrameLayout(context).apply {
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
                background = createTvFocusBackground(oval = true, defaultColor = 0x33252D45)
                isFocusable = true
                isFocusableInTouchMode = true
                contentDescription = "Back"
                setOnClickListener { onBack() }
                layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply {
                    rightMargin = dp(4)
                }
            }
            addView(backButton)
            backButton.nextFocusDownId = webView.id
            webView.nextFocusUpId = backButton.id
            val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? android.app.UiModeManager
            if (uiModeManager?.currentModeType == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION) {
                backButton.requestFocus()
            }

            val titleBlock = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), 0, dp(8), 0)
                layoutParams = LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
                isClickable = false
                isFocusable = false
            }
            val titleView = TextView(context).apply {
                text = title
                textSize = 16f
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(AndroidColor.WHITE)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                gravity = Gravity.CENTER_VERTICAL
            }
            val playbackContext = TextView(context).apply {
                text = if (mediaType == "tv") {
                    "SEASON ${season ?: 1}  •  EPISODE ${episode ?: 1}"
                } else {
                    "NOW PLAYING  •  MOVIE"
                }
                textSize = 10f
                maxLines = 1
                letterSpacing = 0.08f
                setTextColor(0xFFB7C1D8.toInt())
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(3), 0, 0)
            }
            titleBlock.addView(titleView, LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT
            ))
            titleBlock.addView(playbackContext, LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT
            ))
            addView(titleBlock)


        }
        mainContent.addView(header)


        val loading = ProgressBar(context).apply {
            isIndeterminate = true
            indeterminateTintList = ColorStateList.valueOf(AndroidColor.rgb(139, 156, 255))
        }
        mainContent.addView(loading, FrameLayout.LayoutParams(dp(44), dp(44), Gravity.CENTER))
        val loadingLabel = TextView(context).apply {
            text = "Connecting to VidAPI…"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFFCBD2E2.toInt())
            layoutParams = FrameLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER
            ).apply { topMargin = dp(76) }
        }
        loadingLabel.tag = "vidapi_loading_label"
        mainContent.addView(loadingLabel)

        val errorPanel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(24), dp(28), dp(24))
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(0xEE151D2E.toInt())
                setStroke(dp(1), 0xFF35415A.toInt())
            }
            visibility = View.GONE
            isFocusable = true
            isFocusableInTouchMode = true
            layoutParams = FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ).apply {
                leftMargin = dp(28)
                rightMargin = dp(28)
            }
        }
        val errorMessage = TextView(context).apply {
            text = "We couldn't load the VidAPI player. Check your connection and try again."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(AndroidColor.WHITE)
        }
        val retryButton = TextView(context).apply {
            text = "Try again"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(AndroidColor.WHITE)
            isFocusable = true
            isFocusableInTouchMode = true
            background = createTvFocusBackground(oval = false, defaultColor = 0xFF5368D8.toInt())
            setPadding(dp(24), dp(12), dp(24), dp(12))
            minimumWidth = dp(132)
            nextFocusUpId = webView.id
            setOnClickListener {
                errorPanel.visibility = View.GONE
                loading.visibility = View.VISIBLE
                loadingLabel.text = "Reconnecting to VidAPI…"
                beginEmbedLoadAttempt()
                webView.reload()
            }
            layoutParams = LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT,
                dp(48)
            ).apply { topMargin = dp(18) }
        }
        errorPanel.addView(errorMessage)
        errorPanel.addView(retryButton)
        errorPanel.tag = "vidapi_error_panel"
        mainContent.addView(errorPanel)

        webView.webChromeClient = object : WebChromeClient() {
            // VidAPI's player is embedded in the page. Reject target=_blank,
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
                loadingLabel.text = "Connecting to VidAPI…"
                errorPanel.visibility = View.GONE
                beginEmbedLoadAttempt()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                // This is only the local wrapper document. The embedded VidAPI
                // player reports its own load event through CineverseBridge.
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    showPlayerError("We couldn't load the VidAPI player. Check your connection and try again.")
                }
            }

            override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: WebResourceResponse?
            ) {
                if (request?.isForMainFrame == true &&
                    (errorResponse?.statusCode ?: 200) >= 400
                ) {
                    showPlayerError("VidAPI returned an error while loading the player. Please try again.")
                }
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
              <iframe id="vidapi-player" src="$embedUrl"
                allow="autoplay; encrypted-media; picture-in-picture; fullscreen"
                allowfullscreen webkitallowfullscreen
                onload="try { CineverseBridge.onEmbedLoaded(); } catch (ignored) {}"></iframe>
              <script>
                window.addEventListener('message', function(event) {
                  if (![ '$VIDAPI_EMBED_ORIGIN', '$VIDAPI_DOCUMENTATION_ORIGIN' ].includes(event.origin)) return;
                  if (!event.data || event.data.type !== 'PLAYER_EVENT' || !event.data.data) return;
                  try {
                    CineverseBridge.onPlayerEvent(JSON.stringify(event.data.data));
                  } catch (ignored) {}
                });
              </script>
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
        beginEmbedLoadAttempt()
        onWebViewCreated(webView)
    }

    private fun beginEmbedLoadAttempt() {
        embedLoaded = false
        mainHandler.removeCallbacks(embedLoadTimeout)
        mainHandler.postDelayed(embedLoadTimeout, 25_000L)
    }

    private fun handleEmbedLoaded() {
        hostScope.launch {
            embedLoaded = true
            mainHandler.removeCallbacks(embedLoadTimeout)
            // The iframe has loaded; keep the provider's own controls unobstructed.
            findLoadingViews().forEach { it.visibility = View.GONE }
        }
    }

    private fun showPlayerError(message: String) {
        mainHandler.removeCallbacks(embedLoadTimeout)
        embedLoaded = false
        val panel = findViewWithTag<LinearLayout>("vidapi_error_panel") ?: return
        val label = panel.getChildAt(0) as? TextView
        label?.text = message
        panel.visibility = View.VISIBLE
        findLoadingViews().forEach { it.visibility = View.GONE }
        panel.requestFocus()
    }

    private fun findLoadingViews(): List<View> = buildList {
        for (index in 0 until mainContent.childCount) {
            val child = mainContent.getChildAt(index)
            if (child is ProgressBar || child.tag == "vidapi_loading_label") add(child)
        }
    }

    private fun createTvFocusBackground(oval: Boolean, defaultColor: Int): StateListDrawable {
        fun drawable(color: Int, strokeColor: Int, strokeWidth: Int): GradientDrawable =
            GradientDrawable().apply {
                shape = if (oval) GradientDrawable.OVAL else GradientDrawable.RECTANGLE
                if (!oval) cornerRadius = dp(10).toFloat()
                setColor(color)
                if (strokeWidth > 0) setStroke(dp(strokeWidth), strokeColor)
            }

        return StateListDrawable().apply {
            addState(
                intArrayOf(android.R.attr.state_focused),
                drawable(0xFF263B75.toInt(), AndroidColor.WHITE, 3)
            )
            addState(
                intArrayOf(android.R.attr.state_pressed),
                drawable(0xFF344B91.toInt(), 0xFFB8C5FF.toInt(), 2)
            )
            addState(intArrayOf(), drawable(defaultColor, 0x557F8BA8, 1))
        }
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
        playerWebView?.requestFocus()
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
            val uiModeManager = host.getSystemService(Context.UI_MODE_SERVICE) as? android.app.UiModeManager
            if (uiModeManager?.currentModeType != android.content.res.Configuration.UI_MODE_TYPE_TELEVISION) {
                host.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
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
        mainHandler.removeCallbacks(embedLoadTimeout)
        hostScope.cancel()
        exitFullscreen()
        progressBridge?.dispose()
        progressBridge = null
        playerWebView?.let { webView ->
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.removeJavascriptInterface("CineverseBridge")
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.removeAllViews()
            webView.destroy()
        }
        playerWebView = null
        onWebViewCreated(null)
    }
}

private class VidApiProgressBridge(
    private val progressDao: PlaybackProgressDao,
    private val progressKey: String,
    private val tmdbId: Int,
    private val mediaType: String,
    private val season: Int?,
    private val episode: Int?,
    private val onEmbedLoadedCallback: () -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @JavascriptInterface
    fun onEmbedLoaded() {
        onEmbedLoadedCallback()
    }

    @JavascriptInterface
    fun onPlayerEvent(payload: String) {
        val event = runCatching { org.json.JSONObject(payload) }.getOrNull() ?: return
        val info = event.optJSONObject("player_info") ?: return
        if (info.optString("tmdb") != tmdbId.toString()) return
        if (info.optString("mediaType") != mediaType) return
        if (mediaType == "tv" &&
            (info.optString("season") != season.toString() || info.optString("episode") != episode.toString())
        ) return
        scope.launch {
            VidApiWatchProgressStore.saveEvent(
                progressDao, progressKey, tmdbId, mediaType, season, episode, payload
            )
        }
    }

    fun dispose() = scope.cancel()
}

private class VidApiAspectRatioFrameLayout(context: Context) : FrameLayout(context) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val widthLimit = MeasureSpec.getSize(widthMeasureSpec)
        val heightLimit = MeasureSpec.getSize(heightMeasureSpec)

        val maxWidth = if (widthMode == MeasureSpec.UNSPECIFIED) {
            resources.displayMetrics.widthPixels
        } else widthLimit
        val maxHeight = if (heightMode == MeasureSpec.UNSPECIFIED) {
            resources.displayMetrics.heightPixels
        } else heightLimit

        // Fit a 16:9 player inside the available window without stretching or
        // allowing an unspecified measure dimension to collapse the video.
        val widthFromHeight = (maxHeight * 16f / 9f).toInt()
        val measuredWidth = minOf(maxWidth, widthFromHeight).coerceAtLeast(1)
        val measuredHeight = (measuredWidth * 9f / 16f).toInt().coerceAtLeast(1)

        super.onMeasure(
            MeasureSpec.makeMeasureSpec(measuredWidth, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(measuredHeight, MeasureSpec.EXACTLY)
        )
    }
}
