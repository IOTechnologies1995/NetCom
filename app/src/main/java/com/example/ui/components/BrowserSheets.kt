package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.local.CustomFilterEntity
import com.example.data.local.HistoryEntity
import com.example.data.preferences.BrowserSettings
import com.example.model.BrowserTab
import com.example.model.BrowserTheme
import com.example.model.NETCOM_HOME_URL
import com.example.model.SearchEngine
import com.example.model.UrlUtils
import com.example.ui.theme.NetAlertRed
import com.example.ui.theme.NetSecureGreen
import com.example.ui.theme.extrasForTheme
import com.example.ui.theme.previewPaletteForTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabSwitcherSheet(
    tabs: List<BrowserTab>,
    activeTabId: String,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: (incognito: Boolean) -> Unit,
    onPurgeIncognito: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activeIsIncognito = tabs.firstOrNull { it.id == activeTabId }?.isIncognito ?: false
    var showIncognitoList by remember(activeIsIncognito) { mutableStateOf(activeIsIncognito) }

    val visibleTabs = tabs.filter { it.isIncognito == showIncognitoList }
    val standardCount = tabs.count { !it.isIncognito }
    val incognitoCount = tabs.count { it.isIncognito }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModeFilterChip(
                    label = "Standard ($standardCount)",
                    selected = !showIncognitoList,
                    icon = Icons.Filled.Public,
                    onClick = { showIncognitoList = false },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tabs_filter_standard"),
                )
                ModeFilterChip(
                    label = "Incognito ($incognitoCount)",
                    selected = showIncognitoList,
                    icon = Icons.Filled.VisibilityOff,
                    onClick = { showIncognitoList = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tabs_filter_incognito"),
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (visibleTabs.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (showIncognitoList) Icons.Filled.VisibilityOff else Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp),
                                )
                                Text(
                                    text = if (showIncognitoList) "No active incognito tabs" else "No standard tabs open",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                } else {
                    items(visibleTabs, key = { it.id }) { tab ->
                        val isActive = tab.id == activeTabId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectTab(tab.id) }
                                .testTag("tab_item_${tab.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = if (tab.isIncognito) Icons.Filled.VisibilityOff else Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tab.title.ifBlank { "New Tab" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = UrlUtils.formatDisplayHost(tab.url),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (tab.blockedCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = "${tab.blockedCount} blocked",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onCloseTab(tab.id) },
                                    modifier = Modifier.testTag("close_tab_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Close tab",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { onNewTab(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_tab_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.new_tab))
                }
                OutlinedButton(
                    onClick = { onNewTab(true) },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("new_incognito_tab_button"),
                ) {
                    Icon(Icons.Filled.VisibilityOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.new_incognito_tab))
                }
            }

            if (incognitoCount > 0) {
                OutlinedButton(
                    onClick = onPurgeIncognito,
                    border = BorderStroke(1.dp, NetAlertRed.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NetAlertRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("burn_incognito_button"),
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.burn_incognito))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdBlockShieldSheet(
    activeTab: BrowserTab,
    settings: BrowserSettings,
    customFilters: List<CustomFilterEntity>,
    onToggleAdBlock: (Boolean) -> Unit,
    onToggleStrictTrackers: (Boolean) -> Unit,
    onToggleThirdPartyCookies: (Boolean) -> Unit,
    onToggleHttpsUpgrade: (Boolean) -> Unit,
    onToggleSiteWhitelist: (String) -> Unit,
    onAddCustomRule: (domain: String, isWhitelist: Boolean) -> Unit,
    onRemoveCustomRule: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentHost = UrlUtils.extractHost(activeTab.url)
    val isCurrentSitePage = activeTab.url != NETCOM_HOME_URL && currentHost.isNotBlank()
    val isSiteWhitelisted = customFilters.any { it.domain == currentHost && it.isWhitelist }
    var customDomainInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Shield Status Hero
            val shieldEffective = settings.adBlockEnabled && !isSiteWhitelisted
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (shieldEffective) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (shieldEffective) Icons.Filled.Shield else Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = if (shieldEffective) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (shieldEffective) stringResource(R.string.shield_active) else stringResource(R.string.shield_paused),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (shieldEffective) NetSecureGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${activeTab.blockedCount} blocked on tab • ${settings.totalAdsBlocked} lifetime",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (isCurrentSitePage) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Site Shield ($currentHost)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isSiteWhitelisted) "Paused for this domain" else "Filtering ads & trackers",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = !isSiteWhitelisted,
                            onCheckedChange = { onToggleSiteWhitelist(currentHost) },
                            colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier.testTag("shield_site_toggle"),
                        )
                    }
                }
            }

            ShieldSwitchRow(
                title = "Built-In Ad Blocker",
                subtitle = "Intercepts ad networks & cosmetic banners",
                checked = settings.adBlockEnabled,
                onCheckedChange = onToggleAdBlock,
                tag = "shield_global_toggle",
            )
            ShieldSwitchRow(
                title = "Strict Tracker & Telemetry Defense",
                subtitle = "Blocks analytics pixels & fingerprinting scripts",
                checked = settings.strictTrackerBlock,
                onCheckedChange = onToggleStrictTrackers,
                tag = "shield_trackers_toggle",
            )
            ShieldSwitchRow(
                title = "Block 3rd-Party Cookies",
                subtitle = "Isolates cross-site session tracking",
                checked = settings.blockThirdPartyCookies,
                onCheckedChange = onToggleThirdPartyCookies,
                tag = "shield_cookies_toggle",
            )
            ShieldSwitchRow(
                title = "Auto-Upgrade to HTTPS",
                subtitle = "Enforces encrypted connections where available",
                checked = settings.httpsUpgradeEnabled,
                onCheckedChange = onToggleHttpsUpgrade,
                tag = "shield_https_toggle",
            )

            // Live Blocked Log for Current Tab
            if (activeTab.blockedEntries.isNotEmpty()) {
                Text(
                    text = "BLOCKED ON THIS PAGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activeTab.blockedEntries.take(8).forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.host,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = entry.category.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "×${entry.count}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            // Custom Filter Rules
            Text(
                text = "CUSTOM DOMAIN RULES",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = customDomainInput,
                    onValueChange = { customDomainInput = it },
                    placeholder = { Text("domain.com") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_filter_input"),
                )
                Button(
                    onClick = {
                        if (customDomainInput.isNotBlank()) {
                            onAddCustomRule(customDomainInput, false)
                            customDomainInput = ""
                        }
                    },
                    modifier = Modifier.testTag("custom_filter_block_button"),
                ) {
                    Text("Block")
                }
            }

            customFilters.forEach { rule ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.domain,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (rule.isWhitelist) "ALLOWLISTED" else "CUSTOM BLOCK",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (rule.isWhitelist) NetSecureGreen else MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(onClick = { onRemoveCustomRule(rule.id) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete rule",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarySheet(
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    onNavigateUrl: (String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onDeleteHistory: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var filterQuery by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ModeFilterChip(
                    label = "${stringResource(R.string.bookmarks)} (${bookmarks.size})",
                    selected = selectedTab == 0,
                    icon = Icons.Filled.Bookmark,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("library_tab_bookmarks"),
                )
                ModeFilterChip(
                    label = "${stringResource(R.string.history)} (${history.size})",
                    selected = selectedTab == 1,
                    icon = Icons.Filled.History,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("library_tab_history"),
                )
            }

            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = { Text("Filter ${if (selectedTab == 0) "bookmarks" else "history"}…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (selectedTab == 1 && history.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearHistory,
                    border = BorderStroke(1.dp, NetAlertRed.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NetAlertRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_history_button"),
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Clear All History")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (selectedTab == 0) {
                    val filtered = bookmarks.filter {
                        filterQuery.isBlank() ||
                            it.title.contains(filterQuery, true) ||
                            it.url.contains(filterQuery, true)
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyLibraryCard("No saved bookmarks yet. Tap Bookmark in the menu on any page.")
                        }
                    } else {
                        items(filtered, key = { "bm_${it.id}" }) { bm ->
                            LibraryRow(
                                title = bm.title,
                                url = bm.url,
                                onOpen = { onNavigateUrl(bm.url) },
                                onDelete = { onDeleteBookmark(bm.id) },
                            )
                        }
                    }
                } else {
                    val filtered = history.filter {
                        filterQuery.isBlank() ||
                            it.title.contains(filterQuery, true) ||
                            it.url.contains(filterQuery, true)
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyLibraryCard("Browsing history is empty. Incognito sessions are never logged.")
                        }
                    } else {
                        items(filtered, key = { "h_${it.id}" }) { entry ->
                            LibraryRow(
                                title = entry.title,
                                url = entry.url,
                                onOpen = { onNavigateUrl(entry.url) },
                                onDelete = { onDeleteHistory(entry.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuAndSettingsSheet(
    activeTab: BrowserTab,
    isBookmarked: Boolean,
    settings: BrowserSettings,
    onNewTab: (Boolean) -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenShield: () -> Unit,
    onOpenFindInPage: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onSharePage: () -> Unit,
    onOpenStartPage: () -> Unit,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onSelectTheme: (BrowserTheme) -> Unit,
    onSaveHomePage: (String) -> Boolean,
    onUseCurrentPageAsHome: () -> Unit,
    onResetHomePage: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onClearAllData: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isWebPage = activeTab.url != NETCOM_HOME_URL
    var homePageInput by remember(settings.homePageUrl) {
        mutableStateOf(
            if (settings.homePageUrl == NETCOM_HOME_URL) "" else settings.homePageUrl,
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "NETCOM COMMANDS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MenuActionTile(
                    icon = Icons.Filled.Add,
                    label = stringResource(R.string.new_tab),
                    onClick = { onNewTab(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_new_tab"),
                )
                MenuActionTile(
                    icon = Icons.Filled.VisibilityOff,
                    label = stringResource(R.string.new_incognito_tab),
                    onClick = { onNewTab(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_new_incognito"),
                )
                MenuActionTile(
                    icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    label = if (isBookmarked) "Saved" else "Bookmark",
                    enabled = isWebPage,
                    onClick = {
                        onToggleBookmark()
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_bookmark"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MenuActionTile(
                    icon = Icons.Filled.History,
                    label = "Library",
                    onClick = onOpenLibrary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_library"),
                )
                MenuActionTile(
                    icon = Icons.Filled.Shield,
                    label = "Shield",
                    onClick = onOpenShield,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_shield"),
                )
                MenuActionTile(
                    icon = Icons.Filled.FindInPage,
                    label = stringResource(R.string.find_in_page),
                    enabled = isWebPage,
                    onClick = onOpenFindInPage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_find_in_page"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MenuActionTile(
                    icon = Icons.Filled.DesktopWindows,
                    label = if (activeTab.isDesktopMode) "Mobile Site" else stringResource(R.string.desktop_site),
                    enabled = isWebPage,
                    highlighted = activeTab.isDesktopMode,
                    onClick = onToggleDesktopMode,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_desktop_site"),
                )
                MenuActionTile(
                    icon = Icons.Filled.Share,
                    label = stringResource(R.string.share_page),
                    enabled = isWebPage,
                    onClick = {
                        onSharePage()
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_share"),
                )
                MenuActionTile(
                    icon = Icons.Filled.Home,
                    label = stringResource(R.string.home_page_reset_default),
                    highlighted = !isWebPage,
                    onClick = onOpenStartPage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("menu_start_page"),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.theme_section_title).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrowserTheme.entries.forEach { theme ->
                    ThemePreviewCard(
                        theme = theme,
                        darkMode = settings.darkModeEnabled,
                        selected = settings.theme == theme,
                        onClick = { onSelectTheme(theme) },
                    )
                }
            }

            ShieldSwitchRow(
                title = "Dark Mode",
                subtitle = "Toggle dark & light palette for ${settings.theme.displayName}",
                checked = settings.darkModeEnabled,
                onCheckedChange = onToggleDarkMode,
                tag = "settings_dark_mode_toggle",
                leadingIcon = Icons.Filled.DarkMode,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.home_page_section_title).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val currentHomeLabel = if (settings.homePageUrl == NETCOM_HOME_URL) {
                        stringResource(R.string.home_page_default_label)
                    } else {
                        settings.homePageUrl
                    }
                    Text(
                        text = "Current: $currentHomeLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("home_page_current_label"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = homePageInput,
                            onValueChange = { homePageInput = it },
                            placeholder = { Text("https://example.com") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_page_url_input"),
                        )
                        Button(
                            onClick = { onSaveHomePage(homePageInput) },
                            modifier = Modifier.testTag("home_page_save_button"),
                        ) {
                            Text(stringResource(R.string.home_page_save))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                onResetHomePage()
                                homePageInput = ""
                            },
                            border = BorderStroke(
                                1.dp,
                                if (settings.homePageUrl == NETCOM_HOME_URL) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_page_reset_button"),
                        ) {
                            Text(stringResource(R.string.home_page_reset_default))
                        }
                        OutlinedButton(
                            onClick = {
                                onUseCurrentPageAsHome()
                                if (isWebPage) {
                                    homePageInput = activeTab.url
                                }
                            },
                            enabled = isWebPage,
                            border = BorderStroke(
                                1.dp,
                                if (isWebPage) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_page_use_current_button"),
                        ) {
                            Text(stringResource(R.string.home_page_use_current))
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "BROWSER PREFERENCES",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                text = "Default Search Engine",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SearchEngine.entries.forEach { engine ->
                    val selected = engine == settings.searchEngine
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectSearchEngine(engine) },
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = engine.shortCode,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onClearAllData,
                border = BorderStroke(1.dp, NetAlertRed.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NetAlertRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_clear_data_button"),
            ) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.clear_browsing_data))
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    theme: BrowserTheme,
    darkMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = previewPaletteForTheme(theme, darkMode)
    val previewExtras = extrasForTheme(theme, darkMode)
    val cardShape = RoundedCornerShape(previewExtras.cardCornerRadius.coerceIn(4.dp, 20.dp))

    Surface(
        shape = cardShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .width(136.dp)
            .clip(cardShape)
            .clickable(onClick = onClick)
            .testTag("theme_option_${theme.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Mini Swatch Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape((previewExtras.pillCornerRadius / 1.5f).coerceIn(2.dp, 14.dp)))
                    .background(palette.background)
                    .border(
                        width = 1.dp,
                        color = palette.accent.copy(alpha = 0.45f),
                        shape = RoundedCornerShape((previewExtras.pillCornerRadius / 1.5f).coerceIn(2.dp, 14.dp)),
                    )
                    .padding(7.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(if (theme == BrowserTheme.RETRO) RoundedCornerShape(2.dp) else CircleShape)
                                .background(palette.accent),
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(if (theme == BrowserTheme.RETRO) RoundedCornerShape(2.dp) else CircleShape)
                                .background(palette.secondary),
                        )
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(palette.accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected theme",
                                tint = palette.background,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.75f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(palette.surface),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = theme.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = theme.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ModeFilterChip(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ShieldSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
    leadingIcon: ImageVector? = null,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(tag),
            )
        }
    }
}

@Composable
private fun LibraryRow(
    title: String,
    url: String,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = url,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Remove item",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyLibraryCard(message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp),
        )
    }
}

@Composable
private fun MenuActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    highlighted: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = when {
                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    highlighted -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
