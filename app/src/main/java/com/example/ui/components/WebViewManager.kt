package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.adblock.AdBlockerEngine
import com.example.model.BlockCategory
import com.example.model.BrowserTab
import com.example.model.NETCOM_HOME_URL
import com.example.model.UrlUtils
import com.example.ui.BrowserViewModel
import com.example.ui.WebCommand
import java.io.ByteArrayInputStream
import java.util.concurrent.ConcurrentHashMap

class WebViewPool(
    private val context: Context,
    private val viewModel: BrowserViewModel,
    private val onShowFullscreen: (View?, WebChromeClient.CustomViewCallback?) -> Unit,
) {
    private val webViews = mutableMapOf<String, WebView>()
    private val currentHostByTab = ConcurrentHashMap<String, String>()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun getOrCreate(tab: BrowserTab): WebView {
        webViews[tab.id]?.let { existing ->
            applyPrivacySettings(existing, tab)
            return existing
        }

        val webView = createConfiguredWebView(tab)
        webViews[tab.id] = webView
        if (tab.url != NETCOM_HOME_URL) {
            currentHostByTab[tab.id] = UrlUtils.extractHost(tab.url)
            webView.loadUrl(tab.url)
        }
        return webView
    }

    fun handleCommand(command: WebCommand) {
        when (command) {
            is WebCommand.LoadUrl -> {
                currentHostByTab[command.tabId] = UrlUtils.extractHost(command.url)
                webViews[command.tabId]?.loadUrl(command.url)
            }
            is WebCommand.GoBack -> {
                webViews[command.tabId]?.let { wv ->
                    if (wv.canGoBack()) wv.goBack()
                    viewModel.onNavigationStateChanged(command.tabId, wv.canGoBack(), wv.canGoForward())
                }
            }
            is WebCommand.GoForward -> {
                webViews[command.tabId]?.let { wv ->
                    if (wv.canGoForward()) wv.goForward()
                    viewModel.onNavigationStateChanged(command.tabId, wv.canGoBack(), wv.canGoForward())
                }
            }
            is WebCommand.Reload -> webViews[command.tabId]?.reload()
            is WebCommand.StopLoading -> webViews[command.tabId]?.stopLoading()
            is WebCommand.SetDesktopMode -> {
                webViews[command.tabId]?.let { wv ->
                    applyDesktopUserAgent(wv.settings, command.enabled)
                    wv.reload()
                }
            }
            is WebCommand.FindInPage -> {
                webViews[command.tabId]?.findAllAsync(command.query)
            }
            is WebCommand.FindNext -> {
                webViews[command.tabId]?.findNext(command.forward)
            }
            is WebCommand.ClearFind -> {
                webViews[command.tabId]?.clearMatches()
            }
            is WebCommand.CloseTabWebView -> {
                destroyTabWebView(command.tabId, command.wasIncognito)
            }
            is WebCommand.PurgeAllIncognito -> {
                purgeIncognitoStorage()
            }
            is WebCommand.ClearAllBrowsingData -> {
                webViews.values.forEach { wv ->
                    wv.clearHistory()
                    wv.clearCache(true)
                    wv.clearFormData()
                }
                WebStorage.getInstance().deleteAllData()
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
            }
        }
    }

    private fun destroyTabWebView(tabId: String, wasIncognito: Boolean) {
        currentHostByTab.remove(tabId)
        val wv = webViews.remove(tabId) ?: return
        wv.stopLoading()
        if (wasIncognito) {
            wv.clearHistory()
            wv.clearCache(true)
            wv.clearFormData()
        }
        (wv.parent as? ViewGroup)?.removeView(wv)
        wv.destroy()
    }

    private fun purgeIncognitoStorage() {
        CookieManager.getInstance().removeSessionCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
    }

    fun destroyAll() {
        webViews.values.forEach { wv ->
            wv.stopLoading()
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.destroy()
        }
        webViews.clear()
        currentHostByTab.clear()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createConfiguredWebView(tab: BrowserTab): WebView {
        val webView = WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }

        val s = webView.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = !tab.isIncognito
        s.databaseEnabled = !tab.isIncognito
        s.setSupportZoom(true)
        s.builtInZoomControls = true
        s.displayZoomControls = false
        s.useWideViewPort = true
        s.loadWithOverviewMode = true
        s.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        s.allowFileAccess = false
        s.allowContentAccess = false
        @Suppress("DEPRECATION")
        s.allowFileAccessFromFileURLs = false
        @Suppress("DEPRECATION")
        s.allowUniversalAccessFromFileURLs = false
        s.javaScriptCanOpenWindowsAutomatically = false
        s.setSupportMultipleWindows(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            s.safeBrowsingEnabled = true
        }
        applyDesktopUserAgent(s, tab.isDesktopMode)
        applyPrivacySettings(webView, tab)

        webView.setDownloadListener(
            DownloadListener { url, _, _, _, _ ->
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        viewModel.showStatus("Unable to open download link")
                    }
                }
            },
        )

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?,
            ): WebResourceResponse? {
                val req = request ?: return null
                val requestUrl = req.url?.toString() ?: return null
                val pageHost = currentHostByTab[tab.id].orEmpty()

                val decision = viewModel.adBlockerEngine.evaluate(
                    requestUrl = requestUrl,
                    pageHost = pageHost,
                    isMainFrame = req.isForMainFrame,
                    adBlockEnabled = viewModel.currentAdBlockEnabled,
                    strictTrackers = viewModel.currentStrictTrackers,
                )

                if (decision.isBlocked) {
                    val blockedHost = UrlUtils.extractHost(requestUrl).ifBlank {
                        decision.matchedRule ?: "ad-tracker"
                    }
                    val category = decision.category ?: BlockCategory.AD_NETWORK
                    mainHandler.post {
                        viewModel.onRequestBlocked(tab.id, blockedHost, category)
                    }
                    return WebResourceResponse(
                        "text/plain",
                        "utf-8",
                        ByteArrayInputStream(ByteArray(0)),
                    )
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
            ): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme?.lowercase() ?: ""
                if (scheme == "http" || scheme == "https") {
                    if (scheme == "http" && viewModel.currentHttpsUpgrade) {
                        val host = uri.host?.lowercase() ?: ""
                        if (host != "localhost" && !host.startsWith("127.") && !host.startsWith("192.168.")) {
                            val upgraded = uri.buildUpon().scheme("https").build().toString()
                            currentHostByTab[tab.id] = UrlUtils.extractHost(upgraded)
                            view?.loadUrl(upgraded)
                            return true
                        }
                    }
                    if (request.isForMainFrame) {
                        currentHostByTab[tab.id] = UrlUtils.extractHost(uri.toString())
                    }
                    return false
                }
                if (scheme == "mailto" || scheme == "tel") {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (_: Exception) {
                        // Ignore missing handler
                    }
                }
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                val loadedUrl = url ?: return
                currentHostByTab[tab.id] = UrlUtils.extractHost(loadedUrl)
                viewModel.onPageStarted(
                    tabId = tab.id,
                    url = loadedUrl,
                    canGoBack = view?.canGoBack() ?: false,
                    canGoForward = view?.canGoForward() ?: false,
                )
            }

            override fun onPageCommitVisible(view: WebView?, url: String?) {
                if (viewModel.currentAdBlockEnabled && view != null) {
                    view.evaluateJavascript(AdBlockerEngine.COSMETIC_AD_HIDE_JS, null)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val loadedUrl = url ?: return
                if (viewModel.currentAdBlockEnabled && view != null) {
                    view.evaluateJavascript(AdBlockerEngine.COSMETIC_AD_HIDE_JS, null)
                }
                viewModel.onPageFinished(
                    tabId = tab.id,
                    url = loadedUrl,
                    title = view?.title.orEmpty(),
                    canGoBack = view?.canGoBack() ?: false,
                    canGoForward = view?.canGoForward() ?: false,
                )
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                viewModel.onPageProgress(tab.id, newProgress)
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                    viewModel.onPageTitle(tab.id, title)
                }
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?,
            ): Boolean {
                // Block unsolicited popups when ad blocker is enabled
                if (viewModel.currentAdBlockEnabled && !isUserGesture) {
                    mainHandler.post {
                        viewModel.onRequestBlocked(tab.id, "popup-blocked", BlockCategory.MALVERTISING)
                    }
                    return false
                }
                val transport = resultMsg?.obj as? WebView.WebViewTransport
                if (isUserGesture && transport != null) {
                    val tempWebView = WebView(context)
                    tempWebView.webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            v: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean {
                            val targetUrl = request?.url?.toString()
                            if (!targetUrl.isNullOrBlank() &&
                                (targetUrl.startsWith("http://") || targetUrl.startsWith("https://"))
                            ) {
                                mainHandler.post {
                                    viewModel.openNewTab(incognito = tab.isIncognito, initialUrl = targetUrl)
                                }
                            }
                            tempWebView.destroy()
                            return true
                        }
                    }
                    transport.webView = tempWebView
                    resultMsg.sendToTarget()
                    return true
                }
                return false
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                onShowFullscreen(view, callback)
            }

            override fun onHideCustomView() {
                onShowFullscreen(null, null)
            }
        }

        return webView
    }

    private fun applyPrivacySettings(webView: WebView, tab: BrowserTab) {
        val s = webView.settings
        if (tab.isIncognito) {
            s.cacheMode = WebSettings.LOAD_NO_CACHE
            @Suppress("DEPRECATION")
            s.saveFormData = false
            CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)
        } else {
            s.cacheMode = WebSettings.LOAD_DEFAULT
            CookieManager.getInstance().setAcceptThirdPartyCookies(
                webView,
                !viewModel.currentBlockThirdPartyCookies,
            )
        }
    }

    private fun applyDesktopUserAgent(settings: WebSettings, desktop: Boolean) {
        val defaultUa = WebSettings.getDefaultUserAgent(context)
        settings.userAgentString = if (desktop) {
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        } else {
            defaultUa
        }
    }
}

@Composable
fun rememberWebViewPool(
    viewModel: BrowserViewModel,
    onShowFullscreen: (View?, WebChromeClient.CustomViewCallback?) -> Unit,
): WebViewPool {
    val context = LocalContext.current
    val pool = remember(context, viewModel) {
        WebViewPool(
            context = context,
            viewModel = viewModel,
            onShowFullscreen = onShowFullscreen,
        )
    }

    LaunchedEffect(viewModel, pool) {
        viewModel.webCommands.collect { command ->
            pool.handleCommand(command)
        }
    }

    DisposableEffect(pool) {
        onDispose {
            pool.destroyAll()
        }
    }

    return pool
}

@Composable
fun WebViewStage(
    activeTab: BrowserTab,
    pool: WebViewPool,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { ctx ->
            FrameLayout(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
            }
        },
        update = { container ->
            val webView = pool.getOrCreate(activeTab)
            val currentChild = container.getChildAt(0)
            if (currentChild !== webView) {
                container.removeAllViews()
                (webView.parent as? ViewGroup)?.removeView(webView)
                container.addView(
                    webView,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT,
                    ),
                )
            }
        },
        modifier = modifier.fillMaxSize(),
    )
}
