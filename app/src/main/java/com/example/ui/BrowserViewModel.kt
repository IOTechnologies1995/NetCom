package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.adblock.AdBlockerEngine
import com.example.data.local.BookmarkEntity
import com.example.data.local.CustomFilterEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.NetComDatabase
import com.example.data.preferences.BrowserSettings
import com.example.data.preferences.SettingsRepository
import com.example.data.repository.BrowserRepository
import com.example.model.BlockCategory
import com.example.model.BlockedEntry
import com.example.model.BrowserTab
import com.example.model.BrowserTheme
import com.example.model.NETCOM_HOME_URL
import com.example.model.SearchEngine
import com.example.model.UrlUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveSheet {
    NONE,
    TABS,
    SHIELD,
    LIBRARY,
    MENU,
    SETTINGS,
}

sealed interface WebCommand {
    data class LoadUrl(val tabId: String, val url: String) : WebCommand
    data class GoBack(val tabId: String) : WebCommand
    data class GoForward(val tabId: String) : WebCommand
    data class Reload(val tabId: String) : WebCommand
    data class StopLoading(val tabId: String) : WebCommand
    data class SetDesktopMode(val tabId: String, val enabled: Boolean) : WebCommand
    data class FindInPage(val tabId: String, val query: String) : WebCommand
    data class FindNext(val tabId: String, val forward: Boolean) : WebCommand
    data class ClearFind(val tabId: String) : WebCommand
    data class CloseTabWebView(val tabId: String, val wasIncognito: Boolean) : WebCommand
    data object PurgeAllIncognito : WebCommand
    data object ClearAllBrowsingData : WebCommand
}

data class BrowserUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab()),
    val activeTabId: String = "",
    val settings: BrowserSettings = BrowserSettings(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val history: List<HistoryEntity> = emptyList(),
    val customFilters: List<CustomFilterEntity> = emptyList(),
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val isOmniboxFocused: Boolean = false,
    val omniboxQuery: String = "",
    val isFindInPageVisible: Boolean = false,
    val findInPageQuery: String = "",
    val sessionBlockedCount: Int = 0,
    val statusBannerMessage: String? = null,
) {
    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()

    val standardTabsCount: Int
        get() = tabs.count { !it.isIncognito }

    val incognitoTabsCount: Int
        get() = tabs.count { it.isIncognito }
}

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NetComDatabase.getInstance(application)
    private val settingsRepository = SettingsRepository(application)
    private val repository = BrowserRepository(database.browserDao(), settingsRepository)

    val adBlockerEngine = AdBlockerEngine()

    @Volatile
    var currentAdBlockEnabled: Boolean = true
        private set

    @Volatile
    var currentStrictTrackers: Boolean = true
        private set

    @Volatile
    var currentHttpsUpgrade: Boolean = true
        private set

    @Volatile
    var currentBlockThirdPartyCookies: Boolean = true
        private set

    private val initialTab = BrowserTab()
    private val _tabs = MutableStateFlow(listOf(initialTab))
    private val _activeTabId = MutableStateFlow(initialTab.id)
    private val _activeSheet = MutableStateFlow(ActiveSheet.NONE)
    private val _isOmniboxFocused = MutableStateFlow(false)
    private val _omniboxQuery = MutableStateFlow("")
    private val _isFindInPageVisible = MutableStateFlow(false)
    private val _findInPageQuery = MutableStateFlow("")
    private val _sessionBlockedCount = MutableStateFlow(0)
    private val _statusBannerMessage = MutableStateFlow<String?>(null)

    private val _webCommands = MutableSharedFlow<WebCommand>(extraBufferCapacity = 32)
    val webCommands = _webCommands.asSharedFlow()

    val uiState: StateFlow<BrowserUiState> = combine(
        _tabs,
        _activeTabId,
        repository.settings,
        repository.bookmarks,
        repository.history,
        repository.customFilters,
        _activeSheet,
        _isOmniboxFocused,
        _omniboxQuery,
        _isFindInPageVisible,
        _findInPageQuery,
        _sessionBlockedCount,
        _statusBannerMessage,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tabs = values[0] as List<BrowserTab>
        val activeId = values[1] as String
        val settings = values[2] as BrowserSettings
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[3] as List<BookmarkEntity>
        @Suppress("UNCHECKED_CAST")
        val history = values[4] as List<HistoryEntity>
        @Suppress("UNCHECKED_CAST")
        val filters = values[5] as List<CustomFilterEntity>
        val sheet = values[6] as ActiveSheet
        val omniboxFocused = values[7] as Boolean
        val omniboxQuery = values[8] as String
        val findVisible = values[9] as Boolean
        val findQuery = values[10] as String
        val sessionBlocked = values[11] as Int
        val bannerMsg = values[12] as String?

        BrowserUiState(
            tabs = tabs,
            activeTabId = activeId,
            settings = settings,
            bookmarks = bookmarks,
            history = history,
            customFilters = filters,
            activeSheet = sheet,
            isOmniboxFocused = omniboxFocused,
            omniboxQuery = omniboxQuery,
            isFindInPageVisible = findVisible,
            findInPageQuery = findQuery,
            sessionBlockedCount = sessionBlocked,
            statusBannerMessage = bannerMsg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BrowserUiState(
            tabs = listOf(initialTab),
            activeTabId = initialTab.id,
        ),
    )

    private var appliedInitialHomePage = false

    init {
        viewModelScope.launch {
            repository.settings.collect { s ->
                currentAdBlockEnabled = s.adBlockEnabled
                currentStrictTrackers = s.strictTrackerBlock
                currentHttpsUpgrade = s.httpsUpgradeEnabled
                currentBlockThirdPartyCookies = s.blockThirdPartyCookies
                if (!appliedInitialHomePage) {
                    appliedInitialHomePage = true
                    if (s.homePageUrl != NETCOM_HOME_URL &&
                        _tabs.value.size == 1 &&
                        _tabs.value.first().id == initialTab.id &&
                        _tabs.value.first().url == NETCOM_HOME_URL
                    ) {
                        navigateInTab(initialTab.id, s.homePageUrl)
                    }
                }
            }
        }
        viewModelScope.launch {
            repository.customFilters.collect { filters ->
                val blocked = filters.filter { !it.isWhitelist }.map { it.domain }.toSet()
                val whitelisted = filters.filter { it.isWhitelist }.map { it.domain }.toSet()
                adBlockerEngine.updateCustomRules(blocked, whitelisted)
            }
        }
    }

    fun submitOmnibox(rawInput: String) {
        val currentState = uiState.value
        val activeTab = currentState.activeTab
        val normalized = UrlUtils.normalizeToLoadUrl(
            rawInput = rawInput,
            searchEngine = currentState.settings.searchEngine,
            upgradeHttps = currentState.settings.httpsUpgradeEnabled,
        )
        _isOmniboxFocused.value = false
        _omniboxQuery.value = if (normalized == NETCOM_HOME_URL) "" else normalized
        navigateInTab(activeTab.id, normalized)
    }

    fun navigateInActiveTab(url: String) {
        val activeTab = uiState.value.activeTab
        _isOmniboxFocused.value = false
        _activeSheet.value = ActiveSheet.NONE
        navigateInTab(activeTab.id, url)
    }

    fun navigateInTab(tabId: String, rawUrl: String) {
        val currentSettings = uiState.value.settings
        val resolvedUrl = if (rawUrl == NETCOM_HOME_URL) {
            NETCOM_HOME_URL
        } else {
            UrlUtils.normalizeToLoadUrl(
                rawInput = rawUrl,
                searchEngine = currentSettings.searchEngine,
                upgradeHttps = currentSettings.httpsUpgradeEnabled,
            )
        }

        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = resolvedUrl,
                        title = if (resolvedUrl == NETCOM_HOME_URL) {
                            if (tab.isIncognito) "Incognito Tab" else "New Tab"
                        } else {
                            UrlUtils.formatDisplayHost(resolvedUrl)
                        },
                        isLoading = resolvedUrl != NETCOM_HOME_URL,
                        progress = if (resolvedUrl == NETCOM_HOME_URL) 0 else 10,
                        blockedCount = 0,
                        blockedEntries = emptyList(),
                        securityState = UrlUtils.securityStateFor(resolvedUrl),
                        lastUpdated = System.currentTimeMillis(),
                    )
                } else {
                    tab
                }
            }
        }

        if (resolvedUrl != NETCOM_HOME_URL) {
            _webCommands.tryEmit(WebCommand.LoadUrl(tabId, resolvedUrl))
        }
    }

    fun openNewTab(incognito: Boolean, initialUrl: String? = null) {
        val targetUrl = initialUrl ?: if (incognito) {
            NETCOM_HOME_URL
        } else {
            uiState.value.settings.homePageUrl
        }
        val newTab = BrowserTab(
            url = targetUrl,
            title = if (incognito) "Incognito Tab" else "New Tab",
            isIncognito = incognito,
            securityState = UrlUtils.securityStateFor(targetUrl),
        )
        _tabs.update { it + newTab }
        _activeTabId.value = newTab.id
        _activeSheet.value = ActiveSheet.NONE
        _isFindInPageVisible.value = false
        _omniboxQuery.value = if (targetUrl == NETCOM_HOME_URL) "" else targetUrl
        _isOmniboxFocused.value = targetUrl == NETCOM_HOME_URL
        if (targetUrl != NETCOM_HOME_URL) {
            navigateInTab(newTab.id, targetUrl)
        }
    }

    fun selectTab(tabId: String) {
        val target = _tabs.value.firstOrNull { it.id == tabId } ?: return
        _activeTabId.value = target.id
        _activeSheet.value = ActiveSheet.NONE
        _isOmniboxFocused.value = false
        _isFindInPageVisible.value = false
        _omniboxQuery.value = if (target.url == NETCOM_HOME_URL) "" else target.url
    }

    fun closeTab(tabId: String) {
        val currentList = _tabs.value
        val closingTab = currentList.firstOrNull { it.id == tabId } ?: return
        _webCommands.tryEmit(WebCommand.CloseTabWebView(tabId, closingTab.isIncognito))

        val remaining = currentList.filterNot { it.id == tabId }
        if (remaining.isEmpty()) {
            val fresh = BrowserTab(
                isIncognito = closingTab.isIncognito,
                title = if (closingTab.isIncognito) "Incognito Tab" else "New Tab",
            )
            _tabs.value = listOf(fresh)
            _activeTabId.value = fresh.id
            _omniboxQuery.value = ""
        } else {
            _tabs.value = remaining
            if (_activeTabId.value == tabId) {
                val nextActive = remaining.last()
                _activeTabId.value = nextActive.id
                _omniboxQuery.value = if (nextActive.url == NETCOM_HOME_URL) "" else nextActive.url
            }
        }
    }

    fun purgeIncognitoTabs() {
        val incognitoTabs = _tabs.value.filter { it.isIncognito }
        incognitoTabs.forEach { tab ->
            _webCommands.tryEmit(WebCommand.CloseTabWebView(tab.id, wasIncognito = true))
        }
        _webCommands.tryEmit(WebCommand.PurgeAllIncognito)

        val standardTabs = _tabs.value.filter { !it.isIncognito }
        val updatedTabs = standardTabs.ifEmpty { listOf(BrowserTab()) }
        _tabs.value = updatedTabs
        if (_tabs.value.none { it.id == _activeTabId.value }) {
            val next = updatedTabs.last()
            _activeTabId.value = next.id
            _omniboxQuery.value = if (next.url == NETCOM_HOME_URL) "" else next.url
        }
        _activeSheet.value = ActiveSheet.NONE
        showStatus("Incognito session purged")
    }

    fun toggleIncognitoQuickMode() {
        val active = uiState.value.activeTab
        if (active.isIncognito) {
            val standard = _tabs.value.lastOrNull { !it.isIncognito }
            if (standard != null) {
                selectTab(standard.id)
            } else {
                openNewTab(incognito = false)
            }
        } else {
            val existingIncognito = _tabs.value.lastOrNull { it.isIncognito }
            if (existingIncognito != null) {
                selectTab(existingIncognito.id)
            } else {
                openNewTab(incognito = true)
            }
        }
    }

    fun goHome() {
        val active = uiState.value.activeTab
        val configuredHome = uiState.value.settings.homePageUrl
        _isOmniboxFocused.value = false
        _activeSheet.value = ActiveSheet.NONE
        if (configuredHome == NETCOM_HOME_URL || active.isIncognito) {
            goToStartPage()
        } else {
            navigateInTab(active.id, configuredHome)
        }
    }

    fun goToStartPage() {
        val active = uiState.value.activeTab
        _isOmniboxFocused.value = false
        _activeSheet.value = ActiveSheet.NONE
        _omniboxQuery.value = ""
        _tabs.update { list ->
            list.map {
                if (it.id == active.id) {
                    it.copy(
                        url = NETCOM_HOME_URL,
                        title = if (it.isIncognito) "Incognito Tab" else "New Tab",
                        isLoading = false,
                        progress = 0,
                        blockedCount = 0,
                        blockedEntries = emptyList(),
                        securityState = UrlUtils.securityStateFor(NETCOM_HOME_URL),
                    )
                } else {
                    it
                }
            }
        }
    }

    fun goBack() {
        val active = uiState.value.activeTab
        if (active.url == NETCOM_HOME_URL) return
        if (active.canGoBack) {
            _webCommands.tryEmit(WebCommand.GoBack(active.id))
        } else {
            goToStartPage()
        }
    }

    fun goForward() {
        val active = uiState.value.activeTab
        if (active.url == NETCOM_HOME_URL || !active.canGoForward) return
        _webCommands.tryEmit(WebCommand.GoForward(active.id))
    }

    fun reloadOrStop() {
        val active = uiState.value.activeTab
        if (active.url == NETCOM_HOME_URL) return
        if (active.isLoading) {
            _webCommands.tryEmit(WebCommand.StopLoading(active.id))
        } else {
            _webCommands.tryEmit(WebCommand.Reload(active.id))
        }
    }

    fun toggleDesktopMode() {
        val active = uiState.value.activeTab
        val next = !active.isDesktopMode
        _tabs.update { list ->
            list.map { if (it.id == active.id) it.copy(isDesktopMode = next) else it }
        }
        _webCommands.tryEmit(WebCommand.SetDesktopMode(active.id, next))
        _activeSheet.value = ActiveSheet.NONE
        showStatus(if (next) "Desktop site enabled" else "Mobile site enabled")
    }

    fun setOmniboxFocus(focused: Boolean) {
        _isOmniboxFocused.value = focused
        if (focused) {
            val url = uiState.value.activeTab.url
            _omniboxQuery.value = if (url == NETCOM_HOME_URL) "" else url
        }
    }

    fun updateOmniboxQuery(query: String) {
        _omniboxQuery.value = query
    }

    fun setActiveSheet(sheet: ActiveSheet) {
        _activeSheet.value = sheet
        if (sheet != ActiveSheet.NONE) {
            _isOmniboxFocused.value = false
        }
    }

    fun openFindInPage() {
        _activeSheet.value = ActiveSheet.NONE
        _isFindInPageVisible.value = true
        _findInPageQuery.value = ""
    }

    fun closeFindInPage() {
        val active = uiState.value.activeTab
        _isFindInPageVisible.value = false
        _findInPageQuery.value = ""
        _webCommands.tryEmit(WebCommand.ClearFind(active.id))
    }

    fun updateFindQuery(query: String) {
        _findInPageQuery.value = query
        val active = uiState.value.activeTab
        _webCommands.tryEmit(WebCommand.FindInPage(active.id, query))
    }

    fun findNext(forward: Boolean) {
        val active = uiState.value.activeTab
        _webCommands.tryEmit(WebCommand.FindNext(active.id, forward))
    }

    fun onPageStarted(tabId: String, url: String, canGoBack: Boolean, canGoForward: Boolean) {
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = url,
                        isLoading = true,
                        progress = 15,
                        canGoBack = canGoBack,
                        canGoForward = canGoForward,
                        blockedCount = 0,
                        blockedEntries = emptyList(),
                        securityState = UrlUtils.securityStateFor(url),
                        lastUpdated = System.currentTimeMillis(),
                    )
                } else {
                    tab
                }
            }
        }
        if (tabId == _activeTabId.value && !_isOmniboxFocused.value) {
            _omniboxQuery.value = url
        }
    }

    fun onPageProgress(tabId: String, progress: Int) {
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        progress = progress,
                        isLoading = progress < 100,
                    )
                } else {
                    tab
                }
            }
        }
    }

    fun onPageTitle(tabId: String, title: String) {
        if (title.isBlank()) return
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId && tab.url != NETCOM_HOME_URL) {
                    tab.copy(title = title)
                } else {
                    tab
                }
            }
        }
    }

    fun onPageFinished(tabId: String, url: String, title: String, canGoBack: Boolean, canGoForward: Boolean) {
        val targetTab = _tabs.value.firstOrNull { it.id == tabId }
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId && tab.url != NETCOM_HOME_URL) {
                    tab.copy(
                        url = url,
                        title = title.ifBlank { UrlUtils.formatDisplayHost(url) },
                        isLoading = false,
                        progress = 100,
                        canGoBack = canGoBack,
                        canGoForward = canGoForward,
                        securityState = UrlUtils.securityStateFor(url),
                        lastUpdated = System.currentTimeMillis(),
                    )
                } else {
                    tab
                }
            }
        }
        if (tabId == _activeTabId.value && !_isOmniboxFocused.value && targetTab?.url != NETCOM_HOME_URL) {
            _omniboxQuery.value = url
        }
        if (targetTab != null && !targetTab.isIncognito && url.startsWith("http")) {
            viewModelScope.launch {
                repository.recordHistory(
                    title = title.ifBlank { UrlUtils.formatDisplayHost(url) },
                    url = url,
                )
            }
        }
    }

    fun onNavigationStateChanged(tabId: String, canGoBack: Boolean, canGoForward: Boolean) {
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(canGoBack = canGoBack, canGoForward = canGoForward)
                } else {
                    tab
                }
            }
        }
    }

    fun onRequestBlocked(tabId: String, host: String, category: BlockCategory) {
        _sessionBlockedCount.update { it + 1 }
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    val existing = tab.blockedEntries.toMutableList()
                    val index = existing.indexOfFirst { it.host == host && it.category == category }
                    if (index >= 0) {
                        val current = existing[index]
                        existing[index] = current.copy(count = current.count + 1)
                    } else {
                        existing.add(0, BlockedEntry(host = host, category = category, count = 1))
                    }
                    tab.copy(
                        blockedCount = tab.blockedCount + 1,
                        blockedEntries = existing.take(60),
                    )
                } else {
                    tab
                }
            }
        }
        viewModelScope.launch {
            repository.incrementBlockedCounter(1L)
        }
    }

    fun toggleBookmarkForActiveTab() {
        val active = uiState.value.activeTab
        if (active.url == NETCOM_HOME_URL) return
        val existing = uiState.value.bookmarks.any { it.url == active.url }
        viewModelScope.launch {
            if (existing) {
                repository.removeBookmarkByUrl(active.url)
                showStatus("Bookmark removed")
            } else {
                repository.addBookmark(active.title, active.url)
                showStatus("Bookmarked ${UrlUtils.formatDisplayHost(active.url)}")
            }
        }
    }

    fun removeBookmark(id: Long) {
        viewModelScope.launch { repository.removeBookmarkById(id) }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistoryItem(id) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            showStatus("Browsing history cleared")
        }
    }

    fun clearAllBrowsingData() {
        viewModelScope.launch {
            repository.clearHistory()
            _webCommands.tryEmit(WebCommand.ClearAllBrowsingData)
            _activeSheet.value = ActiveSheet.NONE
            showStatus("History, cache & cookies cleared")
        }
    }

    fun toggleSiteShieldWhitelist(host: String) {
        val cleanHost = host.lowercase().removePrefix("www.")
        if (cleanHost.isBlank() || cleanHost == "netcom") return
        val isWhitelisted = uiState.value.customFilters.any { it.domain == cleanHost && it.isWhitelist }
        viewModelScope.launch {
            if (isWhitelisted) {
                repository.removeCustomFilterByDomain(cleanHost)
                showStatus("Shield re-enabled for $cleanHost")
            } else {
                repository.addCustomFilter(cleanHost, isWhitelist = true)
                showStatus("Shield paused for $cleanHost")
            }
            val active = uiState.value.activeTab
            if (active.url != NETCOM_HOME_URL) {
                _webCommands.tryEmit(WebCommand.Reload(active.id))
            }
        }
    }

    fun addCustomRule(domain: String, isWhitelist: Boolean) {
        viewModelScope.launch {
            repository.addCustomFilter(domain, isWhitelist)
            showStatus(if (isWhitelist) "Allowed $domain" else "Blocked $domain")
        }
    }

    fun removeCustomRule(id: Long) {
        viewModelScope.launch { repository.removeCustomFilter(id) }
    }

    fun setSearchEngine(engine: SearchEngine) {
        viewModelScope.launch { repository.setSearchEngine(engine) }
    }

    fun setAdBlockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAdBlockEnabled(enabled)
            val active = uiState.value.activeTab
            if (active.url != NETCOM_HOME_URL) {
                _webCommands.tryEmit(WebCommand.Reload(active.id))
            }
        }
    }

    fun setStrictTrackerBlock(enabled: Boolean) {
        viewModelScope.launch { repository.setStrictTrackerBlock(enabled) }
    }

    fun setBlockThirdPartyCookies(enabled: Boolean) {
        viewModelScope.launch { repository.setBlockThirdPartyCookies(enabled) }
    }

    fun setHttpsUpgradeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHttpsUpgradeEnabled(enabled) }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkModeEnabled(enabled) }
    }

    fun setTheme(theme: BrowserTheme) {
        viewModelScope.launch {
            repository.setTheme(theme)
            showStatus("Theme set to ${theme.displayName}")
        }
    }

    fun setHomePageUrl(rawInput: String): Boolean {
        val normalized = UrlUtils.normalizeHomePageUrl(
            rawInput = rawInput,
            upgradeHttps = uiState.value.settings.httpsUpgradeEnabled,
        )
        if (normalized == null) {
            showStatus("Enter a valid URL (e.g. wikipedia.org)")
            return false
        }
        viewModelScope.launch {
            repository.setHomePageUrl(normalized)
            val label = if (normalized == NETCOM_HOME_URL) {
                "NetCom Start Page"
            } else {
                UrlUtils.formatDisplayHost(normalized)
            }
            showStatus("Home page set to $label")
        }
        return true
    }

    fun setCurrentPageAsHomePage() {
        val active = uiState.value.activeTab
        if (active.url == NETCOM_HOME_URL) {
            setHomePageUrl(NETCOM_HOME_URL)
        } else {
            setHomePageUrl(active.url)
        }
    }

    fun resetHomePageToDefault() {
        setHomePageUrl(NETCOM_HOME_URL)
    }

    fun showStatus(message: String) {
        _statusBannerMessage.value = message
    }

    fun dismissStatus() {
        _statusBannerMessage.value = null
    }
}
