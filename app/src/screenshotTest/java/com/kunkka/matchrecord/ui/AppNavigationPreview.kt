package com.kunkka.matchrecord.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import java.time.LocalDate

@Preview(name = "1_App Navigation Shell - Matches", showBackground = true, heightDp = 820)
@Composable
fun AppNavigationMatchesPreview() {
    val today = LocalDate.of(2026, 12, 18)

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                AppBottomNavigationBar(
                    currentRoute = AppRoute.MATCH_LIST,
                    onSelectRoute = {}
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                MatchListScreenContent(
                    matches = emptyList(),
                    selectedDate = today,
                    availableDates = listOf(today),
                    onBackClick = {}
                )
            }
        }
    }
}

@Preview(name = "2_App Navigation Shell - Editor", showBackground = true, heightDp = 960)
@Composable
fun AppNavigationEditorPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                AppBottomNavigationBar(
                    currentRoute = AppRoute.MATCH_EDITOR,
                    onSelectRoute = {}
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                MatchEditScreenContent(
                    heroes = emptyList(),
                    radiantPicks = MatchEditViewModel.emptyTeamPicks(),
                    direPicks = MatchEditViewModel.emptyTeamPicks(),
                    startTime = "",
                    endTime = "",
                    durationInput = "",
                    isDurationManual = false,
                    result = null,
                    onBackClick = {},
                    onOpenHeroData = {}
                )
            }
        }
    }
}
