package com.kunkka.matchrecord.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class Hero(val id: String, val name: String)

/**
 * Fetches remote JSON, caches it in filesDir/heroes.json,
 * and stores the configured data URL.
 */
class HeroRepository(context: Context) {

    private val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var sourceUrl: String
        get() = prefs.getString(KEY_URL, DEFAULT_URL) ?: DEFAULT_URL
        set(value) = prefs.edit().putString(KEY_URL, value).apply()

    /** Fetches remote data, writes it to the local cache, and returns the number of parsed heroes. */
    suspend fun fetchAndCache(url: String): Int = withContext(Dispatchers.IO) {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 15_000
        }
        try {
            check(conn.responseCode == HttpURLConnection.HTTP_OK) {
                "HTTP ${conn.responseCode}"
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val heroes = parse(text) // Validate the response before writing it to disk.
            cacheFile.writeText(text)
            heroes.size
        } finally {
            conn.disconnect()
        }
    }

    /** Reads the local cache, returning an empty list when no cache exists. */
    suspend fun loadCached(): List<Hero> = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) parse(cacheFile.readText()) else emptyList()
    }

    /** Returns the cache file's last-modified time in milliseconds. */
    fun cacheFileLastModifiedTime(): Long =
        if (cacheFile.exists()) cacheFile.lastModified() else -1L

    companion object {
        const val DEFAULT_URL =
            "https://raw.githubusercontent.com/odota/dotaconstants/refs/heads/master/build/heroes.json"
        private const val KEY_URL = "source_url"
        private const val CACHE_FILE_NAME = "heroes.json"

        private val LOCALIZED_NAME_OVERRIDES = mapOf(
            "Outworld Devourer" to "Outworld Destroyer",
            "Bex" to "Bex and Bogg"
        )

        /** Preprocesses localized hero names before constructing [Hero] entries. */
        fun normalizeLocalizedName(localizedName: String): String {
            val trimmed = localizedName.trim()
            val corrected = LOCALIZED_NAME_OVERRIDES[trimmed] ?: trimmed
            return corrected.replace('-', ' ')
        }

        private fun parseHero(
            obj: JSONObject,
            id: String,
            fallbackName: String
        ): Hero {
            val rawLocalized = if (obj.has("localized_name") && !obj.isNull("localized_name")) {
                normalizeLocalizedName(obj.optString("localized_name", fallbackName))
            } else {
                fallbackName
            }
            return Hero(id = id, name = rawLocalized)
        }

        /** Supports both object (keyed by ID) and array formats. */
        fun parse(text: String): List<Hero> {
            val heroes = if (text.trimStart().startsWith("[")) {
                val arr = JSONArray(text)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    parseHero(
                        obj = o,
                        id = o.optString("id", i.toString()),
                        fallbackName = o.optString("name", "#$i")
                    )
                }
            } else {
                val obj = JSONObject(text)
                obj.keys().asSequence().map { key ->
                    val o = obj.getJSONObject(key)
                    parseHero(
                        obj = o,
                        id = key,
                        fallbackName = key
                    )
                }.toList()
            }
            return heroes.sortedBy { it.name }
        }
    }
}
