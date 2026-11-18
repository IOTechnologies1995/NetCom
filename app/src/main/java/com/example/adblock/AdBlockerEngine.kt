package com.example.adblock

import android.net.Uri
import com.example.model.BlockCategory
import java.util.concurrent.ConcurrentHashMap

data class BlockDecision(
    val isBlocked: Boolean,
    val category: BlockCategory? = null,
    val matchedRule: String? = null,
)

class AdBlockerEngine {

    private val customBlockedDomains = ConcurrentHashMap.newKeySet<String>()
    private val whitelistedDomains = ConcurrentHashMap.newKeySet<String>()

    fun updateCustomRules(blocked: Set<String>, whitelisted: Set<String>) {
        customBlockedDomains.clear()
        customBlockedDomains.addAll(blocked.map { it.lowercase().trim().removePrefix("www.") })
        whitelistedDomains.clear()
        whitelistedDomains.addAll(whitelisted.map { it.lowercase().trim().removePrefix("www.") })
    }

    fun evaluate(
        requestUrl: String,
        pageHost: String,
        isMainFrame: Boolean,
        adBlockEnabled: Boolean,
        strictTrackers: Boolean,
    ): BlockDecision {
        if (!adBlockEnabled) return BlockDecision(false)

        val normalizedPageHost = pageHost.lowercase().removePrefix("www.")
        if (normalizedPageHost.isNotBlank() && matchesDomainSet(normalizedPageHost, whitelistedDomains)) {
            return BlockDecision(false)
        }

        val parsedUri = try {
            Uri.parse(requestUrl)
        } catch (_: Exception) {
            return BlockDecision(false)
        }

        val scheme = parsedUri.scheme?.lowercase() ?: ""
        if (scheme != "http" && scheme != "https") {
            return BlockDecision(false)
        }

        val requestHost = parsedUri.host?.lowercase()?.removePrefix("www.") ?: return BlockDecision(false)

        // Never block first-party main-frame page loads unless explicitly custom-blocked or threat
        matchesDomainSet(requestHost, customBlockedDomains).takeIf { it }?.let {
            return BlockDecision(true, BlockCategory.CUSTOM, requestHost)
        }

        findMatchedDomain(requestHost, threatAndPopupDomains)?.let { rule ->
            return BlockDecision(true, BlockCategory.MALVERTISING, rule)
        }

        if (isMainFrame) {
            return BlockDecision(false)
        }

        // Allow first-party resources unless path explicitly matches ad-serving endpoints
        val isFirstParty = normalizedPageHost.isNotBlank() &&
            (requestHost == normalizedPageHost || requestHost.endsWith(".$normalizedPageHost"))

        if (!isFirstParty) {
            findMatchedDomain(requestHost, adNetworkDomains)?.let { rule ->
                return BlockDecision(true, BlockCategory.AD_NETWORK, rule)
            }

            if (strictTrackers) {
                findMatchedDomain(requestHost, trackerDomains)?.let { rule ->
                    return BlockDecision(true, BlockCategory.TRACKER, rule)
                }
            }
        }

        // URL path & script signature heuristic for subresources
        val lowerUrl = requestUrl.lowercase()
        for (pattern in adUrlSubstrings) {
            if (lowerUrl.contains(pattern)) {
                return BlockDecision(true, BlockCategory.AD_NETWORK, pattern)
            }
        }

        if (strictTrackers) {
            for (pattern in trackerUrlSubstrings) {
                if (lowerUrl.contains(pattern)) {
                    return BlockDecision(true, BlockCategory.TRACKER, pattern)
                }
            }
        }

        return BlockDecision(false)
    }

    private fun matchesDomainSet(host: String, domainSet: Set<String>): Boolean =
        findMatchedDomain(host, domainSet) != null

    private fun findMatchedDomain(host: String, domainSet: Set<String>): String? {
        if (domainSet.isEmpty() || host.isBlank()) return null
        var candidate = host
        while (candidate.isNotEmpty()) {
            if (domainSet.contains(candidate)) return candidate
            val dotIndex = candidate.indexOf('.')
            if (dotIndex < 0) break
            candidate = candidate.substring(dotIndex + 1)
        }
        return null
    }

    companion object {
        private val adNetworkDomains = hashSetOf(
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "adservice.google.com",
            "pagead2.googlesyndication.com",
            "tpc.googlesyndication.com",
            "partner.googleadservices.com",
            "afs.googlesyndication.com",
            "amazon-adsystem.com",
            "aax.amazon-adsystem.com",
            "adnxs.com",
            "ib.adnxs.com",
            "criteo.com",
            "criteo.net",
            "static.criteo.net",
            "taboola.com",
            "cdn.taboola.com",
            "outbrain.com",
            "widgets.outbrain.com",
            "pubmatic.com",
            "ads.pubmatic.com",
            "rubiconproject.com",
            "fastlane.rubiconproject.com",
            "openx.net",
            "media.net",
            "contextual.media.net",
            "revcontent.com",
            "adroll.com",
            "s.adroll.com",
            "casalemedia.com",
            "indexww.com",
            "bidswitch.net",
            "smartadserver.com",
            "serving-sys.com",
            "yieldmo.com",
            "sharethrough.com",
            "triplelift.com",
            "3lift.com",
            "teads.tv",
            "a.teads.tv",
            "sovrn.com",
            "lijit.com",
            "adform.net",
            "adsrvr.org",
            "krxd.net",
            "turn.com",
            "mathtag.com",
            "rfihub.com",
            "gumgum.com",
            "kargo.com",
            "nativo.com",
            "zemanta.com",
            "mgid.com",
            "buysellads.com",
            "carbonads.com",
            "srv.carbonads.net",
            "flashtalking.com",
            "admob.com",
            "unityads.unity3d.com",
            "applovin.com",
            "vungle.com",
            "inmobi.com",
            "chartboost.com",
            "smaato.net",
            "mopub.com",
            "adcolony.com",
            "tapjoy.com",
            "spotxchange.com",
            "springserve.com",
            "stickyadstv.com",
            "connatix.com",
            "aniview.com",
            "primis.tech",
            "yahoo.com.ads",
            "ads.yahoo.com",
            "adtech.de",
            "advertising.com",
            "atdmt.com",
            "2mdn.net",
            "s0.2mdn.net",
            "moatads.com",
            "doubleverify.com",
            "adsafeprotected.com",
            "iasds01.com",
        )

        private val trackerDomains = hashSetOf(
            "google-analytics.com",
            "ssl.google-analytics.com",
            "www.google-analytics.com",
            "analytics.google.com",
            "googletagmanager.com",
            "googletagservices.com",
            "scorecardresearch.com",
            "sb.scorecardresearch.com",
            "quantserve.com",
            "pixel.quantserve.com",
            "chartbeat.com",
            "static.chartbeat.com",
            "hotjar.com",
            "static.hotjar.com",
            "script.hotjar.com",
            "mixpanel.com",
            "cdn.mxpnl.com",
            "api.mixpanel.com",
            "segment.io",
            "segment.com",
            "cdn.segment.com",
            "api.segment.io",
            "amplitude.com",
            "api.amplitude.com",
            "cdn.amplitude.com",
            "branch.io",
            "app.link",
            "appsflyer.com",
            "adjust.com",
            "app.adjust.com",
            "connect.facebook.net",
            "pixel.facebook.com",
            "analytics.twitter.com",
            "ads-twitter.com",
            "static.ads-twitter.com",
            "analytics.tiktok.com",
            "business-api.tiktok.com",
            "snap.licdn.com",
            "px.ads.linkedin.com",
            "sc-static.net",
            "tr.snapchat.com",
            "ct.pinterest.com",
            "clarity.ms",
            "c.clarity.ms",
            "heapanalytics.com",
            "cdn.heapanalytics.com",
            "fullstory.com",
            "rs.fullstory.com",
            "mouseflow.com",
            "crazyegg.com",
            "optimizely.com",
            "cdn.optimizely.com",
            "demdex.net",
            "omtrdc.net",
            "2o7.net",
            "everesttech.net",
            "bluekai.com",
            "bkrtx.com",
            "exelator.com",
            "rlcdn.com",
            "tapad.com",
            "agkn.com",
            "dotomi.com",
            "crwdcntrl.net",
            "eyeota.net",
            "lotame.com",
            "skimresources.com",
            "viglink.com",
            "narrativ.com",
            "newrelic.com",
            "js-agent.newrelic.com",
            "bam.nr-data.net",
            "browser-intake-datadoghq.com",
            "sentry.io",
            "bugsnag.com",
            "pingdom.net",
            "rum-http-intake.logs.datadoghq.com",
            "pixel.wp.com",
            "stats.wp.com",
        )

        private val threatAndPopupDomains = hashSetOf(
            "popads.net",
            "popcash.net",
            "propellerads.com",
            "propellerpops.com",
            "adcash.com",
            "hilltopads.net",
            "exoclick.com",
            "juicyads.com",
            "trafficjunky.net",
            "clickadu.com",
            "adsterra.com",
            "adsterra.net",
            "coinhive.com",
            "coin-hive.com",
            "cryptoloot.pro",
            "jsecoin.com",
            "minero.cc",
            "webmine.cz",
            "onclickads.net",
            "admaven.com",
            "pushame.com",
            "pushance.com",
            "notifpush.com",
            "revenuehits.com",
            "bidvertiser.com",
            "infolinks.com",
        )

        private val adUrlSubstrings = listOf(
            "/pagead/",
            "/pagead2/",
            "/adserver/",
            "/adservice/",
            "/ads/banner",
            "/ads/header",
            "/ads/footer",
            "/sponsored-ads/",
            "/doubleclick/",
            "gpt.js",
            "pubads_impl",
            "show_ads.js",
            "adsbygoogle.js",
            "prebid.js",
            "prebid.min.js",
            "/ad_iframe",
            "/adsense/",
        )

        private val trackerUrlSubstrings = listOf(
            "fbevents.js",
            "gtm.js",
            "analytics.js",
            "/collect?v=",
            "/g/collect?",
            "/tr?id=",
            "/pixel.gif",
            "/beacon.js",
            "fingerprintjs",
            "fp.min.js",
        )

        const val COSMETIC_AD_HIDE_JS = """
            (function() {
                if (document.getElementById('netcom-shield-cosmetic')) return;
                var style = document.createElement('style');
                style.id = 'netcom-shield-cosmetic';
                style.textContent = [
                    'ins.adsbygoogle',
                    '[id^="div-gpt-ad"]',
                    '[id^="google_ads_iframe"]',
                    '[id^="taboola-"]',
                    '[class*="taboola"]',
                    '[data-ad-slot]',
                    '[data-google-query-id]',
                    'iframe[src*="doubleclick.net"]',
                    'iframe[src*="googlesyndication"]',
                    '.OUTBRAIN',
                    '.ob-widget',
                    '.ad-banner',
                    '.ad-container',
                    '.sponsored-banner'
                ].join(',') + ' { display: none !important; visibility: hidden !important; height: 0 !important; min-height: 0 !important; }';
                (document.head || document.documentElement).appendChild(style);
            })();
        """
    }
}
