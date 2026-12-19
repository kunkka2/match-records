package com.kunkka.matchrecord.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kunkka.matchrecord.R
import com.kunkka.matchrecord.data.MatchRecord
import com.kunkka.matchrecord.data.MatchRecordRepository
import com.kunkka.matchrecord.data.MatchResult
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** ViewModel backing [MatchListScreen]. */
class MatchListViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val matchRepo = MatchRecordRepository(application)

    var allMatches by mutableStateOf<List<MatchRecord>>(emptyList())
        private set

    var selectedDate by mutableStateOf(LocalDate.now())
        private set

    var filterByDay by mutableStateOf(true)
        private set

    var loading by mutableStateOf(false)
        private set

    var status by mutableStateOf("")
        private set

    fun clearStatus() {
        status = ""
    }

    val visibleMatches: List<MatchRecord>
        get() = filterAndSortMatches(
            matches = allMatches,
            selectedDate = selectedDate,
            filterByDay = filterByDay
        )

    val availableDates: List<LocalDate>
        get() = allMatches
            .map { it.resolveDate() }
            .distinct()
            .sortedDescending()

    init {
        refreshMatches()
    }

    /** Reloads all saved matches from local storage and sorts newest to oldest. */
    fun refreshMatches() {
        viewModelScope.launch {
            loading = true
            runCatching {
                matchRepo.loadMatches()
            }.onSuccess { loaded ->
                allMatches = sortMatchesNewestFirst(loaded)
            }.onFailure { e ->
                status = app.getString(
                    R.string.match_result_update_failed_status,
                    e.message ?: e::class.simpleName ?: app.getString(R.string.unknown_error)
                )
            }
            loading = false
        }
    }

    fun setDayFilterEnabled(enabled: Boolean) {
        filterByDay = enabled
    }

    fun selectDate(date: LocalDate) {
        selectedDate = date
        filterByDay = true
    }

    fun previousDay() {
        selectedDate = selectedDate.minusDays(1)
        filterByDay = true
    }

    fun nextDay() {
        selectedDate = selectedDate.plusDays(1)
        filterByDay = true
    }

    fun selectToday() {
        selectedDate = LocalDate.now()
        filterByDay = true
    }

    /** Updates Win/Loss for either an ongoing or finished match directly from the list page. */
    fun updateMatchResult(recordId: String, clickedResult: MatchResult) {
        val target = allMatches.firstOrNull { it.id == recordId } ?: return
        val nextResult = if (target.result == clickedResult) null else clickedResult
        val updatedRecord = target.copy(
            result = nextResult,
            updatedAt = System.currentTimeMillis()
        )
        allMatches = sortMatchesNewestFirst(
            allMatches.map { if (it.id == recordId) updatedRecord else it }
        )

        viewModelScope.launch {
            runCatching {
                matchRepo.saveMatch(updatedRecord)
            }.onSuccess {
                status = app.getString(R.string.match_result_updated_status)
            }.onFailure { e ->
                status = app.getString(
                    R.string.match_result_update_failed_status,
                    e.message ?: e::class.simpleName ?: app.getString(R.string.unknown_error)
                )
            }
        }
    }

    /** Deletes a saved match from local storage and the visible state. */
    fun deleteMatch(recordId: String) {
        viewModelScope.launch {
            runCatching {
                matchRepo.deleteMatch(recordId)
            }.onSuccess { deleted ->
                if (deleted) {
                    allMatches = allMatches.filterNot { it.id == recordId }
                    status = app.getString(R.string.match_deleted_status)
                }
            }.onFailure { e ->
                status = app.getString(
                    R.string.match_delete_failed_status,
                    e.message ?: e::class.simpleName ?: app.getString(R.string.unknown_error)
                )
            }
        }
    }

    companion object {
        val DATE_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)

        fun sortMatchesNewestFirst(matches: List<MatchRecord>): List<MatchRecord> =
            matches.sortedWith(
                compareByDescending<MatchRecord> { it.resolveSortTimestampMillis() }
                    .thenByDescending { it.updatedAt }
            )

        fun filterAndSortMatches(
            matches: List<MatchRecord>,
            selectedDate: LocalDate,
            filterByDay: Boolean
        ): List<MatchRecord> {
            val sorted = sortMatchesNewestFirst(matches)
            return if (filterByDay) {
                sorted.filter { it.resolveDate() == selectedDate }
            } else {
                sorted
            }
        }
    }
}
