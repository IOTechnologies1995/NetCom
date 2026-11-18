package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SearchEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.netComDataStore: DataStore<Preferences> by preferencesDataStore(name = "netcom_prefs")

data class BrowserSettings(
    val searchEngine: SearchEngine = SearchEngine.DUCKDUCKGO,
    val adBlockEnabled: Boolean = true,
    val strictTrackerBlock: Boolean = true,
    val blockThirdPartyCookies: Boolean = true,
    val httpsUpgradeEnabled: Boolean = true,
    val darkModeEnabled: Boolean = true,
    val totalAdsBlocked: Long = 0L,
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val AD_BLOCK_ENABLED = booleanPreferencesKey("ad_block_enabled")
        val STRICT_TRACKER_BLOCK = booleanPreferencesKey("strict_tracker_block")
        val BLOCK_THIRD_PARTY_COOKIES = booleanPreferencesKey("block_third_party_cookies")
        val HTTPS_UPGRADE_ENABLED = booleanPreferencesKey("https_upgrade_enabled")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val TOTAL_ADS_BLOCKED = longPreferencesKey("total_ads_blocked")
    }

    val settings: Flow<BrowserSettings> = context.netComDataStore.data.map { prefs ->
        BrowserSettings(
            searchEngine = SearchEngine.fromName(prefs[Keys.SEARCH_ENGINE]),
            adBlockEnabled = prefs[Keys.AD_BLOCK_ENABLED] ?: true,
            strictTrackerBlock = prefs[Keys.STRICT_TRACKER_BLOCK] ?: true,
            blockThirdPartyCookies = prefs[Keys.BLOCK_THIRD_PARTY_COOKIES] ?: true,
            httpsUpgradeEnabled = prefs[Keys.HTTPS_UPGRADE_ENABLED] ?: true,
            darkModeEnabled = prefs[Keys.DARK_MODE_ENABLED] ?: true,
            totalAdsBlocked = prefs[Keys.TOTAL_ADS_BLOCKED] ?: 0L,
        )
    }

    suspend fun setSearchEngine(engine: SearchEngine) {
        context.netComDataStore.edit { it[Keys.SEARCH_ENGINE] = engine.name }
    }

    suspend fun setAdBlockEnabled(enabled: Boolean) {
        context.netComDataStore.edit { it[Keys.AD_BLOCK_ENABLED] = enabled }
    }

    suspend fun setStrictTrackerBlock(enabled: Boolean) {
        context.netComDataStore.edit { it[Keys.STRICT_TRACKER_BLOCK] = enabled }
    }

    suspend fun setBlockThirdPartyCookies(enabled: Boolean) {
        context.netComDataStore.edit { it[Keys.BLOCK_THIRD_PARTY_COOKIES] = enabled }
    }

    suspend fun setHttpsUpgradeEnabled(enabled: Boolean) {
        context.netComDataStore.edit { it[Keys.HTTPS_UPGRADE_ENABLED] = enabled }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.netComDataStore.edit { it[Keys.DARK_MODE_ENABLED] = enabled }
    }

    suspend fun incrementBlockedCounter(delta: Long = 1L) {
        if (delta <= 0L) return
        context.netComDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_ADS_BLOCKED] ?: 0L
            prefs[Keys.TOTAL_ADS_BLOCKED] = current + delta
        }
    }
}
