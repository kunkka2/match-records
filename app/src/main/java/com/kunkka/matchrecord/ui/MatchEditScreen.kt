package com.kunkka.matchrecord.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.R
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroPick
import com.kunkka.matchrecord.data.HeroSearchMatcher
import com.kunkka.matchrecord.data.MatchResult
import com.kunkka.matchrecord.data.TeamSide

// Stateful screen used by MainActivity.
@Composable
fun MatchEditScreen(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onOpenHeroData: (() -> Unit)? = null,
    vm: MatchEditViewModel = viewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(vm.status) {
        val message = vm.status
        if (message.isNotBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            vm.clearStatus()
        }
    }

    MatchEditScreenContent(
        heroes = vm.heroes,
        radiantPicks = vm.radiantPicks,
        direPicks = vm.direPicks,
        startTime = vm.startTime,
        endTime = vm.endTime,
        durationInput = vm.durationInput,
        isDurationManual = vm.isDurationManual,
        result = vm.result,
        activePicker = vm.activePicker,
        saving = vm.saving,
        onSlotClick = vm::openHeroPicker,
        onDismissPicker = vm::closeHeroPicker,
        onConfirmHeroPick = vm::updateHeroPick,
        onClearHeroPick = vm::clearHeroPick,
        onStartTimeChange = vm::onStartTimeChange,
        onEndTimeChange = vm::onEndTimeChange,
        onSetStartTimeNow = vm::setStartTimeNow,
        onSetEndTimeNow = vm::setEndTimeNow,
        onDurationChange = vm::onDurationChange,
        onResetDurationAuto = vm::resetDurationToAuto,
        onSelectResult = vm::selectResult,
        onSaveClick = vm::saveMatch,
        onResetClick = vm::resetForm,
        onBackClick = onBackClick,
        onOpenHeroData = onOpenHeroData,
        modifier = modifier
    )
}

// Stateless UI shared by the screen and screenshot previews.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchEditScreenContent(
    heroes: List<Hero>,
    radiantPicks: List<HeroPick>,
    direPicks: List<HeroPick>,
    startTime: String,
    endTime: String,
    durationInput: String,
    isDurationManual: Boolean,
    result: MatchResult?,
    modifier: Modifier = Modifier,
    activePicker: HeroPickerTarget? = null,
    saving: Boolean = false,
    onSlotClick: (TeamSide, Int) -> Unit = { _, _ -> },
    onDismissPicker: () -> Unit = {},
    onConfirmHeroPick: (TeamSide, Int, Hero?, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    onClearHeroPick: (TeamSide, Int) -> Unit = { _, _ -> },
    onStartTimeChange: (String) -> Unit = {},
    onEndTimeChange: (String) -> Unit = {},
    onSetStartTimeNow: () -> Unit = {},
    onSetEndTimeNow: () -> Unit = {},
    onDurationChange: (String) -> Unit = {},
    onResetDurationAuto: () -> Unit = {},
    onSelectResult: (MatchResult) -> Unit = {},
    onSaveClick: () -> Unit = {},
    onResetClick: () -> Unit = {},
    onBackClick: (() -> Unit)? = null,
    onOpenHeroData: (() -> Unit)? = null
) {
    val validation = remember(startTime, endTime, durationInput) {
        MatchEditViewModel.validateMatchTiming(startTime, endTime, durationInput)
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.match_record_editor_title)) },
                navigationIcon = {
                    if (onBackClick != null) {
                        TopBarBackButton(onClick = onBackClick)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionHeader(
                title = stringResource(R.string.section_hero_draft),
                subtitle = stringResource(R.string.section_hero_draft_hint)
            )

            if (heroes.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.no_cached_heroes_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        if (onOpenHeroData != null) {
                            TextButton(onClick = onOpenHeroData) {
                                Text(stringResource(R.string.open_hero_data))
                            }
                        }
                    }
                }
            }

            TeamDraftSection(
                title = stringResource(R.string.team_radiant),
                badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                picks = radiantPicks,
                onSlotClick = { index -> onSlotClick(TeamSide.RADIANT, index) }
            )

            TeamDraftSection(
                title = stringResource(R.string.team_dire),
                badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                picks = direPicks,
                onSlotClick = { index -> onSlotClick(TeamSide.DIRE, index) }
            )

            MatchTimingSection(
                startTime = startTime,
                endTime = endTime,
                durationInput = durationInput,
                isDurationManual = isDurationManual,
                validation = validation,
                onStartTimeChange = onStartTimeChange,
                onEndTimeChange = onEndTimeChange,
                onSetStartTimeNow = onSetStartTimeNow,
                onSetEndTimeNow = onSetEndTimeNow,
                onDurationChange = onDurationChange,
                onResetDurationAuto = onResetDurationAuto
            )

            MatchResultSection(
                result = result,
                onSelectResult = onSelectResult
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onResetClick,
                    enabled = !saving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.reset_match_form))
                }
                Button(
                    onClick = onSaveClick,
                    enabled = !saving,
                    modifier = Modifier.weight(2f)
                ) {
                    Text(stringResource(R.string.save_match_record))
                }
            }
        }
    }

    if (activePicker != null) {
        val picks = if (activePicker.side == TeamSide.RADIANT) radiantPicks else direPicks
        val currentPick = picks.getOrElse(activePicker.index) { HeroPick() }
        val pickedHeroIds = (radiantPicks + direPicks)
            .mapNotNull { it.hero?.id }
            .toSet() - setOfNotNull(currentPick.hero?.id)

        HeroPickerDialog(
            side = activePicker.side,
            slotIndex = activePicker.index,
            heroes = heroes,
            initialPick = currentPick,
            pickedHeroIds = pickedHeroIds,
            onDismiss = onDismissPicker,
            onClear = { onClearHeroPick(activePicker.side, activePicker.index) },
            onConfirm = { hero, customName, isCurrentPlayer ->
                onConfirmHeroPick(
                    activePicker.side,
                    activePicker.index,
                    hero,
                    customName,
                    isCurrentPlayer
                )
            }
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TeamDraftSection(
    title: String,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    picks: List<HeroPick>,
    onSlotClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCount = picks.count { it.isSelected }
    var expanded by remember(title) { mutableStateOf(true) }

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
                Surface(
                    color = badgeContainerColor,
                    contentColor = badgeContentColor,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.team_picks_count, selectedCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TextButton(onClick = { expanded = !expanded }) {
                    Text(
                        stringResource(
                            if (expanded) R.string.collapse_team else R.string.expand_team
                        )
                    )
                }
            }

            if (expanded) {
                HorizontalDivider()

                picks.forEachIndexed { index, pick ->
                    HeroSlotRow(
                        slotNumber = index + 1,
                        pick = pick,
                        onClick = { onSlotClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSlotRow(
    slotNumber: Int,
    pick: HeroPick,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPlayer = pick.isCurrentPlayer
    val borderColor = if (isPlayer) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val containerColor = if (isPlayer) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, borderColor),
            color = containerColor,
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.hero_slot_label, slotNumber),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (pick.isSelected) {
                            pick.displayName
                        } else {
                            ""
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun HeroPickerDialog(
    side: TeamSide,
    slotIndex: Int,
    heroes: List<Hero>,
    initialPick: HeroPick,
    pickedHeroIds: Set<String>,
    onDismiss: () -> Unit,
    onClear: () -> Unit,
    onConfirm: (Hero?, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = onDismiss) {
        HeroPickerCard(
            side = side,
            slotIndex = slotIndex,
            heroes = heroes,
            initialPick = initialPick,
            pickedHeroIds = pickedHeroIds,
            onDismiss = onDismiss,
            onClear = onClear,
            onConfirm = onConfirm,
            modifier = modifier
        )
    }
}

@Composable
fun HeroPickerCard(
    side: TeamSide,
    slotIndex: Int,
    heroes: List<Hero>,
    initialPick: HeroPick,
    pickedHeroIds: Set<String>,
    onDismiss: () -> Unit,
    onClear: () -> Unit,
    onConfirm: (Hero?, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember(initialPick) { mutableStateOf(initialPick.displayName) }
    var selectedHero by remember(initialPick) { mutableStateOf(initialPick.hero) }
    var isCurrentPlayer by remember(initialPick) { mutableStateOf(initialPick.isCurrentPlayer) }

    val filteredHeroes = remember(heroes, query) {
        HeroSearchMatcher.filter(heroes, query)
    }
    val sideName = stringResource(
        if (side == TeamSide.RADIANT) R.string.team_radiant else R.string.team_dire
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(500.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sideName,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = stringResource(R.string.action_confirm),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .clickable(
                            role = Role.Button,
                            onClick = { onConfirm(selectedHero, query, isCurrentPlayer) }
                        )
                )
            }

            NoSuggestionsTextInput {
                OutlinedTextField(
                    value = query,
                    onValueChange = { input ->
                        val normalized = HeroSearchMatcher.trimLeft(input)
                        query = normalized
                        selectedHero = heroes.firstOrNull {
                            it.name.equals(normalized.trimEnd(), ignoreCase = true)
                        }
                    },
                    label = { Text(stringResource(R.string.search_or_enter_hero)) },
                    singleLine = true,
                    keyboardOptions = HeroSearchKeyboardOptions,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (heroes.isNotEmpty()) {
                    HorizontalDivider()
                    if (filteredHeroes.isEmpty()) {
                        Text(
                            text = stringResource(R.string.no_matching_heroes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(filteredHeroes, key = { it.id }) { hero ->
                                val isSelected = selectedHero?.id == hero.id
                                val isPickedElsewhere = hero.id in pickedHeroIds
                                Surface(
                                    onClick = {
                                        selectedHero = hero
                                        query = hero.name
                                    },
                                    shape = MaterialTheme.shapes.small,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = hero.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) {
                                                FontWeight.SemiBold
                                            } else {
                                                FontWeight.Normal
                                            },
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        if (isPickedElsewhere) {
                                            Text(
                                                text = stringResource(R.string.already_picked_tag),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isCurrentPlayer = !isCurrentPlayer }
            ) {
                Checkbox(
                    checked = isCurrentPlayer,
                    onCheckedChange = { isCurrentPlayer = it }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.confirm_current_player),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        query = ""
                        selectedHero = null
                        isCurrentPlayer = false
                        onClear()
                    }
                ) {
                    Text(stringResource(R.string.action_clear))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        }
    }
}

@Composable
private fun MatchTimingSection(
    startTime: String,
    endTime: String,
    durationInput: String,
    isDurationManual: Boolean,
    validation: MatchTimingValidation,
    onStartTimeChange: (String) -> Unit,
    onEndTimeChange: (String) -> Unit,
    onSetStartTimeNow: () -> Unit,
    onSetEndTimeNow: () -> Unit,
    onDurationChange: (String) -> Unit,
    onResetDurationAuto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionHeader(title = stringResource(R.string.section_match_timing))

        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimeInputRow(
                    value = startTime,
                    label = stringResource(R.string.start_time_label),
                    errorText = if (validation.isStartInvalid) {
                        stringResource(R.string.invalid_time_format_error)
                    } else {
                        null
                    },
                    onValueChange = onStartTimeChange,
                    onNowClick = onSetStartTimeNow
                )

                TimeInputRow(
                    value = endTime,
                    label = stringResource(R.string.end_time_label),
                    errorText = when {
                        validation.isEndInvalid -> stringResource(R.string.invalid_time_format_error)
                        validation.isEndBeforeStart -> stringResource(R.string.end_before_start_error)
                        else -> null
                    },
                    onValueChange = onEndTimeChange,
                    onNowClick = onSetEndTimeNow
                )

                val durationSupporting = when {
                    validation.isDurationInvalid -> stringResource(R.string.invalid_duration_error)
                    isDurationManual -> stringResource(R.string.duration_manual_helper)
                    validation.computedDurationMinutes != null -> stringResource(
                        R.string.duration_auto_helper,
                        validation.computedDurationMinutes
                    )
                    else -> null
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = durationInput,
                        onValueChange = onDurationChange,
                        label = { Text(stringResource(R.string.duration_label)) },
                        placeholder = { Text(stringResource(R.string.duration_placeholder)) },
                        singleLine = true,
                        isError = validation.isDurationInvalid,
                        supportingText = durationSupporting?.let { msg ->
                            { Text(msg) }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )

                    if (isDurationManual) {
                        TextButton(onClick = onResetDurationAuto) {
                            Text(stringResource(R.string.duration_auto_reset))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeInputRow(
    value: String,
    label: String,
    errorText: String?,
    onValueChange: (String) -> Unit,
    onNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(stringResource(R.string.time_input_placeholder)) },
            singleLine = true,
            isError = errorText != null,
            supportingText = errorText?.let { msg ->
                { Text(msg) }
            },
            modifier = Modifier.weight(1f)
        )

        FilledTonalButton(onClick = onNowClick) {
            Text(stringResource(R.string.use_current_time))
        }
    }
}

@Composable
private fun MatchResultSection(
    result: MatchResult?,
    onSelectResult: (MatchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionHeader(title = stringResource(R.string.section_match_result))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ResultOptionButton(
                label = stringResource(R.string.result_win),
                selected = result == MatchResult.WIN,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = { onSelectResult(MatchResult.WIN) },
                modifier = Modifier.weight(1f)
            )

            ResultOptionButton(
                label = stringResource(R.string.result_loss),
                selected = result == MatchResult.LOSS,
                selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                selectedContentColor = MaterialTheme.colorScheme.onErrorContainer,
                onClick = { onSelectResult(MatchResult.LOSS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ResultOptionButton(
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
            shape = MaterialTheme.shapes.medium,
            modifier = modifier
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = MaterialTheme.shapes.medium,
            modifier = modifier
        ) {
            Text(text = label)
        }
    }
}
