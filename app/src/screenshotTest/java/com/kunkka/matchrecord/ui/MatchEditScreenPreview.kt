package com.kunkka.matchrecord.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroPick
import com.kunkka.matchrecord.data.MatchResult
import com.kunkka.matchrecord.data.TeamSide

private val previewHeroes = listOf(
    Hero(id = "23", name = "Kunkka"),
    Hero(id = "74", name = "Invoker"),
    Hero(id = "2", name = "Axe"),
    Hero(id = "86", name = "Rubick"),
    Hero(id = "26", name = "Lion"),
    Hero(id = "8", name = "Juggernaut"),
    Hero(id = "17", name = "Storm Spirit"),
    Hero(id = "129", name = "Mars"),
    Hero(id = "100", name = "Tusk"),
    Hero(id = "11", name = "Shadow Fiend")
)

@Preview(name = "1_Default Draft State", showBackground = true, heightDp = 820)
@Composable
fun MatchEditDefaultPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchEditScreenContent(
            heroes = previewHeroes,
            radiantPicks = MatchEditViewModel.emptyTeamPicks(),
            direPicks = MatchEditViewModel.emptyTeamPicks(),
            startTime = "",
            endTime = "",
            durationInput = "",
            isDurationManual = false,
            result = null,
            matchOrdinal = 2,
            onBackClick = {}
        )
    }
}

@Preview(name = "2_Populated Match Draft", showBackground = true, heightDp = 820)
@Composable
fun MatchEditPopulatedPreview() {
    val radiant = listOf(
        HeroPick(hero = previewHeroes[0], isCurrentPlayer = true),
        HeroPick(hero = previewHeroes[1]),
        HeroPick(hero = previewHeroes[2]),
        HeroPick(hero = previewHeroes[3]),
        HeroPick(hero = previewHeroes[4])
    )
    val dire = listOf(
        HeroPick(hero = previewHeroes[5]),
        HeroPick(hero = previewHeroes[6]),
        HeroPick(hero = previewHeroes[7]),
        HeroPick(hero = previewHeroes[8]),
        HeroPick()
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchEditScreenContent(
            heroes = previewHeroes,
            radiantPicks = radiant,
            direPicks = dire,
            startTime = "2026-12-18 13:40",
            endTime = "2026-12-18 14:22",
            durationInput = "42",
            isDurationManual = false,
            result = MatchResult.WIN,
            matchOrdinal = 2,
            onBackClick = {}
        )
    }
}

@Preview(name = "3_Inline Hero Picker", showBackground = true, heightDp = 820)
@Composable
fun MatchEditHeroPickerPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchEditScreenContent(
            heroes = previewHeroes,
            radiantPicks = MatchEditViewModel.emptyTeamPicks(),
            direPicks = MatchEditViewModel.emptyTeamPicks(),
            startTime = "",
            endTime = "",
            durationInput = "",
            isDurationManual = false,
            result = null,
            matchOrdinal = 2,
            activePicker = HeroPickerTarget(TeamSide.RADIANT, 0),
            onBackClick = {}
        )
    }
}
