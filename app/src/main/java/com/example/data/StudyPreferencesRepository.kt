package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppLanguage
import com.example.model.BookmarkItem
import com.example.model.GradeLevel
import com.example.model.SearchEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.studyDataStore: DataStore<Preferences> by preferencesDataStore(name = "scholar_preferences")

class StudyPreferencesRepository(private val context: Context) {

    private object Keys {
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val GRADE_LEVEL = stringPreferencesKey("grade_level")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val BOOKMARKS_JSON = stringPreferencesKey("bookmarks_json")
        val RECENT_SEARCHES_JSON = stringPreferencesKey("recent_searches_json")
        val EXPLORED_SUBJECTS_JSON = stringPreferencesKey("explored_subjects_json")
    }

    val searchEngine: Flow<SearchEngine> = context.studyDataStore.data.map { prefs ->
        val raw = prefs[Keys.SEARCH_ENGINE]
        SearchEngine.entries.firstOrNull { it.name == raw } ?: SearchEngine.DUCKDUCKGO
    }

    val gradeLevel: Flow<GradeLevel> = context.studyDataStore.data.map { prefs ->
        val raw = prefs[Keys.GRADE_LEVEL]
        GradeLevel.entries.firstOrNull { it.name == raw } ?: GradeLevel.HIGH_SCHOOL
    }

    val appLanguage: Flow<AppLanguage> = context.studyDataStore.data.map { prefs ->
        val raw = prefs[Keys.APP_LANGUAGE]
        AppLanguage.entries.firstOrNull { it.code == raw || it.name == raw } ?: AppLanguage.BENGALI
    }

    val bookmarks: Flow<List<BookmarkItem>> = context.studyDataStore.data.map { prefs ->
        parseBookmarks(prefs[Keys.BOOKMARKS_JSON])
    }

    val recentSearches: Flow<List<String>> = context.studyDataStore.data.map { prefs ->
        parseStringList(prefs[Keys.RECENT_SEARCHES_JSON])
    }

    val exploredSubjects: Flow<Set<String>> = context.studyDataStore.data.map { prefs ->
        parseStringList(prefs[Keys.EXPLORED_SUBJECTS_JSON]).toSet()
    }

    suspend fun setSearchEngine(engine: SearchEngine) {
        context.studyDataStore.edit { prefs ->
            prefs[Keys.SEARCH_ENGINE] = engine.name
        }
    }

    suspend fun setGradeLevel(level: GradeLevel) {
        context.studyDataStore.edit { prefs ->
            prefs[Keys.GRADE_LEVEL] = level.name
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.studyDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }

    suspend fun toggleBookmark(title: String, url: String) {
        context.studyDataStore.edit { prefs ->
            val current = parseBookmarks(prefs[Keys.BOOKMARKS_JSON]).toMutableList()
            val existingIdx = current.indexOfFirst { it.url == url }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
            } else {
                current.add(0, BookmarkItem(title = title.ifBlank { url }, url = url))
            }
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(current.take(30))
        }
    }

    suspend fun removeBookmark(url: String) {
        context.studyDataStore.edit { prefs ->
            val current = parseBookmarks(prefs[Keys.BOOKMARKS_JSON]).filterNot { it.url == url }
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(current)
        }
    }

    suspend fun addRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) return
        context.studyDataStore.edit { prefs ->
            val current = parseStringList(prefs[Keys.RECENT_SEARCHES_JSON]).toMutableList()
            current.removeAll { it.equals(clean, ignoreCase = true) }
            current.add(0, clean)
            prefs[Keys.RECENT_SEARCHES_JSON] = encodeStringList(current.take(12))
        }
    }

    suspend fun clearRecentSearches() {
        context.studyDataStore.edit { prefs ->
            prefs[Keys.RECENT_SEARCHES_JSON] = "[]"
        }
    }

    suspend fun markSubjectExplored(subjectId: String) {
        context.studyDataStore.edit { prefs ->
            val current = parseStringList(prefs[Keys.EXPLORED_SUBJECTS_JSON]).toMutableSet()
            current.add(subjectId)
            prefs[Keys.EXPLORED_SUBJECTS_JSON] = encodeStringList(current.toList())
        }
    }

    private fun parseBookmarks(raw: String?): List<BookmarkItem> {
        if (raw.isNullOrBlank()) return defaultBookmarks()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val title = obj.optString("title")
                val url = obj.optString("url")
                if (url.isNotBlank()) BookmarkItem(title.ifBlank { url }, url) else null
            }
        } catch (_: Exception) {
            defaultBookmarks()
        }
    }

    private fun encodeBookmarks(list: List<BookmarkItem>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("title", item.title)
                put("url", item.url)
            })
        }
        return arr.toString()
    }

    private fun parseStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun defaultBookmarks(): List<BookmarkItem> = listOf(
        BookmarkItem("Wikipedia — Main Page", "https://en.wikipedia.org/wiki/Main_Page"),
        BookmarkItem("Khan Academy", "https://www.khanacademy.org")
    )
}
