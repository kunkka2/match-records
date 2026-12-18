package com.kunkka.matchrecord.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroPick
import com.kunkka.matchrecord.data.MatchRecord
import com.kunkka.matchrecord.data.MatchResult
import java.time.LocalDate

private val previewToday: LocalDate = LocalDate.of(2026, 12, 18)
private val previewYesterday: LocalDate = LocalDate.of(2026, 12, 17)

private val previewSampleMatches = listOf(
    MatchRecord(
        id = "m-3",
        radiantPicks = listOf(
            HeroPick(hero = Hero("1", "Anti-Mage")),
            HeroPick(hero = Hero("5", "Crystal Maiden")),
            HeroPick(hero = Hero("7", "Earthshaker")),
            HeroPick(hero = Hero("8", "Juggernaut")),
            HeroPick(hero = Hero("14", "Pudge"))
        ),
        direPicks = listOf(
            HeroPick(hero = Hero("23", "Kunkka"), isCurrentPlayer = true),
            HeroPick(hero = Hero("11", "Shadow Fiend")),
            HeroPick(hero = Hero("2", "Axe")),
            HeroPick(hero = Hero("26", "Lion")),
            HeroPick(hero = Hero("74", "Invoker"))
        ),
        startTime = "2026-12-18 15:10",
        endTime = "",
        durationMinutes = null,
        result = null,
        updatedAt = 1766041800000L
    ),
    MatchRecord(
        id = "m-2",
        radiantPicks = listOf(
            HeroPick(hero = Hero("23", "Kunkka"), isCurrentPlayer = true),
            HeroPick(hero = Hero("5", "Crystal Maiden")),
            HeroPick(hero = Hero("7", "Earthshaker")),
            HeroPick(hero = Hero("8", "Juggernaut")),
            HeroPick(hero = Hero("14", "Pudge"))
        ),
        direPicks = listOf(
            HeroPick(hero = Hero("11", "Shadow Fiend")),
            HeroPick(hero = Hero("1", "Anti-Mage")),
            HeroPick(hero = Hero("2", "Axe")),
            HeroPick(hero = Hero("26", "Lion")),
            HeroPick(hero = Hero("74", "Invoker"))
        ),
        startTime = "2026-12-18 13:40",
        endTime = "2026-12-18 14:22",
        durationMinutes = 42L,
        result = MatchResult.WIN,
        updatedAt = 1766038920000L
    ),
    MatchRecord(
        id = "m-1",
        radiantPicks = listOf(
            HeroPick(hero = Hero("11", "Shadow Fiend"), isCurrentPlayer = true),
            HeroPick(hero = Hero("5", "Crystal Maiden")),
            HeroPick(hero = Hero("7", "Earthshaker")),
            HeroPick(hero = Hero("8", "Juggernaut")),
            HeroPick(hero = Hero("14", "Pudge"))
        ),
        direPicks = listOf(
            HeroPick(hero = Hero("23", "Kunkka")),
            HeroPick(hero = Hero("1", "Anti-Mage")),
            HeroPick(hero = Hero("2", "Axe")),
            HeroPick(hero = Hero("26", "Lion")),
            HeroPick(hero = Hero("74", "Invoker"))
        ),
        startTime = "2026-12-17 20:15",
        endTime = "2026-12-17 20:51",
        durationMinutes = 36L,
        result = MatchResult.LOSS,
        updatedAt = 1765975860000L
    )
)

@Preview(name = "1_Empty Day State", showBackground = true)
@Composable
fun MatchListEmptyDayPreview() {
    MaterialTheme {
        MatchListScreenContent(
            matches = emptyList(),
            selectedDate = previewToday,
            todayDate = previewToday,
            filterByDay = true,
            availableDates = listOf(previewToday)
        )
    }
}

@Preview(name = "2_Daily Filtered Matches", showBackground = true, heightDp = 920)
@Composable
fun MatchListDailyPreview() {
    val dailyMatches = MatchListViewModel.filterAndSortMatches(
        matches = previewSampleMatches,
        selectedDate = previewToday,
        filterByDay = true
    )

    MaterialTheme {
        MatchListScreenContent(
            matches = dailyMatches,
            selectedDate = previewToday,
            todayDate = previewToday,
            filterByDay = true,
            availableDates = listOf(previewToday, previewYesterday)
        )
    }
}

@Preview(name = "3_All Days Sorted Matches", showBackground = true, heightDp = 1040)
@Composable
fun MatchListAllDaysPreview() {
    val allMatches = MatchListViewModel.filterAndSortMatches(
        matches = previewSampleMatches,
        selectedDate = previewToday,
        filterByDay = false
    )

    MaterialTheme {
        MatchListScreenContent(
            matches = allMatches,
            selectedDate = previewToday,
            todayDate = previewToday,
            filterByDay = false,
            availableDates = listOf(previewToday, previewYesterday)
        )
    }
}
