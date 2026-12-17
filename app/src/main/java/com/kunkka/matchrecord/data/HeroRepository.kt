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
 * 负责拉取远程 JSON 并缓存到本地 filesDir/heroes.json，
 * 同时保存用户配置的数据地址。
 */
class HeroRepository(context: Context) {

    private val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var sourceUrl: String
        get() = prefs.getString(KEY_URL, DEFAULT_URL) ?: DEFAULT_URL
        set(value) = prefs.edit().putString(KEY_URL, value).apply()

    /** 拉取远程数据并写入本地缓存，返回解析出的条数。 */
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
            val heroes = parse(text)   // 先解析校验，成功后再落盘
            cacheFile.writeText(text)
            heroes.size
        } finally {
            conn.disconnect()
        }
    }

    /** 读取本地缓存；没有缓存则返回空列表。 */
    suspend fun loadCached(): List<Hero> = withContext(Dispatchers.IO) {
        if (cacheFile.exists()) parse(cacheFile.readText()) else emptyList()
    }

    /** 返回缓存文件的创建时间（毫秒）。 */
    fun cacheFileCreationTime(): Long = cacheFile.createdTime

    /** 返回缓存文件的最后修改时间（毫秒），用于显示缓存更新的时间。 */
    fun cacheFileLastModifiedTime(): Long = cacheFile.lastModifiedTime()

    companion object {
        const val DEFAULT_URL =
            "https://raw.githubusercontent.com/odota/dotaconstants/refs/heads/master/build/heroes.json"
        private const val KEY_URL = "source_url"
        private const val CACHE_FILE_NAME = "heroes.json"

        /** 兼容两种格式：对象（key 为 id）或数组。 */
        fun parse(text: String): List<Hero> {
            val heroes = if (text.trimStart().startsWith("[")) {
                val arr = JSONArray(text)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    Hero(
                        id = o.optString("id", i.toString()),
                        name = o.optString("localized_name", o.optString("name", "#$i"))
                    )
                }
            } else {
                val obj = JSONObject(text)
                obj.keys().asSequence().map { key ->
                    val o = obj.getJSONObject(key)
                    Hero(id = key, name = o.optString("localized_name", key))
                }.toList()
            }
            return heroes.sortedBy { it.name }
        }
    }
}
