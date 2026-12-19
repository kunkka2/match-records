package com.kunkka.matchrecord.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kunkka.matchrecord.R
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroRepository
import com.kunkka.matchrecord.data.HeroSearchMatcher
import kotlinx.coroutines.launch

class HeroFormViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val repo = HeroRepository(application)

    var url by mutableStateOf(repo.sourceUrl)
        private set
    var status by mutableStateOf("")
        private set

    fun clearStatus() {
        status = ""
    }

    var loading by mutableStateOf(false)
        private set
    var heroes by mutableStateOf<List<Hero>>(emptyList())
        private set
    var selected by mutableStateOf<Hero?>(null)
    var heroQuery by mutableStateOf("")
        private set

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
                    app.getString(R.string.unknown)
                }
            status = if (heroes.isEmpty()) {
                app.getString(R.string.no_local_data)
            } else {
                app.getString(R.string.loaded_local_data, heroes.size, cacheUpdatedTimeStr)
            }
        }
    }

    fun onUrlChange(value: String) {
        url = value
    }

    fun pull() {
        if (loading || url.isBlank()) return
        viewModelScope.launch {
            loading = true
            status = app.getString(R.string.fetching_data)
            runCatching {
                repo.sourceUrl = url.trim()
                repo.fetchAndCache(url.trim())
            }.onSuccess { count ->
                heroes = repo.loadCached()
                selected = null
                heroQuery = ""
                status = app.getString(R.string.fetch_succeeded, count)
            }.onFailure { e ->
                status = app.getString(
                    R.string.fetch_failed,
                    e.message ?: e::class.simpleName ?: app.getString(R.string.unknown_error)
                )
            }
            loading = false
        }
    }

    fun onHeroQueryChange(value: String) {
        val normalized = HeroSearchMatcher.trimLeft(value)
        heroQuery = normalized
        selected = heroes.firstOrNull { it.name.equals(normalized, ignoreCase = true) }
    }

    fun select(hero: Hero) {
        selected = hero
        heroQuery = hero.name
    }
}
