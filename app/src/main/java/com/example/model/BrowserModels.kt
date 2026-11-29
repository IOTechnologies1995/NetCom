package com.example.model

import android.net.Uri
import java.util.UUID

const val NETCOM_HOME_URL = "netcom://home"

enum class BrowserTheme(
    val displayName: String,
    val subtitle: String,
    val tagline: String,
) {
    CYBER(
        displayName = "Cyber",
        subtitle = "Cyan & obsidian HUD",
        tagline = "CHROMIUM SHIELD ENGINE",
    ),
    FRUTIGER_AERO(
        displayName = "Frutiger Aero",
        subtitle = "Glossy glass & sky aura",
        tagline = "AERO GLASS ENGINE",
    ),
    RETRO(
        displayName = "Retro",
        subtitle = "CRT phosphor & grid",
        tagline = "NETCOM // CRT-OS 98",
    ),
    MINIMALISM(
        displayName = "Minimalism",
        subtitle = "Monochrome clarity",
        tagline = "ESSENTIAL BROWSER",
    ),
    ELEGANCE(
        displayName = "Elegance",
        subtitle = "Champagne gold & velvet",
        tagline = "ATELIER EDITION",
    );

    companion object {
        fun fromName(name: String?): BrowserTheme =
            entries.firstOrNull { it.name == name } ?: CYBER
    }
}

enum class SearchEngine(
    val displayName: String,
    val baseSearchUrl: String,
    val shortCode: String,
) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=", "DDG"),
    GOOGLE("Google", "https://www.google.com/search?q=", "GGL"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=", "BRV"),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?query=", "STP");

    fun buildQueryUrl(query: String): String = "$baseSearchUrl${Uri.encode(query)}"

    companion object {
        fun fromName(name: String?): SearchEngine =
            entries.firstOrNull { it.name == name } ?: DUCKDUCKGO
    }
}

enum class SecurityState {
    INTERNAL_HOME,
    SECURE_HTTPS,
    INSECURE_HTTP,
}

enum class BlockCategory(val label: String) {
    AD_NETWORK("Ad Network"),
    TRACKER("Tracker"),
    MALVERTISING("Threat / Popup"),
    CUSTOM("Custom Rule"),
}

data class BlockedEntry(
    val host: String,
    val category: BlockCategory,
    val count: Int = 1,
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val url: String = NETCOM_HOME_URL,
    val title: String = "New Tab",
    val isIncognito: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isDesktopMode: Boolean = false,
    val blockedCount: Int = 0,
    val blockedEntries: List<BlockedEntry> = emptyList(),
    val securityState: SecurityState = SecurityState.INTERNAL_HOME,
    val lastUpdated: Long = System.currentTimeMillis(),
)

data class SpeedDialItem(
    val title: String,
    val url: String,
    val badge: String,
)

val DefaultSpeedDialItems = listOf(
    SpeedDialItem("DuckDuckGo", "https://duckduckgo.com", "DDG"),
    SpeedDialItem("Wikipedia", "https://en.wikipedia.org", "WIKI"),
    SpeedDialItem("GitHub", "https://github.com", "GIT"),
    SpeedDialItem("Hacker News", "https://news.ycombinator.com", "HN"),
    SpeedDialItem("MDN Docs", "https://developer.mozilla.org", "MDN"),
    SpeedDialItem("Reuters", "https://www.reuters.com", "NEWS"),
    SpeedDialItem("Archive.org", "https://archive.org", "ARC"),
    SpeedDialItem("EFF", "https://www.eff.org", "EFF"),
)

object UrlUtils {
    private val domainRegex = Regex(
        "^(localhost|([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,})(:\\d{1,5})?(/.*)?$"
    )
    private val ipv4Regex = Regex(
        "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)(:\\d{1,5})?(/.*)?$"
    )

    fun isLikelyUrl(rawInput: String): Boolean {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || trimmed.contains(" ")) return false
        if (trimmed.equals(NETCOM_HOME_URL, ignoreCase = true)) return true
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return true
        }
        return domainRegex.matches(trimmed) || ipv4Regex.matches(trimmed)
    }

    fun normalizeToLoadUrl(
        rawInput: String,
        searchEngine: SearchEngine,
        upgradeHttps: Boolean,
    ): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || trimmed.equals(NETCOM_HOME_URL, ignoreCase = true)) {
            return NETCOM_HOME_URL
        }
        return if (isLikelyUrl(trimmed)) {
            when {
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
                trimmed.startsWith("http://", ignoreCase = true) -> {
                    val host = extractHost(trimmed)
                    if (upgradeHttps && host != "localhost" && !ipv4Regex.matches(host)) {
                        "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
                    } else {
                        trimmed
                    }
                }
                trimmed.startsWith("localhost", ignoreCase = true) || ipv4Regex.matches(trimmed) -> {
                    "http://$trimmed"
                }
                else -> "https://$trimmed"
            }
        } else {
            searchEngine.buildQueryUrl(trimmed)
        }
    }

    fun normalizeHomePageUrl(rawInput: String, upgradeHttps: Boolean): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || trimmed.equals(NETCOM_HOME_URL, ignoreCase = true)) {
            return NETCOM_HOME_URL
        }
        if (!isLikelyUrl(trimmed)) return null
        return normalizeToLoadUrl(
            rawInput = trimmed,
            searchEngine = SearchEngine.DUCKDUCKGO,
            upgradeHttps = upgradeHttps,
        )
    }

    fun extractHost(url: String): String {
        if (url == NETCOM_HOME_URL) return "netcom"
        return try {
            Uri.parse(url).host?.lowercase()?.removePrefix("www.") ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    fun formatDisplayHost(url: String): String {
        if (url == NETCOM_HOME_URL) return "netcom://home"
        val host = try {
            Uri.parse(url).host?.removePrefix("www.")
        } catch (_: Exception) {
            null
        }
        return host?.takeIf { it.isNotBlank() } ?: url
    }

    fun securityStateFor(url: String): SecurityState = when {
        url == NETCOM_HOME_URL -> SecurityState.INTERNAL_HOME
        url.startsWith("https://", ignoreCase = true) -> SecurityState.SECURE_HTTPS
        else -> SecurityState.INSECURE_HTTP
    }
}
