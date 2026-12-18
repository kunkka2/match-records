package com.kunkka.matchrecord.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroRepository
import kotlinx.coroutines.launch

class HeroFormViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = HeroRepository(application)

    var url by mutableStateOf(repo.sourceUrl)
        private set
    var status by mutableStateOf("")
        private set
    var loading by mutableStateOf(false)
        private set
    var heroes by mutableStateOf<List<Hero>>(emptyList())
        private set
    var selected by mutableStateOf<Hero?>(null)

    init {
        viewModelScope.launch {
            heroes = repo.loadCached()
            val cacheUpdatedTime = repo.cacheFileLastModifiedTime()
            val cacheUpdatedTimeStr =
                if (cacheUpdatedTime >= 0L) {
                    java.text.SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date(cacheUpdatedTime))
                } else {
                    "未知"
                }
            status = if (heroes.isEmpty()) "暂无本地数据，请点击拉取" else "已加载本地数据，共 ${heroes.size} 条（更新时间：$cacheUpdatedTimeStr）"
        }
    }

    fun onUrlChange(value: String) {
        url = value
    }

    fun pull() {
        if (loading || url.isBlank()) return
        viewModelScope.launch {
            loading = true
            status = "拉取中…"
            runCatching {
                repo.sourceUrl = url.trim()
                repo.fetchAndCache(url.trim())
            }.onSuccess { count ->
                heroes = repo.loadCached()
                selected = null
                status = "拉取成功，共 $count 条"
            }.onFailure { e ->
                status = "拉取失败：${e.message ?: e::class.simpleName}"
            }
            loading = false
        }
    }

    fun select(hero: Hero) {
        selected = hero
    }
}
