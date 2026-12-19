package com.kunkka.matchrecord.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
        matchOrdinal = vm.matchOrdinal,
        isDurationManual = vm.isDurationManual,
        result = vm.result,
        activePicker = vm.activePicker,
        saving = vm.saving,
        onSlotClick = vm::openHeroPicker,
        onDismissPicker = vm::closeHeroPicker,
        onConfirmHeroPick = vm::updateHeroPick,
        onClearHeroPick = vm::clearHeroPick,
        playerSide = vm.playerSide,
        onSelectPlayerHero = vm::selectPlayerHero,
        onClearPlayerHero = vm::clearPlayerHero,
        onSelectPlayerSide = vm::selectPlayerSide,
        onStartTimeChange = vm::onStartTimeChange,
        onEndTimeChange = vm::onEndTimeChange,
        onSetStartTimeNow = vm::setStartTimeNow,
        onSetEndTimeNow = vm::setEndTimeNow,
        onDurationChange = vm::onDurationChange,
        onResetDurationAuto = vm::resetDurationToAuto,
        onSelectResult = vm::selectResult,
        onSaveClick = vm::saveMatch,
        onResetClick = { vm.resetForm() },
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
    matchOrdinal: Int? = null,
    activePicker: HeroPickerTarget? = null,
    saving: Boolean = false,
    playerSide: TeamSide = TeamSide.RADIANT,
    onSlotClick: (TeamSide, Int) -> Unit = { _, _ -> },
    onDismissPicker: () -> Unit = {},
    onConfirmHeroPick: (TeamSide, Int, Hero?, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    onClearHeroPick: (TeamSide, Int) -> Unit = { _, _ -> },
    onSelectPlayerHero: (Hero?, String) -> Unit = { _, _ -> },
    onClearPlayerHero: () -> Unit = {},
    onSelectPlayerSide: (TeamSide) -> Unit = {},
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
                title = {
                    Text(
                        if (matchOrdinal != null) {
                            stringResource(R.string.match_game_title, matchOrdinal)
                        } else {
                            stringResource(R.string.match_record_editor_title)
                        }
                    )
                },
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

            val currentPlayerPick = (radiantPicks + direPicks).firstOrNull { it.isCurrentPlayer }
            PlayerHeroSelector(
                heroes = heroes,
                selectedHeroName = currentPlayerPick?.displayName.orEmpty(),
                side = playerSide,
                onSelectHero = onSelectPlayerHero,
                onSelectSide = onSelectPlayerSide,
                onClear = onClearPlayerHero
            )

            val pickedHeroIds = (radiantPicks + direPicks).mapNotNull { it.hero?.id }.toSet()
            TeamDraftSection(
                title = stringResource(R.string.team_radiant),
                side = TeamSide.RADIANT,
                badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                picks = radiantPicks,
                heroes = heroes,
                pickedHeroIds = pickedHeroIds,
                activePicker = activePicker,
                onSlotClick = { index -> onSlotClick(TeamSide.RADIANT, index) },
                onDismissPicker = onDismissPicker,
                onConfirmHeroPick = onConfirmHeroPick,
                onClearHeroPick = onClearHeroPick
            )

            TeamDraftSection(
                title = stringResource(R.string.team_dire),
                side = TeamSide.DIRE,
                badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                picks = direPicks,
                heroes = heroes,
                pickedHeroIds = pickedHeroIds,
                activePicker = activePicker,
                onSlotClick = { index -> onSlotClick(TeamSide.DIRE, index) },
                onDismissPicker = onDismissPicker,
                onConfirmHeroPick = onConfirmHeroPick,
                onClearHeroPick = onClearHeroPick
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerHeroSelector(
    heroes: List<Hero>,
    selectedHeroName: String,
    side: TeamSide,
    onSelectHero: (Hero?, String) -> Unit,
    onSelectSide: (TeamSide) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember(selectedHeroName) { mutableStateOf(selectedHeroName) }
    var isSelecting by remember(selectedHeroName) { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val filteredHeroes = remember(heroes, query) {
        HeroSearchMatcher.filter(heroes, query)
    }

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NoSuggestionsTextInput {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it && heroes.isNotEmpty() }
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { input ->
                            query = HeroSearchMatcher.trimLeft(input)
                            expanded = heroes.isNotEmpty()
                        },
                        singleLine = true,
                        keyboardOptions = HeroSearchKeyboardOptions,
                        label = { Text(stringResource(R.string.player_hero_label)) },
                        placeholder = {
                            Text(
                                stringResource(
                                    if (heroes.isEmpty()) R.string.fetch_data_first else R.string.select_hero
                                )
                            )
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) isSelecting = true
                            }
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded && filteredHeroes.isNotEmpty(),
                        onDismissRequest = { expanded = false }
                    ) {
                        filteredHeroes.forEach { hero ->
                            DropdownMenuItem(
                                text = { Text(hero.name) },
                                onClick = {
                                    query = hero.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            if (isSelecting) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            onClear()
                            query = ""
                            expanded = false
                            isSelecting = false
                        }
                    ) {
                        Text(stringResource(R.string.action_clear))
                    }
                    TextButton(
                        onClick = {
                            query = selectedHeroName
                            expanded = false
                            isSelecting = false
                        }
                    ) {
                        Text(stringResource(R.string.action_cancel))
                    }
                    TextButton(
                        onClick = {
                            if (query.isNotBlank()) {
                                val hero = heroes.firstOrNull {
                                    it.name.equals(query.trimEnd(), ignoreCase = true)
                                }
                                onSelectHero(hero, query)
                            }
                            expanded = false
                            isSelecting = false
                        },
                        enabled = query.isNotBlank()
                    ) {
                        Text(stringResource(R.string.action_confirm))
                    }
                }
            }

            Text(
                text = stringResource(R.string.player_side_label),
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (side == TeamSide.RADIANT) {
                    FilledTonalButton(
                        onClick = { onSelectSide(TeamSide.RADIANT) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.team_radiant))
                    }
                } else {
                    OutlinedButton(
                        onClick = { onSelectSide(TeamSide.RADIANT) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.team_radiant))
                    }
                }

                if (side == TeamSide.DIRE) {
                    FilledTonalButton(
                        onClick = { onSelectSide(TeamSide.DIRE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.team_dire))
                    }
                } else {
                    OutlinedButton(
                        onClick = { onSelectSide(TeamSide.DIRE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.team_dire))
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamDraftSection(
    title: String,
    side: TeamSide,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    picks: List<HeroPick>,
    heroes: List<Hero>,
    pickedHeroIds: Set<String>,
    activePicker: HeroPickerTarget?,
    onSlotClick: (Int) -> Unit,
    onDismissPicker: () -> Unit,
    onConfirmHeroPick: (TeamSide, Int, Hero?, String, Boolean) -> Unit,
    onClearHeroPick: (TeamSide, Int) -> Unit,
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
                        pickerTarget = HeroPickerTarget(side, index),
                        isEditing = activePicker == HeroPickerTarget(side, index),
                        heroes = heroes,
                        pickedHeroIds = pickedHeroIds - setOfNotNull(pick.hero?.id),
                        onClick = { onSlotClick(index) },
                        onDismissPicker = onDismissPicker,
                        onConfirm = { hero, customName ->
                            onConfirmHeroPick(side, index, hero, customName, pick.isCurrentPlayer)
                        },
                        onClear = { onClearHeroPick(side, index) }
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
    pickerTarget: HeroPickerTarget,
    isEditing: Boolean,
    heroes: List<Hero>,
    pickedHeroIds: Set<String>,
    onClick: () -> Unit,
    onDismissPicker: () -> Unit,
    onConfirm: (Hero?, String) -> Unit,
    onClear: () -> Unit,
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
        if (isEditing) {
            HeroSlotPicker(
                slotNumber = slotNumber,
                pickerTarget = pickerTarget,
                initialPick = pick,
                heroes = heroes,
                pickedHeroIds = pickedHeroIds,
                onDismiss = onDismissPicker,
                onConfirm = onConfirm,
                onClear = onClear,
                modifier = Modifier.weight(1f)
            )
        } else {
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
                            text = if (pick.isSelected) pick.displayName else "",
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeroSlotPicker(
    slotNumber: Int,
    pickerTarget: HeroPickerTarget,
    initialPick: HeroPick,
    heroes: List<Hero>,
    pickedHeroIds: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (Hero?, String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember(pickerTarget, initialPick) { mutableStateOf(initialPick.displayName) }
    var selectedHero by remember(pickerTarget, initialPick) { mutableStateOf(initialPick.hero) }
    var expanded by remember(pickerTarget) { mutableStateOf(true) }
    val filteredHeroes = remember(heroes, query) {
        HeroSearchMatcher.filter(heroes, query)
    }

    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.hero_slot_label, slotNumber),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            NoSuggestionsTextInput {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { input ->
                            query = HeroSearchMatcher.trimLeft(input)
                            selectedHero = heroes.firstOrNull {
                                it.name.equals(query.trimEnd(), ignoreCase = true)
                            }
                            expanded = true
                        },
                        singleLine = true,
                        keyboardOptions = HeroSearchKeyboardOptions,
                        label = { Text(stringResource(R.string.search_or_enter_hero)) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded && filteredHeroes.isNotEmpty(),
                        onDismissRequest = { expanded = false }
                    ) {
                        filteredHeroes.forEach { hero ->
                            val isPickedElsewhere = hero.id in pickedHeroIds
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(hero.name)
                                        if (isPickedElsewhere) {
                                            Text(
                                                text = stringResource(R.string.already_picked_tag),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                enabled = !isPickedElsewhere,
                                onClick = {
                                    selectedHero = hero
                                    query = hero.name
                                    onConfirm(hero, hero.name)
                                }
                            )
                        }
                    }
                }
            }

            if (heroes.isNotEmpty() && filteredHeroes.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_matching_heroes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClear) {
                    Text(stringResource(R.string.action_clear))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel))
                }
                TextButton(
                    onClick = { onConfirm(selectedHero, query) },
                    enabled = query.isNotBlank()
                ) {
                    Text(stringResource(R.string.action_confirm))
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
