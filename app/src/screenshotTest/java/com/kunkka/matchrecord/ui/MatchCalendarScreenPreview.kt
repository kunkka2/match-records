package com.kunkka.matchrecord.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroPick
import com.kunkka.matchrecord.data.MatchRecord
import com.kunkka.matchrecord.data.MatchResult
import java.time.LocalDate
import java.time.YearMonth

private val calendarPreviewToday: LocalDate = LocalDate.of(2026, 12, 18)
private val calendarPreviewCurrentMonth: YearMonth = YearMonth.of(2026, 12)
private val calendarPreviewLastMonth: YearMonth = YearMonth.of(2026, 11)

private fun sampleCalendarMatch(
    id: String,
    startTime: String,
    endTime: String,
    result: MatchResult?
): MatchRecord = MatchRecord(
    id = id,
    radiantPicks = listOf(HeroPick(hero = Hero("23", "Kunkka"), isCurrentPlayer = true)),
    direPicks = listOf(HeroPick(hero = Hero("11", "Shadow Fiend"))),
    startTime = startTime,
    endTime = endTime,
    durationMinutes = if (endTime.isBlank()) null else 38L,
    result = result
)

private val calendarPreviewMatches = listOf(
    sampleCalendarMatch("c-1", "2026-12-18 15:10", "", null),
    sampleCalendarMatch("c-2", "2026-12-18 13:40", "2026-12-18 14:22", MatchResult.WIN),
    sampleCalendarMatch("c-3", "2026-12-18 11:00", "2026-12-18 11:38", MatchResult.LOSS),
    sampleCalendarMatch("c-4", "2026-12-15 20:00", "2026-12-15 20:41", MatchResult.WIN),
    sampleCalendarMatch("c-5", "2026-12-15 21:00", "2026-12-15 21:35", MatchResult.WIN),
    sampleCalendarMatch("c-6", "2026-12-03 19:20", "2026-12-03 19:58", MatchResult.LOSS),
    sampleCalendarMatch("c-7", "2026-11-28 21:10", "2026-11-28 21:50", MatchResult.WIN),
    sampleCalendarMatch("c-8", "2026-11-12 18:00", "2026-11-12 18:36", MatchResult.LOSS)
)

@Preview(name = "1_This Month Calendar", showBackground = true, heightDp = 860)
@Composable
fun MatchCalendarThisMonthPreview() {
    val stats = MatchCalendarViewModel.aggregateDayStatsForMonth(
        matches = calendarPreviewMatches,
        month = calendarPreviewCurrentMonth
    )
    val summary = MatchCalendarViewModel.summarizeMonth(stats)

    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchCalendarScreenContent(
            displayedMonth = calendarPreviewCurrentMonth,
            currentMonth = calendarPreviewCurrentMonth,
            todayDate = calendarPreviewToday,
            dayStatsByDate = stats,
            monthSummary = summary
        )
    }
}

@Preview(name = "2_Last Month Calendar", showBackground = true, heightDp = 860)
@Composable
fun MatchCalendarLastMonthPreview() {
    val stats = MatchCalendarViewModel.aggregateDayStatsForMonth(
        matches = calendarPreviewMatches,
        month = calendarPreviewLastMonth
    )
    val summary = MatchCalendarViewModel.summarizeMonth(stats)

    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchCalendarScreenContent(
            displayedMonth = calendarPreviewLastMonth,
            currentMonth = calendarPreviewCurrentMonth,
            todayDate = calendarPreviewToday,
            dayStatsByDate = stats,
            monthSummary = summary
        )
    }
}
