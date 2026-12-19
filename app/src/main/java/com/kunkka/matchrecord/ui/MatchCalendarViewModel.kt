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
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Per-day aggregated match counts displayed in a calendar cell. */
data class CalendarDayStats(
    val date: LocalDate,
    val total: Int,
    val wins: Int,
    val losses: Int
)

/** Monthly aggregated match counts displayed in the calendar header. */
data class CalendarMonthSummary(
    val total: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0
)

/** ViewModel backing [MatchCalendarScreen]. */
class MatchCalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val matchRepo = MatchRecordRepository(application)

    var allMatches by mutableStateOf<List<MatchRecord>>(emptyList())
        private set

    var displayedMonth by mutableStateOf(YearMonth.now())
        private set

    var loading by mutableStateOf(false)
        private set

    var status by mutableStateOf("")
        private set

    fun clearStatus() {
        status = ""
    }

    val dayStatsByDate: Map<LocalDate, CalendarDayStats>
        get() = aggregateDayStatsForMonth(allMatches, displayedMonth)

    val monthSummary: CalendarMonthSummary
        get() = summarizeMonth(dayStatsByDate)

    init {
        refreshMatches()
    }

    /** Reloads all saved matches from local storage. */
    fun refreshMatches() {
        viewModelScope.launch {
            loading = true
            runCatching {
                matchRepo.loadMatches()
            }.onSuccess { loaded ->
                allMatches = loaded
                status = ""
            }.onFailure { e ->
                status = app.getString(
                    R.string.match_result_update_failed_status,
                    e.message ?: e::class.simpleName ?: app.getString(R.string.unknown_error)
                )
            }
            loading = false
        }
    }

    fun selectThisMonth() {
        displayedMonth = YearMonth.now()
    }

    fun selectLastMonth() {
        displayedMonth = YearMonth.now().minusMonths(1)
    }

    fun previousMonth() {
        displayedMonth = displayedMonth.minusMonths(1)
    }

    fun nextMonth() {
        displayedMonth = displayedMonth.plusMonths(1)
    }

    companion object {
        val MONTH_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM", Locale.US)

        /** Groups matches in [month] by calendar date with total, win, and loss counts. */
        fun aggregateDayStatsForMonth(
            matches: List<MatchRecord>,
            month: YearMonth
        ): Map<LocalDate, CalendarDayStats> =
            matches
                .groupBy { it.resolveDate() }
                .filterKeys { YearMonth.from(it) == month }
                .mapValues { (date, dayMatches) ->
                    CalendarDayStats(
                        date = date,
                        total = dayMatches.size,
                        wins = dayMatches.count { it.result == MatchResult.WIN },
                        losses = dayMatches.count { it.result == MatchResult.LOSS }
                    )
                }

        fun summarizeMonth(dayStats: Map<LocalDate, CalendarDayStats>): CalendarMonthSummary {
            var total = 0
            var wins = 0
            var losses = 0
            dayStats.values.forEach { stats ->
                total += stats.total
                wins += stats.wins
                losses += stats.losses
            }
            return CalendarMonthSummary(total = total, wins = wins, losses = losses)
        }

        /**
         * Builds Monday-first calendar week rows covering the 1st through the last day of [month].
         * Leading/trailing slots outside [month] are represented as null.
         */
        fun buildMonthCalendarWeeks(month: YearMonth): List<List<LocalDate?>> {
            val firstDay = month.atDay(1)
            val leadingNulls = firstDay.dayOfWeek.value - 1
            val days = (1..month.lengthOfMonth()).map { month.atDay(it) }
            val totalCells = leadingNulls + days.size
            val trailingNulls = (7 - (totalCells % 7)) % 7
            val allCells = List(leadingNulls) { null } + days + List(trailingNulls) { null }
            return allCells.chunked(7)
        }
    }
}
