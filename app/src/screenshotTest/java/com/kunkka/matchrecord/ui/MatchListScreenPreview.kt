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
    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchListScreenContent(
            matches = emptyList(),
            selectedDate = previewToday,
            availableDates = listOf(previewToday)
        )
    }
}

@Preview(name = "2_Daily Filtered Matches", showBackground = true, heightDp = 920)
@Composable
fun MatchListDailyPreview() {
    val dailyMatches = MatchListViewModel.filterAndSortMatches(
        matches = previewSampleMatches,
        selectedDate = previewToday
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchListScreenContent(
            matches = dailyMatches,
            selectedDate = previewToday,
            availableDates = listOf(previewToday, previewYesterday)
        )
    }
}

@Preview(name = "3_Other Day Matches", showBackground = true, heightDp = 920)
@Composable
fun MatchListOtherDayPreview() {
    val otherDayMatches = MatchListViewModel.filterAndSortMatches(
        matches = previewSampleMatches,
        selectedDate = previewYesterday
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchListScreenContent(
            matches = otherDayMatches,
            selectedDate = previewYesterday,
            availableDates = listOf(previewToday, previewYesterday)
        )
    }
}

@Preview(name = "4_Match Details Dialog", showBackground = true, widthDp = 390, heightDp = 884)
@Composable
fun MatchDetailsDialogPreview() {
    val match = previewSampleMatches[1].copy(
        direPicks = previewSampleMatches[1].direPicks.toMutableList().apply {
            set(2, HeroPick())
        }
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchDetailsDialogContent(
            record = match,
            ordinal = 2,
            onDismiss = {},
            onEditClick = {}
        )
    }
}

@Preview(name = "5_Match Details Loss", showBackground = true, widthDp = 390, heightDp = 884)
@Composable
fun MatchDetailsLossPreview() {
    val match = previewSampleMatches[2].copy(
        radiantPicks = previewSampleMatches[2].radiantPicks.map { it.copy(isCurrentPlayer = false) },
        direPicks = previewSampleMatches[2].direPicks.mapIndexed { index, pick ->
            pick.copy(isCurrentPlayer = index == 0)
        }
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchDetailsDialogContent(
            record = match,
            ordinal = 1,
            onDismiss = {},
            onEditClick = {}
        )
    }
}
