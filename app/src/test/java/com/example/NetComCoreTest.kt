package com.example

import com.example.adblock.AdBlockerEngine
import com.example.model.BlockCategory
import com.example.model.NETCOM_HOME_URL
import com.example.model.SearchEngine
import com.example.model.UrlUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NetComCoreTest {

    @Test
    fun `ad blocker blocks known ad networks and trackers on subresources`() {
        val engine = AdBlockerEngine()

        val adDecision = engine.evaluate(
            requestUrl = "https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js",
            pageHost = "example.com",
            isMainFrame = false,
            adBlockEnabled = true,
            strictTrackers = true,
        )
        assertTrue(adDecision.isBlocked)
        assertEquals(BlockCategory.AD_NETWORK, adDecision.category)

        val trackerDecision = engine.evaluate(
            requestUrl = "https://www.google-analytics.com/analytics.js",
            pageHost = "example.com",
            isMainFrame = false,
            adBlockEnabled = true,
            strictTrackers = true,
        )
        assertTrue(trackerDecision.isBlocked)
        assertEquals(BlockCategory.TRACKER, trackerDecision.category)
    }

    @Test
    fun `ad blocker respects whitelisted pages and custom rules`() {
        val engine = AdBlockerEngine()
        engine.updateCustomRules(
            blocked = setOf("ads.customsite.net"),
            whitelisted = setOf("trusted.org"),
        )

        val whitelistedDecision = engine.evaluate(
            requestUrl = "https://doubleclick.net/pixel.gif",
            pageHost = "www.trusted.org",
            isMainFrame = false,
            adBlockEnabled = true,
            strictTrackers = true,
        )
        assertFalse(whitelistedDecision.isBlocked)

        val customBlockDecision = engine.evaluate(
            requestUrl = "https://sub.ads.customsite.net/script.js",
            pageHost = "example.com",
            isMainFrame = false,
            adBlockEnabled = true,
            strictTrackers = true,
        )
        assertTrue(customBlockDecision.isBlocked)
        assertEquals(BlockCategory.CUSTOM, customBlockDecision.category)
    }

    @Test
    fun `url utils distinguishes domains from search queries and upgrades https`() {
        assertTrue(UrlUtils.isLikelyUrl("github.com/android"))
        assertFalse(UrlUtils.isLikelyUrl("how to build a chromium browser"))

        val direct = UrlUtils.normalizeToLoadUrl(
            rawInput = "http://example.org/docs",
            searchEngine = SearchEngine.DUCKDUCKGO,
            upgradeHttps = true,
        )
        assertEquals("https://example.org/docs", direct)

        val search = UrlUtils.normalizeToLoadUrl(
            rawInput = "kotlin compose",
            searchEngine = SearchEngine.BRAVE,
            upgradeHttps = true,
        )
        assertEquals("https://search.brave.com/search?q=kotlin%20compose", search)

        val home = UrlUtils.normalizeToLoadUrl(
            rawInput = "",
            searchEngine = SearchEngine.DUCKDUCKGO,
            upgradeHttps = true,
        )
        assertEquals(NETCOM_HOME_URL, home)
    }

    @Test
    fun `browser theme parses all five themes and defaults to cyber`() {
        assertEquals(
            listOf("Cyber", "Frutiger Aero", "Retro", "Minimalism", "Elegance"),
            com.example.model.BrowserTheme.entries.map { it.displayName },
        )
        assertEquals(
            com.example.model.BrowserTheme.FRUTIGER_AERO,
            com.example.model.BrowserTheme.fromName("FRUTIGER_AERO"),
        )
        assertEquals(
            com.example.model.BrowserTheme.ELEGANCE,
            com.example.model.BrowserTheme.fromName("ELEGANCE"),
        )
        assertEquals(
            com.example.model.BrowserTheme.CYBER,
            com.example.model.BrowserTheme.fromName("UNKNOWN_VALUE"),
        )
    }

    @Test
    fun `normalizeHomePageUrl handles default, valid domains, and rejects plain search text`() {
        assertEquals(
            NETCOM_HOME_URL,
            UrlUtils.normalizeHomePageUrl("", upgradeHttps = true),
        )
        assertEquals(
            NETCOM_HOME_URL,
            UrlUtils.normalizeHomePageUrl(NETCOM_HOME_URL, upgradeHttps = true),
        )
        assertEquals(
            "https://en.wikipedia.org",
            UrlUtils.normalizeHomePageUrl("en.wikipedia.org", upgradeHttps = true),
        )
        assertEquals(
            "https://example.com/start",
            UrlUtils.normalizeHomePageUrl("http://example.com/start", upgradeHttps = true),
        )
        assertEquals(
            null,
            UrlUtils.normalizeHomePageUrl("not a valid url", upgradeHttps = true),
        )
    }
}
