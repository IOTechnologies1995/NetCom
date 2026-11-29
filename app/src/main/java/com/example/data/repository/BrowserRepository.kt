package com.example.data.repository

import com.example.data.local.BookmarkEntity
import com.example.data.local.BrowserDao
import com.example.data.local.CustomFilterEntity
import com.example.data.local.HistoryEntity
import com.example.data.preferences.BrowserSettings
import com.example.data.preferences.SettingsRepository
import com.example.model.BrowserTheme
import com.example.model.SearchEngine
import kotlinx.coroutines.flow.Flow

class BrowserRepository(
    private val dao: BrowserDao,
    private val settingsRepo: SettingsRepository,
) {
    val settings: Flow<BrowserSettings> = settingsRepo.settings
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val history: Flow<List<HistoryEntity>> = dao.observeHistory()
    val customFilters: Flow<List<CustomFilterEntity>> = dao.observeCustomFilters()

    suspend fun addBookmark(title: String, url: String) {
        dao.insertBookmark(BookmarkEntity(title = title.ifBlank { url }, url = url))
    }

    suspend fun removeBookmarkByUrl(url: String) {
        dao.deleteBookmarkByUrl(url)
    }

    suspend fun removeBookmarkById(id: Long) {
        dao.deleteBookmarkById(id)
    }

    suspend fun recordHistory(title: String, url: String) {
        dao.insertHistory(HistoryEntity(title = title.ifBlank { url }, url = url))
    }

    suspend fun deleteHistoryItem(id: Long) {
        dao.deleteHistoryById(id)
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }

    suspend fun addCustomFilter(domain: String, isWhitelist: Boolean) {
        val cleaned = domain.lowercase().trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
        if (cleaned.isNotBlank()) {
            dao.insertCustomFilter(CustomFilterEntity(domain = cleaned, isWhitelist = isWhitelist))
        }
    }

    suspend fun removeCustomFilter(id: Long) {
        dao.deleteCustomFilterById(id)
    }

    suspend fun removeCustomFilterByDomain(domain: String) {
        dao.deleteCustomFilterByDomain(domain)
    }

    suspend fun setSearchEngine(engine: SearchEngine) = settingsRepo.setSearchEngine(engine)
    suspend fun setAdBlockEnabled(enabled: Boolean) = settingsRepo.setAdBlockEnabled(enabled)
    suspend fun setStrictTrackerBlock(enabled: Boolean) = settingsRepo.setStrictTrackerBlock(enabled)
    suspend fun setBlockThirdPartyCookies(enabled: Boolean) = settingsRepo.setBlockThirdPartyCookies(enabled)
    suspend fun setHttpsUpgradeEnabled(enabled: Boolean) = settingsRepo.setHttpsUpgradeEnabled(enabled)
    suspend fun setDarkModeEnabled(enabled: Boolean) = settingsRepo.setDarkModeEnabled(enabled)
    suspend fun setTheme(theme: BrowserTheme) = settingsRepo.setTheme(theme)
    suspend fun setHomePageUrl(url: String) = settingsRepo.setHomePageUrl(url)
    suspend fun incrementBlockedCounter(delta: Long = 1L) = settingsRepo.incrementBlockedCounter(delta)
}
