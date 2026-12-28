package com.kunkka.matchrecord.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.R
import com.kunkka.matchrecord.data.HeroPick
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
    var selectedDetails by remember { mutableStateOf<Pair<MatchRecord, Int>?>(null) }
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
                            onHeroClick = { onEditMatch(record) },
                            onDetailsClick = { selectedDetails = record to (matches.size - index) },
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

        selectedDetails?.let { (record, ordinal) ->
            MatchDetailsDialog(
                record = record,
                ordinal = ordinal,
                onEditClick = {
                    selectedDetails = null
                    onEditMatch(record)
                },
                onDismiss = { selectedDetails = null }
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
    onHeroClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onResultClick: (MatchResult) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerPick = record.currentPlayerPick()
    val playerHeroName = playerPick?.second?.displayName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.player_hero_unmarked)
    val playerSide = playerPick?.first
    var heroMenuExpanded by remember(record.id) { mutableStateOf(false) }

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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = stringResource(R.string.match_ordinal, ordinal),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(modifier = Modifier.weight(1f)) {
                    TextButton(
                        onClick = { heroMenuExpanded = true },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = playerHeroName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    DropdownMenu(
                        expanded = heroMenuExpanded,
                        onDismissRequest = { heroMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.match_details_action)) },
                            onClick = {
                                heroMenuExpanded = false
                                onDetailsClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit_match)) },
                            onClick = {
                                heroMenuExpanded = false
                                onHeroClick()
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
                                heroMenuExpanded = false
                                onDeleteClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.result_win)) },
                            onClick = {
                                heroMenuExpanded = false
                                onResultClick(MatchResult.WIN)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.result_loss)) },
                            onClick = {
                                heroMenuExpanded = false
                                onResultClick(MatchResult.LOSS)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (playerSide != null) {
                    Text(
                        text = stringResource(
                            if (playerSide == TeamSide.RADIANT) {
                                R.string.team_radiant
                            } else {
                                R.string.team_dire
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = timeSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
internal fun MatchDetailsDialog(
    record: MatchRecord,
    ordinal: Int,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit = {}
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        MatchDetailsDialogContent(
            record = record,
            ordinal = ordinal,
            onDismiss = onDismiss,
            onEditClick = onEditClick
        )
    }
}

@Composable
internal fun MatchDetailsDialogContent(
    record: MatchRecord,
    ordinal: Int,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 448.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchDetailsHeader(
                    ordinal = ordinal,
                    onBackClick = onDismiss,
                    onEditClick = onEditClick
                )

                MatchDetailsSummaryCard(record = record)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MatchDetailsTeamCard(
                        side = TeamSide.RADIANT,
                        picks = record.radiantPicks,
                        modifier = Modifier.weight(1f)
                    )
                    MatchDetailsTeamCard(
                        side = TeamSide.DIRE,
                        picks = record.direPicks,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchDetailsHeader(
    ordinal: Int,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val closeDescription = stringResource(R.string.match_details_close_cd)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(32.dp)
                    .semantics { contentDescription = closeDescription }
            ) {
                DetailsBackArrowIcon(tint = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                text = stringResource(R.string.match_details_title, ordinal),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            onClick = onEditClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.primary,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailsEditPencilIcon(tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = stringResource(R.string.edit_match),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MatchDetailsSummaryCard(
    record: MatchRecord,
    modifier: Modifier = Modifier
) {
    val playerPick = record.currentPlayerPick()
    val playerHeroName = playerPick?.second?.displayName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.match_details_unmarked)
    val playerSide = playerPick?.first
    val startTimeText = record.startTime.toDisplayTime()
        .ifBlank { stringResource(R.string.unknown) }
    val endTimeText = record.endTime.toDisplayTime()
        .ifBlank { stringResource(R.string.unknown) }
    val durationText = record.durationMinutes?.let {
        stringResource(R.string.match_duration_minutes, it)
    } ?: stringResource(R.string.unknown)
    val dateText = record.resolveDate().format(MATCH_DATE_DISPLAY_FORMATTER)
    val isFinished = !record.isOngoing || record.result != null

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = playerHeroName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (playerSide != null) {
                        MatchDetailsFactionBadge(side = playerSide)
                    }
                }

                MatchDetailsResultPill(result = record.result)
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                MatchDetailsMetric(
                    label = stringResource(R.string.start_time_label),
                    value = startTimeText,
                    modifier = Modifier.weight(1f)
                )
                MatchDetailsMetric(
                    label = stringResource(R.string.end_time_label),
                    value = endTimeText,
                    modifier = Modifier.weight(1f)
                )
                MatchDetailsMetric(
                    label = stringResource(R.string.duration_label),
                    value = durationText,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontFamily = FontFamily.Monospace,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        if (isFinished) {
                            R.string.match_status_finished
                        } else {
                            R.string.match_status_ongoing
                        }
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MatchDetailsMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MatchDetailsFactionBadge(
    side: TeamSide,
    modifier: Modifier = Modifier
) {
    val containerColor = if (side == TeamSide.RADIANT) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = if (side == TeamSide.RADIANT) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }
    Surface(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = stringResource(
                if (side == TeamSide.RADIANT) R.string.team_radiant else R.string.team_dire
            ),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun MatchDetailsResultPill(
    result: MatchResult?,
    modifier: Modifier = Modifier
) {
    val containerColor = when (result) {
        MatchResult.WIN -> MaterialTheme.colorScheme.primaryContainer
        MatchResult.LOSS -> MaterialTheme.colorScheme.errorContainer
        null -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when (result) {
        MatchResult.WIN -> MaterialTheme.colorScheme.onPrimaryContainer
        MatchResult.LOSS -> MaterialTheme.colorScheme.onErrorContainer
        null -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val textRes = when (result) {
        MatchResult.WIN -> R.string.result_win
        MatchResult.LOSS -> R.string.result_loss
        null -> R.string.match_status_ongoing
    }

    Surface(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        color = containerColor,
        contentColor = contentColor,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (result == MatchResult.WIN) {
                DetailsTrophyIcon(tint = contentColor)
            }
            Text(
                text = stringResource(textRes),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MatchDetailsTeamCard(
    side: TeamSide,
    picks: List<HeroPick>,
    modifier: Modifier = Modifier
) {
    val slotCount = maxOf(5, picks.size)
    val selectedCount = picks.count { it.isSelected }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MatchDetailsFactionBadge(side = side)
                Text(
                    text = stringResource(R.string.team_picks_count, selectedCount),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            for (index in 0 until slotCount) {
                MatchDetailsPickRow(
                    index = index + 1,
                    pick = picks.getOrNull(index) ?: HeroPick()
                )
            }
        }
    }
}

@Composable
private fun MatchDetailsPickRow(
    index: Int,
    pick: HeroPick,
    modifier: Modifier = Modifier
) {
    val isCurrentPlayer = pick.isCurrentPlayer
    val isSelected = pick.isSelected
    val containerColor = when {
        isCurrentPlayer -> MaterialTheme.colorScheme.surfaceContainerHigh
        !isSelected -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val borderColor = if (isCurrentPlayer) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val indexColor = when {
        isCurrentPlayer -> MaterialTheme.colorScheme.primary
        !isSelected -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val nameColor = if (isSelected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.outline
    }
    val displayName = if (isSelected) {
        pick.displayName
    } else {
        stringResource(R.string.match_details_unmarked)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace,
                    fontFeatureSettings = "tnum"
                ),
                color = indexColor,
                maxLines = 1
            )
            Text(
                text = displayName,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = nameColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isCurrentPlayer) {
                Text(
                    text = stringResource(R.string.player_you_tag),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DetailsBackArrowIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(13.dp.toPx(), 8.dp.toPx()),
            end = Offset(3.dp.toPx(), 8.dp.toPx()),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        val chevron = Path().apply {
            moveTo(7.5.dp.toPx(), 3.5.dp.toPx())
            lineTo(3.dp.toPx(), 8.dp.toPx())
            lineTo(7.5.dp.toPx(), 12.5.dp.toPx())
        }
        drawPath(
            path = chevron,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun DetailsEditPencilIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(14.dp)) {
        val body = Path().apply {
            moveTo(2.4.dp.toPx(), 9.3.dp.toPx())
            lineTo(8.5.dp.toPx(), 3.2.dp.toPx())
            lineTo(10.8.dp.toPx(), 5.5.dp.toPx())
            lineTo(4.7.dp.toPx(), 11.6.dp.toPx())
            lineTo(2.0.dp.toPx(), 12.0.dp.toPx())
            close()
        }
        drawPath(path = body, color = tint)
        val cap = Path().apply {
            moveTo(9.3.dp.toPx(), 2.4.dp.toPx())
            lineTo(10.5.dp.toPx(), 1.2.dp.toPx())
            lineTo(12.8.dp.toPx(), 3.5.dp.toPx())
            lineTo(11.6.dp.toPx(), 4.7.dp.toPx())
            close()
        }
        drawPath(path = cap, color = tint)
    }
}

@Composable
private fun DetailsTrophyIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(13.dp)) {
        val w = size.width
        val h = size.height
        val handleStroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val leftHandle = Path().apply {
            moveTo(w * 0.26f, h * 0.22f)
            lineTo(w * 0.11f, h * 0.22f)
            cubicTo(
                w * 0.11f, h * 0.44f,
                w * 0.20f, h * 0.50f,
                w * 0.32f, h * 0.50f
            )
        }
        drawPath(path = leftHandle, color = tint, style = handleStroke)

        val rightHandle = Path().apply {
            moveTo(w * 0.74f, h * 0.22f)
            lineTo(w * 0.89f, h * 0.22f)
            cubicTo(
                w * 0.89f, h * 0.44f,
                w * 0.80f, h * 0.50f,
                w * 0.68f, h * 0.50f
            )
        }
        drawPath(path = rightHandle, color = tint, style = handleStroke)

        val cup = Path().apply {
            moveTo(w * 0.26f, h * 0.14f)
            lineTo(w * 0.74f, h * 0.14f)
            lineTo(w * 0.74f, h * 0.34f)
            cubicTo(
                w * 0.74f, h * 0.53f,
                w * 0.63f, h * 0.62f,
                w * 0.50f, h * 0.62f
            )
            cubicTo(
                w * 0.37f, h * 0.62f,
                w * 0.26f, h * 0.53f,
                w * 0.26f, h * 0.34f
            )
            close()
        }
        drawPath(path = cup, color = tint)

        drawRect(
            color = tint,
            topLeft = Offset(w * 0.44f, h * 0.58f),
            size = Size(w * 0.12f, h * 0.18f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.28f, h * 0.74f),
            size = Size(w * 0.44f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.04f, h * 0.04f)
        )
    }
}

private fun String.toDisplayTime(): String =
    MatchRecord.parseDateTime(this)?.format(MATCH_TIME_DISPLAY_FORMATTER) ?: this

private val MATCH_DATE_DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)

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
