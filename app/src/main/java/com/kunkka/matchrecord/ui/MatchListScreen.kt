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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
    val matchToContinue = matches.firstOrNull()?.takeIf {
        it.isOngoing && it.result == null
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(matches, key = { it.id }) { record ->
                        MatchHistoryCard(
                            record = record,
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

                Text(
                    text = stringResource(
                        R.string.selected_date_match_count,
                        formattedSelectedDate,
                        matchCount
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )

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
    onEditClick: () -> Unit,
    onResultClick: (MatchResult) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerPick = record.currentPlayerPick()
    val playerHeroName = playerPick?.second?.displayName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.player_hero_unmarked)
    val playerSide = playerPick?.first
    val radiantCount = record.radiantPicks.count { it.isSelected }
    val direCount = record.direPicks.count { it.isSelected }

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
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            },
                            contentColor = if (playerSide == TeamSide.RADIANT) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            }
                        )
                    }
                }

                StatusBadge(
                    text = stringResource(
                        if (record.isOngoing) {
                            R.string.match_status_ongoing
                        } else {
                            R.string.match_status_finished
                        }
                    ),
                    containerColor = if (record.isOngoing) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (record.isOngoing) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Text(
                text = timeSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.match_draft_summary, radiantCount, direCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onEditClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(stringResource(R.string.edit_match))
                    }
                    TextButton(
                        onClick = onDeleteClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (record.result) {
                        MatchResult.WIN -> stringResource(R.string.result_win)
                        MatchResult.LOSS -> stringResource(R.string.result_loss)
                        null -> stringResource(R.string.match_result_pending)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = when (record.result) {
                        MatchResult.WIN -> MaterialTheme.colorScheme.primary
                        MatchResult.LOSS -> MaterialTheme.colorScheme.error
                        null -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.weight(1f)
                )

                CompactResultToggle(
                    label = stringResource(R.string.result_win),
                    selected = record.result == MatchResult.WIN,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { onResultClick(MatchResult.WIN) }
                )

                CompactResultToggle(
                    label = stringResource(R.string.result_loss),
                    selected = record.result == MatchResult.LOSS,
                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onErrorContainer,
                    onClick = { onResultClick(MatchResult.LOSS) }
                )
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

@Composable
private fun CompactResultToggle(
    label: String,
    selected: Boolean,
    selectedContainerColor: Color,
    selectedContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = selectedContainerColor,
                contentColor = selectedContentColor
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            shape = MaterialTheme.shapes.small,
            modifier = modifier
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            shape = MaterialTheme.shapes.small,
            modifier = modifier
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
