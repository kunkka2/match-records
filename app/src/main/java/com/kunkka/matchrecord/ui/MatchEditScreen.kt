package com.kunkka.matchrecord.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.R
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroPick
import com.kunkka.matchrecord.data.HeroSearchMatcher
import com.kunkka.matchrecord.data.MatchResult
import com.kunkka.matchrecord.data.TeamSide
import java.time.LocalDate

private val EditorCardShape = RoundedCornerShape(14.dp)
private val InnerFieldShape = RoundedCornerShape(8.dp)
private val SideToggleShape = RoundedCornerShape(10.dp)
private val SideOptionShape = RoundedCornerShape(7.dp)
private val TeamBadgeShape = RoundedCornerShape(6.dp)
private val SlotShape = RoundedCornerShape(8.dp)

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
        onSwapTeams = vm::swapTeams,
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
    onSwapTeams: () -> Unit = {},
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
    val cardBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    val cardColors = CardDefaults.outlinedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    )
    val resetDescription = stringResource(R.string.reset_match_form)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Text(
                        text = if (matchOrdinal != null) {
                            stringResource(R.string.match_game_title, matchOrdinal)
                        } else {
                            stringResource(R.string.match_record_editor_title)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        TopBarBackButton(onClick = onBackClick)
                    }
                },
                actions = {
                    IconButton(
                        onClick = onResetClick,
                        enabled = !saving,
                        modifier = Modifier.semantics { contentDescription = resetDescription }
                    ) {
                        ResetActionIcon(
                            tint = if (saving) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    Button(
                        onClick = onSaveClick,
                        enabled = !saving,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .height(34.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            CheckActionIcon(tint = LocalContentColor.current)
                            Text(
                                text = stringResource(R.string.save_action),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
            PlayerHeroSelectorCard(
                heroes = heroes,
                selectedHeroName = currentPlayerPick?.displayName.orEmpty(),
                side = playerSide,
                borderColor = cardBorderColor,
                cardColors = cardColors,
                onSelectHero = onSelectPlayerHero,
                onSelectSide = onSelectPlayerSide,
                onClear = onClearPlayerHero
            )

            val pickedHeroIds = (radiantPicks + direPicks).mapNotNull { it.hero?.id }.toSet()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TeamDraftCard(
                    title = stringResource(R.string.team_radiant),
                    side = TeamSide.RADIANT,
                    badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    picks = radiantPicks,
                    activePicker = activePicker,
                    borderColor = cardBorderColor,
                    cardColors = cardColors,
                    onSlotClick = { index -> onSlotClick(TeamSide.RADIANT, index) },
                    modifier = Modifier.weight(1f)
                )

                TeamDraftCard(
                    title = stringResource(R.string.team_dire),
                    side = TeamSide.DIRE,
                    badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    picks = direPicks,
                    activePicker = activePicker,
                    borderColor = cardBorderColor,
                    cardColors = cardColors,
                    onSlotClick = { index -> onSlotClick(TeamSide.DIRE, index) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (activePicker != null) {
                val targetPicks = if (activePicker.side == TeamSide.RADIANT) {
                    radiantPicks
                } else {
                    direPicks
                }
                val initialPick = targetPicks.getOrNull(activePicker.index) ?: HeroPick()
                val sideTitle = stringResource(
                    if (activePicker.side == TeamSide.RADIANT) {
                        R.string.team_radiant
                    } else {
                        R.string.team_dire
                    }
                )
                HeroSlotPickerCard(
                    sideTitle = sideTitle,
                    slotNumber = activePicker.index + 1,
                    pickerTarget = activePicker,
                    initialPick = initialPick,
                    heroes = heroes,
                    pickedHeroIds = pickedHeroIds - setOfNotNull(initialPick.hero?.id),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    cardColors = cardColors,
                    onDismiss = onDismissPicker,
                    onConfirm = { hero, customName ->
                        onConfirmHeroPick(
                            activePicker.side,
                            activePicker.index,
                            hero,
                            customName,
                            initialPick.isCurrentPlayer
                        )
                    },
                    onClear = { onClearHeroPick(activePicker.side, activePicker.index) }
                )
            }

            MatchTimingCard(
                startTime = startTime,
                endTime = endTime,
                durationInput = durationInput,
                isDurationManual = isDurationManual,
                validation = validation,
                borderColor = cardBorderColor,
                cardColors = cardColors,
                onStartTimeChange = onStartTimeChange,
                onEndTimeChange = onEndTimeChange,
                onSetStartTimeNow = onSetStartTimeNow,
                onSetEndTimeNow = onSetEndTimeNow,
                onDurationChange = onDurationChange,
                onResetDurationAuto = onResetDurationAuto
            )

            MatchResultCard(
                result = result,
                borderColor = cardBorderColor,
                cardColors = cardColors,
                onSelectResult = onSelectResult
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                ResultOptionButton(
                    label = stringResource(R.string.swap_teams),
                    selected = false,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onSwapTeams
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerHeroSelectorCard(
    heroes: List<Hero>,
    selectedHeroName: String,
    side: TeamSide,
    borderColor: Color,
    cardColors: androidx.compose.material3.CardColors,
    onSelectHero: (Hero?, String) -> Unit,
    onSelectSide: (TeamSide) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditing by remember { mutableStateOf(false) }
    var query by remember(selectedHeroName) { mutableStateOf(selectedHeroName) }
    var expanded by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    var filteredHeroes by remember(heroes, selectedHeroName) {
        mutableStateOf(HeroSearchMatcher.filter(heroes, selectedHeroName))
    }
    val hasHero = selectedHeroName.isNotBlank()

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = EditorCardShape,
        border = BorderStroke(1.dp, borderColor),
        colors = cardColors
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(InnerFieldShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(
                            width = 1.dp,
                            color = if (isEditing) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                            },
                            shape = InnerFieldShape
                        )
                        .clickable {
                            val opening = !isEditing
                            query = selectedHeroName
                            filteredHeroes = HeroSearchMatcher.filter(heroes, selectedHeroName)
                            isEditing = opening
                            expanded = opening && heroes.isNotEmpty()
                        }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PersonOutlineIcon(tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (hasHero) {
                            selectedHeroName
                        } else {
                            stringResource(R.string.pick_hero_placeholder)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (hasHero) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (hasHero) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    EditPencilIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                SideSegmentedToggle(
                    selectedSide = side,
                    onSelectSide = onSelectSide
                )
            }

            if (isEditing) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NoSuggestionsTextInput {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = it }
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { input ->
                                    val updatedQuery = HeroSearchMatcher.trimLeft(input)
                                    val isDeleting = updatedQuery.length < query.length
                                    query = updatedQuery
                                    val suggestions = HeroSearchMatcher.filter(heroes, updatedQuery)
                                    if (suggestions != filteredHeroes) {
                                        filteredHeroes = suggestions
                                    }
                                    // 删除时不强制重新展开菜单，避免与删除操作争抢焦点
                                    if (!isDeleting) {
                                        expanded = heroes.isNotEmpty()
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = HeroSearchKeyboardOptions,
                                label = { Text(stringResource(R.string.player_hero_label)) },
                                placeholder = {
                                    Text(
                                        stringResource(
                                            if (heroes.isEmpty()) {
                                                R.string.fetch_data_first
                                            } else {
                                                R.string.select_hero
                                            }
                                        )
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                },
                                modifier = Modifier
                                    .focusRequester(focusRequester)
                                    .menuAnchor(MenuAnchorType.PrimaryEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expanded && filteredHeroes.isNotEmpty(),
                                onDismissRequest = {}
                            ) {
                                filteredHeroes.forEach { hero ->
                                    DropdownMenuItem(
                                        text = { Text(hero.name) },
                                        onClick = {
                                            query = hero.name
                                            expanded = false
                                            isEditing = false
                                            onSelectHero(hero, hero.name)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                onClear()
                                query = ""
                                expanded = false
                                isEditing = false
                            }
                        ) {
                            Text(stringResource(R.string.action_clear))
                        }
                        TextButton(
                            onClick = {
                                query = selectedHeroName
                                expanded = false
                                isEditing = false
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
                                isEditing = false
                            },
                            enabled = query.isNotBlank()
                        ) {
                            Text(stringResource(R.string.action_confirm))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideSegmentedToggle(
    selectedSide: TeamSide,
    onSelectSide: (TeamSide) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(38.dp),
        shape = SideToggleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SideToggleOption(
                label = stringResource(R.string.team_radiant),
                selected = selectedSide == TeamSide.RADIANT,
                onClick = { onSelectSide(TeamSide.RADIANT) }
            )
            SideToggleOption(
                label = stringResource(R.string.team_dire),
                selected = selectedSide == TeamSide.DIRE,
                onClick = { onSelectSide(TeamSide.DIRE) }
            )
        }
    }
}

@Composable
private fun SideToggleOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .clip(SideOptionShape)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun TeamDraftCard(
    title: String,
    side: TeamSide,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    picks: List<HeroPick>,
    activePicker: HeroPickerTarget?,
    borderColor: Color,
    cardColors: androidx.compose.material3.CardColors,
    onSlotClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCount = picks.count { it.isSelected }

    OutlinedCard(
        modifier = modifier,
        shape = EditorCardShape,
        border = BorderStroke(1.dp, borderColor),
        colors = cardColors
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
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
                    shape = TeamBadgeShape
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.team_picks_count, selectedCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                picks.forEachIndexed { index, pick ->
                    CompactHeroSlotRow(
                        slotNumber = index + 1,
                        pick = pick,
                        isEditing = activePicker == HeroPickerTarget(side, index),
                        onClick = { onSlotClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactHeroSlotRow(
    slotNumber: Int,
    pick: HeroPick,
    isEditing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPlayer = pick.isCurrentPlayer
    val highlighted = isPlayer || isEditing
    val borderColor = when {
        highlighted -> MaterialTheme.colorScheme.primary
        pick.isSelected -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    }
    val containerColor = when {
        isPlayer -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        isEditing -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f)
        pick.isSelected -> MaterialTheme.colorScheme.surfaceContainer
        else -> Color.Transparent
    }
    val numberColor = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(
            alpha = if (pick.isSelected) 0.9f else 0.6f
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 32.dp)
            .clip(SlotShape)
            .background(containerColor)
            .border(
                width = if (highlighted) 1.25.dp else 1.dp,
                color = borderColor,
                shape = SlotShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = slotNumber.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
            color = numberColor
        )
        Text(
            text = if (pick.isSelected) {
                pick.displayName
            } else {
                stringResource(R.string.pick_hero_placeholder)
            },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isPlayer) FontWeight.Medium else FontWeight.Normal,
            color = if (pick.isSelected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isPlayer) {
            Text(
                text = stringResource(R.string.player_you_tag),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeroSlotPickerCard(
    sideTitle: String,
    slotNumber: Int,
    pickerTarget: HeroPickerTarget,
    initialPick: HeroPick,
    heroes: List<Hero>,
    pickedHeroIds: Set<String>,
    borderColor: Color,
    cardColors: androidx.compose.material3.CardColors,
    onDismiss: () -> Unit,
    onConfirm: (Hero?, String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember(pickerTarget, initialPick) { mutableStateOf(initialPick.displayName) }
    var selectedHero by remember(pickerTarget, initialPick) { mutableStateOf(initialPick.hero) }
    var expanded by remember(pickerTarget) { mutableStateOf(true) }
    val focusRequester = remember(pickerTarget) { FocusRequester() }
    var filteredHeroes by remember(heroes, pickerTarget, initialPick) {
        mutableStateOf(HeroSearchMatcher.filter(heroes, initialPick.displayName))
    }

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = EditorCardShape,
        border = BorderStroke(1.dp, borderColor),
        colors = cardColors
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "$sideTitle · ${stringResource(R.string.hero_slot_label, slotNumber)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            NoSuggestionsTextInput {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { input ->
                            val updatedQuery = HeroSearchMatcher.trimLeft(input)
                            query = updatedQuery
                            val suggestions = HeroSearchMatcher.filter(heroes, updatedQuery)
                            if (suggestions != filteredHeroes) {
                                filteredHeroes = suggestions
                            }
                            selectedHero = heroes.firstOrNull {
                                it.name.equals(updatedQuery.trimEnd(), ignoreCase = true)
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
                            .focusRequester(focusRequester)
                            .menuAnchor(MenuAnchorType.PrimaryEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded && filteredHeroes.isNotEmpty(),
                        onDismissRequest = {}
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
private fun MatchTimingCard(
    startTime: String,
    endTime: String,
    durationInput: String,
    isDurationManual: Boolean,
    validation: MatchTimingValidation,
    borderColor: Color,
    cardColors: androidx.compose.material3.CardColors,
    onStartTimeChange: (String) -> Unit,
    onEndTimeChange: (String) -> Unit,
    onSetStartTimeNow: () -> Unit,
    onSetEndTimeNow: () -> Unit,
    onDurationChange: (String) -> Unit,
    onResetDurationAuto: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = EditorCardShape,
        border = BorderStroke(1.dp, borderColor),
        colors = cardColors
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                CompactTimeInputColumn(
                    label = stringResource(R.string.start_time_label),
                    displayValue = extractDisplayTime(startTime),
                    errorText = if (validation.isStartInvalid) {
                        stringResource(R.string.invalid_time_format_error)
                    } else {
                        null
                    },
                    onValueChange = { input ->
                        onStartTimeChange(mergeTimeInput(startTime, endTime, input))
                    },
                    onNowClick = onSetStartTimeNow,
                    modifier = Modifier.weight(1f)
                )

                CompactTimeInputColumn(
                    label = stringResource(R.string.end_time_label),
                    displayValue = extractDisplayTime(endTime),
                    errorText = when {
                        validation.isEndInvalid -> stringResource(R.string.invalid_time_format_error)
                        validation.isEndBeforeStart -> stringResource(R.string.end_before_start_error)
                        else -> null
                    },
                    onValueChange = { input ->
                        onEndTimeChange(mergeTimeInput(endTime, startTime, input))
                    },
                    onNowClick = onSetEndTimeNow,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ClockOutlineIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = stringResource(R.string.duration_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val durationBorderColor = if (validation.isDurationInvalid) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        }
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(34.dp)
                                .clip(InnerFieldShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(1.dp, durationBorderColor, InnerFieldShape)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicTextField(
                                value = durationInput,
                                onValueChange = onDurationChange,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { innerTextField ->
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (durationInput.isEmpty()) {
                                            Text(
                                                text = stringResource(R.string.duration_placeholder),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                    alpha = 0.5f
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (isDurationManual) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.duration_unit_manual),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = stringResource(R.string.duration_auto_reset),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable(onClick = onResetDurationAuto)
                                        .padding(horizontal = 2.dp, vertical = 1.dp)
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.duration_unit_auto),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (validation.isDurationInvalid) {
                    Text(
                        text = stringResource(R.string.invalid_duration_error),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactTimeInputColumn(
    label: String,
    displayValue: String,
    errorText: String?,
    onValueChange: (String) -> Unit,
    onNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fieldBorderColor = if (errorText != null) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.use_current_time),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onNowClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(InnerFieldShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, fieldBorderColor, InnerFieldShape)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = displayValue,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    if (displayValue.isEmpty()) {
                        Text(
                            text = stringResource(R.string.time_input_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MatchResultCard(
    result: MatchResult?,
    borderColor: Color,
    cardColors: androidx.compose.material3.CardColors,
    onSelectResult: (MatchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = EditorCardShape,
        border = BorderStroke(1.dp, borderColor),
        colors = cardColors
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.section_match_result),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ResultOptionButton(
                    label = stringResource(R.string.result_win),
                    selected = result == MatchResult.WIN,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { onSelectResult(MatchResult.WIN) }
                )

                ResultOptionButton(
                    label = stringResource(R.string.result_loss),
                    selected = result == MatchResult.LOSS,
                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onErrorContainer,
                    onClick = { onSelectResult(MatchResult.LOSS) }
                )
            }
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
    val containerColor = if (selected) {
        selectedContainerColor
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = if (selected) {
        selectedContentColor
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val border = if (selected) {
        null
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .widthIn(min = 66.dp)
            .height(36.dp)
            .clip(InnerFieldShape)
            .background(containerColor)
            .then(
                if (border != null) {
                    Modifier.border(border, InnerFieldShape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor
        )
    }
}

private fun extractDisplayTime(value: String): String {
    val trimmed = value.trim()
    return if (trimmed.length >= 11 && trimmed[4] == '-' && trimmed[7] == '-' && trimmed[10] == ' ') {
        trimmed.substring(11)
    } else {
        value
    }
}

private fun extractDatePrefix(value: String): String? {
    val trimmed = value.trim()
    return if (trimmed.length >= 10 && trimmed[4] == '-' && trimmed[7] == '-') {
        trimmed.substring(0, 10)
    } else {
        null
    }
}

private fun mergeTimeInput(existingFull: String, otherFull: String, rawInput: String): String {
    if (rawInput.isBlank()) return ""
    if (rawInput.contains(' ') || extractDatePrefix(rawInput) != null) return rawInput
    val datePrefix = extractDatePrefix(existingFull)
        ?: extractDatePrefix(otherFull)
        ?: LocalDate.now().toString()
    return "$datePrefix ${rawInput.trim()}"
}

@Composable
private fun ResetActionIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.7.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        val radius = 6.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f + 1.dp.toPx())
        drawArc(
            color = tint,
            startAngle = -90f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = stroke
        )
        val tipX = center.x - 1.5.dp.toPx()
        val tipY = center.y - radius
        val arrowPath = Path().apply {
            moveTo(tipX + 2.8.dp.toPx(), tipY - 2.6.dp.toPx())
            lineTo(tipX, tipY)
            lineTo(tipX + 2.8.dp.toPx(), tipY + 2.6.dp.toPx())
        }
        drawPath(
            path = arrowPath,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun CheckActionIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(14.dp)) {
        val path = Path().apply {
            moveTo(2.5.dp.toPx(), 7.2.dp.toPx())
            lineTo(5.6.dp.toPx(), 10.3.dp.toPx())
            lineTo(11.5.dp.toPx(), 4.dp.toPx())
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun PersonOutlineIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(
            color = tint,
            radius = 2.8.dp.toPx(),
            center = Offset(size.width / 2f, 5.dp.toPx()),
            style = stroke
        )
        drawArc(
            color = tint,
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(2.5.dp.toPx(), 9.2.dp.toPx()),
            size = Size(11.dp.toPx(), 8.dp.toPx()),
            style = stroke
        )
    }
}

@Composable
private fun EditPencilIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(14.dp)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(2.5.dp.toPx(), 11.5.dp.toPx())
            lineTo(3.2.dp.toPx(), 8.6.dp.toPx())
            lineTo(9.8.dp.toPx(), 2.0.dp.toPx())
            lineTo(12.0.dp.toPx(), 4.2.dp.toPx())
            lineTo(5.4.dp.toPx(), 10.8.dp.toPx())
            close()
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}

@Composable
private fun ClockOutlineIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(15.dp)) {
        val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = tint,
            radius = 6.dp.toPx(),
            center = center,
            style = stroke
        )
        drawLine(
            color = tint,
            start = center,
            end = Offset(center.x, center.y - 3.2.dp.toPx()),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = center,
            end = Offset(center.x + 2.6.dp.toPx(), center.y + 1.4.dp.toPx()),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
