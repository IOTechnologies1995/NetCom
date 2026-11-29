package com.example.ui

import android.content.Intent
import android.view.View
import android.webkit.WebChromeClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.NETCOM_HOME_URL
import com.example.model.UrlUtils
import com.example.ui.components.AdBlockShieldSheet
import com.example.ui.components.LibrarySheet
import com.example.ui.components.MenuAndSettingsSheet
import com.example.ui.components.NetComBottomBar
import com.example.ui.components.NetComOmniboxBar
import com.example.ui.components.NetComSideRail
import com.example.ui.components.QuickSearchSuggestionsOverlay
import com.example.ui.components.StartPageScreen
import com.example.ui.components.TabSwitcherSheet
import com.example.ui.components.WebViewStage
import com.example.ui.components.rememberWebViewPool
import com.example.ui.theme.NetComTheme

@Composable
fun NetComBrowserScreen(
    viewModel: BrowserViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    var fullscreenView by remember { mutableStateOf<View?>(null) }
    var fullscreenCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val webViewPool = rememberWebViewPool(
        viewModel = viewModel,
        onShowFullscreen = { view, callback ->
            if (view == null) {
                fullscreenCallback?.onCustomViewHidden()
                fullscreenCallback = null
                fullscreenView = null
            } else {
                fullscreenView = view
                fullscreenCallback = callback
            }
        },
    )

    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissStatus()
        }
    }

    val activeTab = state.activeTab
    val isHome = activeTab.url == NETCOM_HOME_URL
    val activeHost = UrlUtils.extractHost(activeTab.url)
    val isSiteWhitelisted = state.customFilters.any { it.domain == activeHost && it.isWhitelist }
    val isBookmarked = state.bookmarks.any { it.url == activeTab.url }

    val shouldInterceptBack = fullscreenView != null ||
        state.isFindInPageVisible ||
        state.isOmniboxFocused ||
        state.activeSheet != ActiveSheet.NONE ||
        !isHome

    BackHandler(enabled = shouldInterceptBack) {
        when {
            fullscreenView != null -> {
                fullscreenCallback?.onCustomViewHidden()
                fullscreenCallback = null
                fullscreenView = null
            }
            state.isFindInPageVisible -> viewModel.closeFindInPage()
            state.isOmniboxFocused -> {
                focusManager.clearFocus()
                viewModel.setOmniboxFocus(false)
            }
            state.activeSheet != ActiveSheet.NONE -> viewModel.setActiveSheet(ActiveSheet.NONE)
            !isHome -> viewModel.goBack()
        }
    }

    val hasCustomHomePage = state.settings.homePageUrl != NETCOM_HOME_URL

    NetComTheme(
        browserTheme = state.settings.theme,
        darkTheme = state.settings.darkModeEnabled,
        isIncognito = activeTab.isIncognito,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .imePadding(),
        ) {
            val isExpandedScreen = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpandedScreen) {
                    NetComSideRail(
                        activeTab = activeTab,
                        tabCount = state.tabs.size,
                        hasCustomHomePage = hasCustomHomePage,
                        onBack = { viewModel.goBack() },
                        onForward = { viewModel.goForward() },
                        onHomeOrSearch = {
                            if (isHome && !hasCustomHomePage) {
                                viewModel.setOmniboxFocus(true)
                            } else {
                                viewModel.goHome()
                            }
                        },
                        onOpenTabs = { viewModel.setActiveSheet(ActiveSheet.TABS) },
                        onOpenMenu = { viewModel.setActiveSheet(ActiveSheet.MENU) },
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding(),
                ) {
                    NetComOmniboxBar(
                        activeTab = activeTab,
                        isFocused = state.isOmniboxFocused,
                        query = state.omniboxQuery,
                        adBlockEnabled = state.settings.adBlockEnabled,
                        isSiteWhitelisted = isSiteWhitelisted,
                        searchEngine = state.settings.searchEngine,
                        onQueryChange = { viewModel.updateOmniboxQuery(it) },
                        onFocusRequest = { focused ->
                            if (!focused) focusManager.clearFocus()
                            viewModel.setOmniboxFocus(focused)
                        },
                        onSubmit = { input ->
                            focusManager.clearFocus()
                            viewModel.submitOmnibox(input)
                        },
                        onShieldClick = { viewModel.setActiveSheet(ActiveSheet.SHIELD) },
                        onReloadOrStopClick = { viewModel.reloadOrStop() },
                        onToggleIncognito = { viewModel.toggleIncognitoQuickMode() },
                    )

                    AnimatedVisibility(visible = state.isFindInPageVisible) {
                        FindInPageBar(
                            query = state.findInPageQuery,
                            onQueryChange = { viewModel.updateFindQuery(it) },
                            onNext = { viewModel.findNext(forward = true) },
                            onPrev = { viewModel.findNext(forward = false) },
                            onClose = { viewModel.closeFindInPage() },
                        )
                    }

                    // Main Viewport (WebView + Start Page + Quick Search Suggestions)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        if (!isHome) {
                            WebViewStage(
                                activeTab = activeTab,
                                pool = webViewPool,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            StartPageScreen(
                                isIncognito = activeTab.isIncognito,
                                settings = state.settings,
                                sessionBlockedCount = state.sessionBlockedCount,
                                bookmarks = state.bookmarks,
                                onQuickSearchClick = { viewModel.setOmniboxFocus(true) },
                                onNavigateUrl = { url -> viewModel.navigateInActiveTab(url) },
                                onOpenShield = { viewModel.setActiveSheet(ActiveSheet.SHIELD) },
                                onToggleIncognito = { viewModel.toggleIncognitoQuickMode() },
                                onPurgeIncognito = { viewModel.purgeIncognitoTabs() },
                            )
                        }

                        if (state.isOmniboxFocused) {
                            QuickSearchSuggestionsOverlay(
                                query = state.omniboxQuery,
                                searchEngine = state.settings.searchEngine,
                                bookmarks = state.bookmarks,
                                history = if (activeTab.isIncognito) emptyList() else state.history,
                                onSelectSearchEngine = { viewModel.setSearchEngine(it) },
                                onSelectUrl = { input ->
                                    focusManager.clearFocus()
                                    viewModel.submitOmnibox(input)
                                },
                                onDismiss = {
                                    focusManager.clearFocus()
                                    viewModel.setOmniboxFocus(false)
                                },
                            )
                        }

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp),
                        )
                    }

                    if (!isExpandedScreen) {
                        NetComBottomBar(
                            activeTab = activeTab,
                            tabCount = state.tabs.size,
                            hasCustomHomePage = hasCustomHomePage,
                            onBack = { viewModel.goBack() },
                            onForward = { viewModel.goForward() },
                            onHomeOrSearch = {
                                if (isHome && !hasCustomHomePage) {
                                    viewModel.setOmniboxFocus(true)
                                } else {
                                    viewModel.goHome()
                                }
                            },
                            onOpenTabs = { viewModel.setActiveSheet(ActiveSheet.TABS) },
                            onOpenMenu = { viewModel.setActiveSheet(ActiveSheet.MENU) },
                        )
                    }
                }
            }

            // Fullscreen HTML5 Video Overlay
            val fsView = fullscreenView
            if (fsView != null) {
                AndroidView(
                    factory = { fsView },
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                )
            }

            // Modal Bottom Sheets
            when (state.activeSheet) {
                ActiveSheet.TABS -> {
                    TabSwitcherSheet(
                        tabs = state.tabs,
                        activeTabId = activeTab.id,
                        onSelectTab = { viewModel.selectTab(it) },
                        onCloseTab = { viewModel.closeTab(it) },
                        onNewTab = { incognito -> viewModel.openNewTab(incognito) },
                        onPurgeIncognito = { viewModel.purgeIncognitoTabs() },
                        onDismiss = { viewModel.setActiveSheet(ActiveSheet.NONE) },
                    )
                }
                ActiveSheet.SHIELD -> {
                    AdBlockShieldSheet(
                        activeTab = activeTab,
                        settings = state.settings,
                        customFilters = state.customFilters,
                        onToggleAdBlock = { viewModel.setAdBlockEnabled(it) },
                        onToggleStrictTrackers = { viewModel.setStrictTrackerBlock(it) },
                        onToggleThirdPartyCookies = { viewModel.setBlockThirdPartyCookies(it) },
                        onToggleHttpsUpgrade = { viewModel.setHttpsUpgradeEnabled(it) },
                        onToggleSiteWhitelist = { viewModel.toggleSiteShieldWhitelist(it) },
                        onAddCustomRule = { domain, isWhitelist ->
                            viewModel.addCustomRule(domain, isWhitelist)
                        },
                        onRemoveCustomRule = { viewModel.removeCustomRule(it) },
                        onDismiss = { viewModel.setActiveSheet(ActiveSheet.NONE) },
                    )
                }
                ActiveSheet.LIBRARY -> {
                    LibrarySheet(
                        bookmarks = state.bookmarks,
                        history = state.history,
                        onNavigateUrl = { viewModel.navigateInActiveTab(it) },
                        onDeleteBookmark = { viewModel.removeBookmark(it) },
                        onDeleteHistory = { viewModel.deleteHistoryItem(it) },
                        onClearHistory = { viewModel.clearHistory() },
                        onDismiss = { viewModel.setActiveSheet(ActiveSheet.NONE) },
                    )
                }
                ActiveSheet.MENU, ActiveSheet.SETTINGS -> {
                    MenuAndSettingsSheet(
                        activeTab = activeTab,
                        isBookmarked = isBookmarked,
                        settings = state.settings,
                        onNewTab = { incognito -> viewModel.openNewTab(incognito) },
                        onToggleBookmark = { viewModel.toggleBookmarkForActiveTab() },
                        onOpenLibrary = { viewModel.setActiveSheet(ActiveSheet.LIBRARY) },
                        onOpenShield = { viewModel.setActiveSheet(ActiveSheet.SHIELD) },
                        onOpenFindInPage = { viewModel.openFindInPage() },
                        onToggleDesktopMode = { viewModel.toggleDesktopMode() },
                        onSharePage = {
                            if (activeTab.url != NETCOM_HOME_URL) {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
                                    putExtra(Intent.EXTRA_TEXT, activeTab.url)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                            }
                        },
                        onOpenStartPage = { viewModel.goToStartPage() },
                        onSelectSearchEngine = { viewModel.setSearchEngine(it) },
                        onSelectTheme = { viewModel.setTheme(it) },
                        onSaveHomePage = { viewModel.setHomePageUrl(it) },
                        onUseCurrentPageAsHome = { viewModel.setCurrentPageAsHomePage() },
                        onResetHomePage = { viewModel.resetHomePageToDefault() },
                        onToggleDarkMode = { viewModel.setDarkModeEnabled(it) },
                        onClearAllData = { viewModel.clearAllBrowsingData() },
                        onDismiss = { viewModel.setActiveSheet(ActiveSheet.NONE) },
                    )
                }
                ActiveSheet.NONE -> Unit
            }
        }
    }
}

@Composable
private fun FindInPageBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onClose: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Find in page…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("find_in_page_input"),
                )
            }
            IconButton(onClick = onPrev) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Previous match",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Next match",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("find_in_page_close")) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close find",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
