package com.kunkka.matchrecord.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.R
import java.time.LocalDate
import java.time.YearMonth

// Stateful screen used by MainActivity.
@Composable
fun MatchCalendarScreen(
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    vm: MatchCalendarViewModel = viewModel()
) {
    val currentMonth = YearMonth.now()
    val todayDate = LocalDate.now()
    val context = LocalContext.current

    LaunchedEffect(vm.status) {
        val message = vm.status
        if (message.isNotBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            vm.clearStatus()
        }
    }

    MatchCalendarScreenContent(
        displayedMonth = vm.displayedMonth,
        currentMonth = currentMonth,
        todayDate = todayDate,
        dayStatsByDate = vm.dayStatsByDate,
        monthSummary = vm.monthSummary,
        loading = vm.loading,
        onSelectThisMonth = vm::selectThisMonth,
        onSelectLastMonth = vm::selectLastMonth,
        onPreviousMonth = vm::previousMonth,
        onNextMonth = vm::nextMonth,
        onDayClick = onDayClick,
        modifier = modifier
    )
}

// Stateless UI shared by the screen and screenshot previews.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchCalendarScreenContent(
    displayedMonth: YearMonth,
    currentMonth: YearMonth,
    todayDate: LocalDate,
    dayStatsByDate: Map<LocalDate, CalendarDayStats>,
    monthSummary: CalendarMonthSummary,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    onSelectThisMonth: () -> Unit = {},
    onSelectLastMonth: () -> Unit = {},
    onPreviousMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {},
    onDayClick: (LocalDate) -> Unit = {}
) {
    val weeks = remember(displayedMonth) {
        MatchCalendarViewModel.buildMonthCalendarWeeks(displayedMonth)
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.match_calendar_title)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            MonthSelectorCard(
                displayedMonth = displayedMonth,
                currentMonth = currentMonth,
                monthSummary = monthSummary,
                onSelectThisMonth = onSelectThisMonth,
                onSelectLastMonth = onSelectLastMonth,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth
            )

            Text(
                text = stringResource(R.string.calendar_legend),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            CalendarGridCard(
                weeks = weeks,
                todayDate = todayDate,
                dayStatsByDate = dayStatsByDate,
                onDayClick = onDayClick
            )
        }
    }
}

@Composable
private fun MonthSelectorCard(
    displayedMonth: YearMonth,
    currentMonth: YearMonth,
    monthSummary: CalendarMonthSummary,
    onSelectThisMonth: () -> Unit,
    onSelectLastMonth: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lastMonth = currentMonth.minusMonths(1)
    val monthLabel = displayedMonth.format(MatchCalendarViewModel.MONTH_FORMATTER)

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = displayedMonth == currentMonth,
                    onClick = onSelectThisMonth,
                    label = { Text(stringResource(R.string.calendar_this_month)) }
                )
                FilterChip(
                    selected = displayedMonth == lastMonth,
                    onClick = onSelectLastMonth,
                    label = { Text(stringResource(R.string.calendar_last_month)) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviousMonth,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(stringResource(R.string.calendar_prev_month))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(
                            R.string.calendar_month_summary,
                            monthSummary.total,
                            monthSummary.wins,
                            monthSummary.losses
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedButton(
                    onClick = onNextMonth,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(stringResource(R.string.calendar_next_month))
                }
            }
        }
    }
}

@Composable
private fun CalendarGridCard(
    weeks: List<List<LocalDate?>>,
    todayDate: LocalDate,
    dayStatsByDate: Map<LocalDate, CalendarDayStats>,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val weekdayLabels = listOf(
        stringResource(R.string.calendar_weekday_mon),
        stringResource(R.string.calendar_weekday_tue),
        stringResource(R.string.calendar_weekday_wed),
        stringResource(R.string.calendar_weekday_thu),
        stringResource(R.string.calendar_weekday_fri),
        stringResource(R.string.calendar_weekday_sat),
        stringResource(R.string.calendar_weekday_sun)
    )

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                weekdayLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider()

            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    week.forEach { date ->
                        if (date == null) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                            )
                        } else {
                            CalendarDayCell(
                                date = date,
                                isToday = date == todayDate,
                                stats = dayStatsByDate[date],
                                onClick = { onDayClick(date) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    isToday: Boolean,
    stats: CalendarDayStats?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasMatches = stats != null && stats.total > 0
    val borderColor = when {
        isToday -> MaterialTheme.colorScheme.primary
        hasMatches -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val containerColor = when {
        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        hasMatches -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(if (isToday) 1.5.dp else 1.dp, borderColor),
        color = containerColor,
        modifier = modifier.heightIn(min = 68.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 2.dp, vertical = 6.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isToday || hasMatches) FontWeight.Bold else FontWeight.Medium,
                color = if (isToday) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )

            if (stats != null && stats.total > 0) {
                Text(
                    text = stringResource(R.string.calendar_day_matches, stats.total),
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.calendar_day_wins, stats.wins),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = stringResource(R.string.calendar_day_losses, stats.losses),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
