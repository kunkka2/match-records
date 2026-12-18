package com.kunkka.matchrecord

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.ui.HeroFormScreen
import com.kunkka.matchrecord.ui.MatchCalendarScreen
import com.kunkka.matchrecord.ui.MatchCalendarViewModel
import com.kunkka.matchrecord.ui.MatchEditScreen
import com.kunkka.matchrecord.ui.MatchEditViewModel
import com.kunkka.matchrecord.ui.MatchListScreen
import com.kunkka.matchrecord.ui.MatchListViewModel

private enum class AppDestination {
    MATCH_LIST,
    MATCH_CALENDAR,
    MATCH_EDITOR,
    HERO_DATA
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MatchRecordApp()
                }
            }
        }
    }
}

@Composable
private fun MatchRecordApp(
    matchListViewModel: MatchListViewModel = viewModel(),
    matchCalendarViewModel: MatchCalendarViewModel = viewModel(),
    matchEditViewModel: MatchEditViewModel = viewModel()
) {
    var selectedDestination by rememberSaveable { mutableStateOf(AppDestination.MATCH_LIST) }

    LaunchedEffect(selectedDestination) {
        when (selectedDestination) {
            AppDestination.MATCH_LIST -> matchListViewModel.refreshMatches()
            AppDestination.MATCH_CALENDAR -> matchCalendarViewModel.refreshMatches()
            AppDestination.MATCH_EDITOR -> matchEditViewModel.refreshHeroes()
            AppDestination.HERO_DATA -> Unit
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedDestination == AppDestination.MATCH_LIST,
                    onClick = { selectedDestination = AppDestination.MATCH_LIST },
                    icon = { MatchListNavIcon() },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_matches),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
                NavigationBarItem(
                    selected = selectedDestination == AppDestination.MATCH_CALENDAR,
                    onClick = { selectedDestination = AppDestination.MATCH_CALENDAR },
                    icon = { MatchCalendarNavIcon() },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_calendar),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
                NavigationBarItem(
                    selected = selectedDestination == AppDestination.MATCH_EDITOR,
                    onClick = { selectedDestination = AppDestination.MATCH_EDITOR },
                    icon = { MatchEditorNavIcon() },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_match_editor),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
                NavigationBarItem(
                    selected = selectedDestination == AppDestination.HERO_DATA,
                    onClick = { selectedDestination = AppDestination.HERO_DATA },
                    icon = { HeroDataNavIcon() },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_hero_data),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (selectedDestination) {
                AppDestination.MATCH_LIST -> MatchListScreen(
                    vm = matchListViewModel,
                    onNewMatch = {
                        matchEditViewModel.resetForm()
                        selectedDestination = AppDestination.MATCH_EDITOR
                    },
                    onEditMatch = { record ->
                        matchEditViewModel.loadMatch(record)
                        selectedDestination = AppDestination.MATCH_EDITOR
                    }
                )
                AppDestination.MATCH_CALENDAR -> MatchCalendarScreen(
                    vm = matchCalendarViewModel,
                    onDayClick = { date ->
                        matchListViewModel.selectDate(date)
                        selectedDestination = AppDestination.MATCH_LIST
                    }
                )
                AppDestination.MATCH_EDITOR -> MatchEditScreen(vm = matchEditViewModel)
                AppDestination.HERO_DATA -> HeroFormScreen()
            }
        }
    }
}

@Composable
private fun MatchListNavIcon(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        drawCircle(color = tint, radius = 1.5.dp.toPx(), center = Offset(4.dp.toPx(), 5.dp.toPx()))
        drawLine(
            color = tint,
            start = Offset(8.dp.toPx(), 5.dp.toPx()),
            end = Offset(17.dp.toPx(), 5.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawCircle(color = tint, radius = 1.5.dp.toPx(), center = Offset(4.dp.toPx(), 10.dp.toPx()))
        drawLine(
            color = tint,
            start = Offset(8.dp.toPx(), 10.dp.toPx()),
            end = Offset(17.dp.toPx(), 10.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawCircle(color = tint, radius = 1.5.dp.toPx(), center = Offset(4.dp.toPx(), 15.dp.toPx()))
        drawLine(
            color = tint,
            start = Offset(8.dp.toPx(), 15.dp.toPx()),
            end = Offset(17.dp.toPx(), 15.dp.toPx()),
            strokeWidth = strokeWidth
        )
    }
}

@Composable
private fun MatchCalendarNavIcon(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        val stroke = Stroke(width = strokeWidth)
        drawRoundRect(
            color = tint,
            topLeft = Offset(2.dp.toPx(), 4.dp.toPx()),
            size = Size(16.dp.toPx(), 14.dp.toPx()),
            cornerRadius = CornerRadius(2.5.dp.toPx()),
            style = stroke
        )
        drawLine(
            color = tint,
            start = Offset(2.dp.toPx(), 8.dp.toPx()),
            end = Offset(18.dp.toPx(), 8.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = tint,
            start = Offset(6.dp.toPx(), 2.dp.toPx()),
            end = Offset(6.dp.toPx(), 5.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = tint,
            start = Offset(14.dp.toPx(), 2.dp.toPx()),
            end = Offset(14.dp.toPx(), 5.dp.toPx()),
            strokeWidth = strokeWidth
        )
    }
}

@Composable
private fun MatchEditorNavIcon(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    Canvas(modifier = modifier.size(20.dp)) {
        val stroke = Stroke(width = 1.8.dp.toPx())
        drawRoundRect(
            color = tint,
            topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
            size = Size(16.dp.toPx(), 16.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx()),
            style = stroke
        )
        drawLine(
            color = tint,
            start = Offset(6.dp.toPx(), 7.dp.toPx()),
            end = Offset(14.dp.toPx(), 7.dp.toPx()),
            strokeWidth = 1.8.dp.toPx()
        )
        drawLine(
            color = tint,
            start = Offset(6.dp.toPx(), 11.dp.toPx()),
            end = Offset(14.dp.toPx(), 11.dp.toPx()),
            strokeWidth = 1.8.dp.toPx()
        )
        drawLine(
            color = tint,
            start = Offset(6.dp.toPx(), 15.dp.toPx()),
            end = Offset(11.dp.toPx(), 15.dp.toPx()),
            strokeWidth = 1.8.dp.toPx()
        )
    }
}

@Composable
private fun HeroDataNavIcon(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    Canvas(modifier = modifier.size(20.dp)) {
        val stroke = Stroke(width = 1.8.dp.toPx())
        drawOval(
            color = tint,
            topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
            size = Size(14.dp.toPx(), 5.dp.toPx()),
            style = stroke
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(3.dp.toPx(), 5.dp.toPx()),
            size = Size(14.dp.toPx(), 13.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx()),
            style = stroke
        )
    }
}
