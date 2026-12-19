package com.kunkka.matchrecord.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.R
import com.kunkka.matchrecord.data.MatchRecord
import com.kunkka.matchrecord.data.MatchResult
import com.kunkka.matchrecord.data.TeamSide
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Stateful screen used by MainActivity.
@Composable
fun MatchListScreen(
    onNewMatch: () -> Unit,
    onEditMatch: (MatchRecord) -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    vm: MatchListViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(vm.status) {
        val message = vm.status
        if (message.isNotBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            vm.clearStatus()
        }
    }

    MatchListScreenContent(
        matches = vm.visibleMatches,
        selectedDate = vm.selectedDate,
        availableDates = vm.availableDates,
        loading = vm.loading,
        onNewMatch = onNewMatch,
        onEditMatch = onEditMatch,
        onSelectDate = vm::selectDate,
        onPreviousDay = vm::previousDay,
        onNextDay = vm::nextDay,
        onResultClick = vm::updateMatchResult,
        onDeleteMatch = vm::deleteMatch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

// Stateless UI shared by the screen and screenshot previews.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchListScreenContent(
    matches: List<MatchRecord>,
    selectedDate: LocalDate,
    availableDates: List<LocalDate>,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    onNewMatch: () -> Unit = {},
    onEditMatch: (MatchRecord) -> Unit = {},
    onSelectDate: (LocalDate) -> Unit = {},
    onPreviousDay: () -> Unit = {},
    onNextDay: () -> Unit = {},
    onResultClick: (String, MatchResult) -> Unit = { _, _ -> },
    onDeleteMatch: (String) -> Unit = {},
    onBackClick: (() -> Unit)? = null
) {
    var pendingDelete by remember { mutableStateOf<MatchRecord?>(null) }
    val listState = rememberLazyListState()
    val matchToContinue = matches.firstOrNull()?.takeIf {
        it.isOngoing && it.result == null
    }

    LaunchedEffect(Unit) {
        if (matches.isNotEmpty()) listState.scrollToItem(0)
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onBackClick != null) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    TopBarBackButton(onClick = onBackClick)
                }
            }

            Button(
                onClick = {
                    if (matchToContinue != null) {
                        onEditMatch(matchToContinue)
                    } else {
                        onNewMatch()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (matchToContinue == null) R.string.new_match else R.string.continue_editing
                    )
                )
            }

            if (loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            DayFilterCard(
                selectedDate = selectedDate,
                availableDates = availableDates,
                matchCount = matches.size,
                winCount = matches.count { it.result == MatchResult.WIN },
                lossCount = matches.count { it.result == MatchResult.LOSS },
                onSelectDate = onSelectDate,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay
            )

            if (matches.isEmpty()) {
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_matches_for_day),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    itemsIndexed(matches, key = { _, record -> record.id }) { index, record ->
                        MatchHistoryCard(
                            record = record,
                            ordinal = matches.size - index,
                            onEditClick = { onEditMatch(record) },
                            onResultClick = { clicked -> onResultClick(record.id, clicked) },
                            onDeleteClick = { pendingDelete = record }
                        )
                    }
                }
            }
        }

        pendingDelete?.let { record ->
            AlertDialog(
                onDismissRequest = { pendingDelete = null },
                title = { Text(stringResource(R.string.delete_match_title)) },
                text = { Text(stringResource(R.string.delete_match_confirmation)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteMatch(record.id)
                            pendingDelete = null
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.action_delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDelete = null }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }
    }
}

@Composable
private fun DayFilterCard(
    selectedDate: LocalDate,
    availableDates: List<LocalDate>,
    matchCount: Int,
    winCount: Int,
    lossCount: Int,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedSelectedDate = selectedDate.format(MatchListViewModel.DATE_FORMATTER)

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviousDay,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(stringResource(R.string.filter_prev_day))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formattedSelectedDate,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(
                            R.string.selected_date_result_summary,
                            matchCount,
                            winCount,
                            lossCount
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedButton(
                    onClick = onNextDay,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(stringResource(R.string.filter_next_day))
                }
            }

            if (availableDates.size > 1) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(availableDates, key = { it.toString() }) { date ->
                        FilterChip(
                            selected = date == selectedDate,
                            onClick = { onSelectDate(date) },
                            label = {
                                Text(date.format(MatchListViewModel.DATE_FORMATTER))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchHistoryCard(
    record: MatchRecord,
    ordinal: Int,
    onEditClick: () -> Unit,
    onResultClick: (MatchResult) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerPick = record.currentPlayerPick()
    val playerHeroName = playerPick?.second?.displayName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.player_hero_unmarked)
    val playerSide = playerPick?.first
    var actionsExpanded by remember(record.id) { mutableStateOf(false) }

    val startTime = record.startTime.toDisplayTime()
    val endTime = record.endTime.toDisplayTime()
    val baseTimeText = when {
        record.startTime.isNotBlank() && record.endTime.isNotBlank() ->
            stringResource(R.string.match_time_range, startTime, endTime)
        record.startTime.isNotBlank() ->
            stringResource(R.string.match_time_started, startTime)
        record.endTime.isNotBlank() ->
            stringResource(R.string.match_time_ended, endTime)
        else ->
            stringResource(R.string.match_time_unscheduled)
    }
    val timeSummary = if (record.durationMinutes != null) {
        "$baseTimeText · ${stringResource(R.string.match_duration_minutes, record.durationMinutes)}"
    } else {
        baseTimeText
    }

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = stringResource(R.string.match_ordinal, ordinal),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = playerHeroName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (playerSide != null) {
                        StatusBadge(
                            text = stringResource(
                                if (playerSide == TeamSide.RADIANT) {
                                    R.string.team_radiant
                                } else {
                                    R.string.team_dire
                                }
                            ),
                            containerColor = if (playerSide == TeamSide.RADIANT) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            },
                            contentColor = if (playerSide == TeamSide.RADIANT) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            }
                        )
                    }
                }

                StatusBadge(
                    text = stringResource(
                        when (record.result) {
                            MatchResult.WIN -> R.string.result_win
                            MatchResult.LOSS -> R.string.result_loss
                            null -> R.string.match_status_ongoing
                        }
                    ),
                    containerColor = when (record.result) {
                        MatchResult.WIN -> MaterialTheme.colorScheme.primaryContainer
                        MatchResult.LOSS -> MaterialTheme.colorScheme.errorContainer
                        null -> MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = when (record.result) {
                        MatchResult.WIN -> MaterialTheme.colorScheme.onPrimaryContainer
                        MatchResult.LOSS -> MaterialTheme.colorScheme.onErrorContainer
                        null -> MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timeSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box {
                    TextButton(
                        onClick = { actionsExpanded = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(stringResource(R.string.match_actions))
                    }
                    DropdownMenu(
                        expanded = actionsExpanded,
                        onDismissRequest = { actionsExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit_match)) },
                            onClick = {
                                actionsExpanded = false
                                onEditClick()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(R.string.action_delete),
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                actionsExpanded = false
                                onDeleteClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.result_win)) },
                            onClick = {
                                actionsExpanded = false
                                onResultClick(MatchResult.WIN)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.result_loss)) },
                            onClick = {
                                actionsExpanded = false
                                onResultClick(MatchResult.LOSS)
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun String.toDisplayTime(): String =
    MatchRecord.parseDateTime(this)?.format(MATCH_TIME_DISPLAY_FORMATTER) ?: this

private val MATCH_TIME_DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

@Composable
private fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
