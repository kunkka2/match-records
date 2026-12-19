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
    Hero(id = "11", name = "Shadow Fiend"),
    Hero(id = "14", name = "Pudge"),
    Hero(id = "5", name = "Crystal Maiden"),
    Hero(id = "7", name = "Earthshaker"),
    Hero(id = "1", name = "Anti-Mage"),
    Hero(id = "2", name = "Axe"),
    Hero(id = "8", name = "Juggernaut"),
    Hero(id = "26", name = "Lion"),
    Hero(id = "74", name = "Invoker")
)

@Preview(name = "1_Default Draft State", showBackground = true, heightDp = 1360)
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
            matchOrdinal = 3
        )
    }
}

@Preview(name = "2_Populated Match Draft", showBackground = true, heightDp = 1360)
@Composable
fun MatchEditPopulatedPreview() {
    val radiant = listOf(
        HeroPick(hero = previewHeroes[0], isCurrentPlayer = true),
        HeroPick(hero = previewHeroes[2]),
        HeroPick(hero = previewHeroes[3]),
        HeroPick(hero = previewHeroes[4]),
        HeroPick(hero = previewHeroes[7])
    )
    val dire = listOf(
        HeroPick(hero = previewHeroes[1]),
        HeroPick(hero = previewHeroes[5]),
        HeroPick(hero = previewHeroes[6]),
        HeroPick(hero = previewHeroes[8]),
        HeroPick(hero = previewHeroes[9])
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        MatchEditScreenContent(
            heroes = previewHeroes,
            radiantPicks = radiant,
            direPicks = dire,
            startTime = "2026-12-18 14:00",
            endTime = "2026-12-18 14:42",
            durationInput = "42",
            isDurationManual = false,
            result = MatchResult.WIN,
            matchOrdinal = 3
        )
    }
}

@Preview(name = "3_Inline Hero Picker", showBackground = true, heightDp = 1360)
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
            matchOrdinal = 3,
            activePicker = HeroPickerTarget(TeamSide.RADIANT, 0)
        )
    }
}
