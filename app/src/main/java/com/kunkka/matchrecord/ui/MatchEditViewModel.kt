package com.kunkka.matchrecord.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kunkka.matchrecord.R
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroPick
import com.kunkka.matchrecord.data.HeroRepository
import com.kunkka.matchrecord.data.MatchRecord
import com.kunkka.matchrecord.data.MatchRecordRepository
import com.kunkka.matchrecord.data.MatchResult
import com.kunkka.matchrecord.data.TeamSide
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.UUID

/** Identifies which team and slot index (0..4) is currently being edited. */
data class HeroPickerTarget(
    val side: TeamSide,
    val index: Int
)

/** Validation flags derived from current timing inputs. */
data class MatchTimingValidation(
    val isStartInvalid: Boolean = false,
    val isEndInvalid: Boolean = false,
    val isEndBeforeStart: Boolean = false,
    val isDurationInvalid: Boolean = false,
    val computedDurationMinutes: Long? = null
) {
    val hasErrors: Boolean
        get() = isStartInvalid || isEndInvalid || isEndBeforeStart || isDurationInvalid
}

/** ViewModel backing [MatchEditScreen]. */
class MatchEditViewModel(application: Application) : AndroidViewModel(application) {

    private data class MatchEditSnapshot(
        val record: MatchRecord,
        val validation: MatchTimingValidation,
        val hasContent: Boolean
    )

    private val app = application
    private val heroRepo = HeroRepository(application)
    private val matchRepo = MatchRecordRepository(application)
    private val persistenceMutex = Mutex()

    private var autoSaveJob: Job? = null
    private var pendingAutoSaveSnapshot: MatchEditSnapshot? = null
    private val savedRecordIds = mutableSetOf<String>()

    var heroes by mutableStateOf<List<Hero>>(emptyList())
        private set

    var radiantPicks by mutableStateOf(emptyTeamPicks())
        private set

    var direPicks by mutableStateOf(emptyTeamPicks())
        private set

    var playerSide by mutableStateOf(TeamSide.RADIANT)
        private set

    var startTime by mutableStateOf("")
        private set

    var endTime by mutableStateOf("")
        private set

    var durationInput by mutableStateOf("")
        private set

    var isDurationManual by mutableStateOf(false)
        private set

    var result by mutableStateOf<MatchResult?>(null)
        private set

    var activePicker by mutableStateOf<HeroPickerTarget?>(null)
        private set

    var saving by mutableStateOf(false)
        private set

    var status by mutableStateOf("")
        private set

    fun clearStatus() {
        status = ""
    }

    var currentRecordId by mutableStateOf(UUID.randomUUID().toString())
        private set

    var matchOrdinal by mutableStateOf<Int?>(null)
        private set

    init {
        refreshHeroes()
    }

    /** Reloads cached heroes from [HeroRepository] (e.g. after returning from Hero Data tab). */
    fun refreshHeroes() {
        viewModelScope.launch {
            heroes = heroRepo.loadCached()
        }
    }

    fun openHeroPicker(side: TeamSide, index: Int) {
        activePicker = HeroPickerTarget(side = side, index = index)
    }

    fun closeHeroPicker() {
        activePicker = null
    }

    fun swapTeams() {
        val previousRadiantPicks = radiantPicks
        radiantPicks = direPicks
        direPicks = previousRadiantPicks
        playerSide = if (playerSide == TeamSide.RADIANT) TeamSide.DIRE else TeamSide.RADIANT
        activePicker = null
        scheduleAutoSave()
    }

    /**
     * Updates a hero slot pick. When [isCurrentPlayer] is true, any previous
     * current-player mark across both teams is cleared so only one slot represents the user.
     */
    fun updateHeroPick(
        side: TeamSide,
        index: Int,
        hero: Hero?,
        customName: String,
        isCurrentPlayer: Boolean
    ) {
        val cleanName = customName.trim()
        val resolvedHero = hero ?: heroes.firstOrNull {
            it.name.equals(cleanName, ignoreCase = true)
        }
        val newPick = HeroPick(
            hero = resolvedHero,
            customName = if (resolvedHero == null) cleanName else "",
            isCurrentPlayer = isCurrentPlayer
        )
        applySlotUpdate(side, index, newPick, clearOtherPlayers = isCurrentPlayer)
        if (isCurrentPlayer) playerSide = side
        activePicker = null
        scheduleAutoSave()
    }

    fun selectPlayerHero(hero: Hero?, customName: String) {
        val cleanName = customName.trim()
        val selectedHero = hero ?: heroes.firstOrNull {
            it.name.equals(cleanName, ignoreCase = true)
        }
        val selectedName = selectedHero?.name ?: cleanName
        if (selectedName.isBlank()) return

        val targetPicks = picksFor(playerSide)
        val matchingTargetIndex = targetPicks.indexOfFirst {
            it.matchesPlayerHero(selectedHero, selectedName)
        }
        val targetIndex = matchingTargetIndex.takeIf { it >= 0 }
            ?: targetPicks.indexOfFirst { !it.isSelected }
        if (targetIndex < 0) {
            val sideName = app.getString(
                if (playerSide == TeamSide.RADIANT) R.string.team_radiant else R.string.team_dire
            )
            status = app.getString(
                R.string.player_hero_no_open_slot,
                sideName
            )
            return
        }

        val existingLocation = findPlayerHeroLocation(selectedHero, selectedName)
        val existingPick = existingLocation?.let { (side, index) -> picksFor(side)[index] }
        if (existingLocation != null && existingLocation.first != playerSide) {
            val sourcePicks = picksFor(existingLocation.first).toMutableList()
            sourcePicks[existingLocation.second] = HeroPick()
            setPicks(existingLocation.first, sourcePicks)
        }

        val currentTargetPicks = picksFor(playerSide)
        val selectedPick = currentTargetPicks[targetIndex]
            .takeIf { it.matchesPlayerHero(selectedHero, selectedName) }
            ?: existingPick
            ?: HeroPick()
        val updatedTargetPicks = currentTargetPicks.mapIndexed { index, pick ->
            when {
                index == targetIndex -> selectedPick.copy(
                    hero = selectedHero,
                    customName = if (selectedHero == null) selectedName else "",
                    isCurrentPlayer = true
                )
                pick.isCurrentPlayer -> pick.copy(isCurrentPlayer = false)
                else -> pick
            }
        }
        setPicks(playerSide, updatedTargetPicks)
        clearPlayerMark(playerSide)
        status = ""
        scheduleAutoSave()
    }

    fun selectPlayerSide(side: TeamSide) {
        val currentLocation = findCurrentPlayerLocation()
        if (currentLocation == null) {
            playerSide = side
            return
        }
        if (currentLocation.first == side) {
            playerSide = side
            return
        }

        val currentPick = picksFor(currentLocation.first)[currentLocation.second]
        val destinationPicks = picksFor(side)
        val matchingDestinationIndex = destinationPicks.indexOfFirst { it.matches(currentPick) }
        val destinationIndex = matchingDestinationIndex.takeIf { it >= 0 }
            ?: destinationPicks.indexOfFirst { !it.isSelected }
        if (destinationIndex < 0) {
            val sideName = app.getString(
                if (side == TeamSide.RADIANT) R.string.team_radiant else R.string.team_dire
            )
            status = app.getString(
                R.string.player_hero_no_open_slot,
                sideName
            )
            return
        }

        val sourcePicks = picksFor(currentLocation.first).toMutableList()
        sourcePicks[currentLocation.second] = HeroPick()
        setPicks(currentLocation.first, sourcePicks)

        val destinationPick = destinationPicks[destinationIndex]
            .takeIf { it.matches(currentPick) }
            ?: currentPick
        setPicks(
            side,
            destinationPicks.mapIndexed { index, pick ->
                when {
                    index == destinationIndex -> destinationPick.copy(isCurrentPlayer = true)
                    pick.isCurrentPlayer -> pick.copy(isCurrentPlayer = false)
                    else -> pick
                }
            }
        )
        playerSide = side
        status = ""
        scheduleAutoSave()
    }

    fun clearHeroPick(side: TeamSide, index: Int) {
        applySlotUpdate(side, index, HeroPick(), clearOtherPlayers = false)
        activePicker = null
        scheduleAutoSave()
    }

    fun clearPlayerHero() {
        findCurrentPlayerLocation()?.let { (side, index) ->
            clearHeroPick(side, index)
        }
    }

    fun toggleCurrentPlayer(side: TeamSide, index: Int, checked: Boolean) {
        val existing = picksFor(side).getOrNull(index) ?: return
        applySlotUpdate(
            side = side,
            index = index,
            newPick = existing.copy(isCurrentPlayer = checked),
            clearOtherPlayers = checked
        )
        if (checked) playerSide = side
        scheduleAutoSave()
    }

    fun onStartTimeChange(value: String) {
        startTime = value
        recalculateAutoDuration()
        scheduleAutoSave()
    }

    fun onEndTimeChange(value: String) {
        endTime = value
        recalculateAutoDuration()
        scheduleAutoSave()
    }

    fun setStartTimeNow() {
        startTime = currentFormattedTime()
        recalculateAutoDuration()
        scheduleAutoSave()
    }

    fun setEndTimeNow() {
        endTime = currentFormattedTime()
        recalculateAutoDuration()
        scheduleAutoSave()
    }

    fun onDurationChange(value: String) {
        isDurationManual = true
        durationInput = value
        scheduleAutoSave()
    }

    fun resetDurationToAuto() {
        isDurationManual = false
        recalculateAutoDuration()
        scheduleAutoSave()
    }

    fun selectResult(selected: MatchResult) {
        result = if (result == selected) null else selected
        scheduleAutoSave()
    }

    /** Loads an existing [MatchRecord] into the editor form. */
    fun loadMatch(record: MatchRecord, ordinal: Int? = null) {
        flushPendingAutoSave()
        radiantPicks = normalizeTeamPicks(record.radiantPicks)
        direPicks = normalizeTeamPicks(record.direPicks)
        playerSide = when {
            radiantPicks.any { it.isCurrentPlayer } -> TeamSide.RADIANT
            direPicks.any { it.isCurrentPlayer } -> TeamSide.DIRE
            else -> TeamSide.RADIANT
        }
        startTime = record.startTime
        endTime = record.endTime
        val autoDiff = computeDurationMinutes(record.startTime, record.endTime)?.takeIf { it >= 0L }
        if (record.durationMinutes != null) {
            durationInput = record.durationMinutes.toString()
            isDurationManual = autoDiff == null || record.durationMinutes != autoDiff
        } else {
            durationInput = autoDiff?.toString() ?: ""
            isDurationManual = false
        }
        result = record.result
        activePicker = null
        status = ""
        currentRecordId = record.id
        matchOrdinal = ordinal
        savedRecordIds += record.id
    }

    private fun normalizeTeamPicks(picks: List<HeroPick>): List<HeroPick> =
        List(MatchRecordRepository.TEAM_SIZE) { index ->
            picks.getOrElse(index) { HeroPick() }
        }

    fun resetForm(nextMatchOrdinal: Int? = null) {
        flushPendingAutoSave()
        radiantPicks = emptyTeamPicks()
        direPicks = emptyTeamPicks()
        playerSide = TeamSide.RADIANT
        startTime = ""
        endTime = ""
        durationInput = ""
        isDurationManual = false
        result = null
        activePicker = null
        status = ""
        currentRecordId = UUID.randomUUID().toString()
        matchOrdinal = nextMatchOrdinal
    }

    fun saveMatch() {
        if (saving) return
        cancelPendingAutoSave()
        val snapshot = createSnapshot()
        viewModelScope.launch {
            persistSnapshot(snapshot, automatic = false)
        }
    }

    suspend fun flushAutoSave() {
        val snapshot = pendingAutoSaveSnapshot
        if (snapshot != null) {
            cancelPendingAutoSave()
            persistSnapshot(snapshot, automatic = true)
        } else {
            autoSaveJob?.join()
        }
    }

    private fun scheduleAutoSave() {
        val snapshot = createSnapshot()
        if (pendingAutoSaveSnapshot != null) {
            autoSaveJob?.cancel()
        }
        pendingAutoSaveSnapshot = snapshot
        autoSaveJob = viewModelScope.launch {
            delay(AUTO_SAVE_DELAY_MILLIS)
            if (pendingAutoSaveSnapshot !== snapshot) return@launch
            pendingAutoSaveSnapshot = null
            persistSnapshot(snapshot, automatic = true)
        }
    }

    private fun cancelPendingAutoSave() {
        if (pendingAutoSaveSnapshot == null) return
        autoSaveJob?.cancel()
        pendingAutoSaveSnapshot = null
        autoSaveJob = null
    }

    private fun flushPendingAutoSave() {
        val snapshot = pendingAutoSaveSnapshot ?: return
        cancelPendingAutoSave()
        viewModelScope.launch {
            persistSnapshot(snapshot, automatic = true)
        }
    }

    private fun createSnapshot(): MatchEditSnapshot {
        val validation = validateMatchTiming(startTime, endTime, durationInput)
        val hasAnyHero = (radiantPicks + direPicks).any { it.isSelected }
        val hasAnyMetadata = startTime.isNotBlank() || endTime.isNotBlank() || result != null
        return MatchEditSnapshot(
            record = MatchRecord(
                id = currentRecordId,
                radiantPicks = radiantPicks,
                direPicks = direPicks,
                startTime = startTime.trim(),
                endTime = endTime.trim(),
                durationMinutes = durationInput.trim().toLongOrNull()
                    ?: validation.computedDurationMinutes,
                result = result
            ),
            validation = validation,
            hasContent = hasAnyHero || hasAnyMetadata
        )
    }

    private suspend fun persistSnapshot(snapshot: MatchEditSnapshot, automatic: Boolean) {
        persistenceMutex.lock()
        try {
            if (snapshot.validation.hasErrors) {
                if (!automatic) status = app.getString(R.string.validation_fix_errors)
                return
            }
            if (!snapshot.hasContent) {
                if (!automatic) {
                    status = app.getString(R.string.validation_pick_at_least_one)
                    return
                }
                if (snapshot.record.id !in savedRecordIds) return

                saving = true
                try {
                    matchRepo.deleteMatch(snapshot.record.id)
                    savedRecordIds -= snapshot.record.id
                    if (currentRecordId == snapshot.record.id) status = ""
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    status = saveFailureStatus(e)
                } finally {
                    saving = false
                }
                return
            }

            saving = true
            try {
                val totalCount = matchRepo.saveMatch(snapshot.record)
                savedRecordIds += snapshot.record.id
                if (automatic && currentRecordId == snapshot.record.id) status = ""
                if (!automatic) {
                    status = app.getString(R.string.match_saved_status, totalCount)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status = saveFailureStatus(e)
            } finally {
                saving = false
            }
        } finally {
            persistenceMutex.unlock()
        }
    }

    private fun saveFailureStatus(error: Exception): String =
        app.getString(
            R.string.match_save_failed_status,
            error.message ?: error::class.simpleName ?: app.getString(R.string.unknown_error)
        )

    private fun picksFor(side: TeamSide): List<HeroPick> =
        if (side == TeamSide.RADIANT) radiantPicks else direPicks

    private fun setPicks(side: TeamSide, picks: List<HeroPick>) {
        if (side == TeamSide.RADIANT) radiantPicks = picks else direPicks = picks
    }

    private fun findCurrentPlayerLocation(): Pair<TeamSide, Int>? =
        listOf(TeamSide.RADIANT, TeamSide.DIRE).firstNotNullOfOrNull { side ->
            picksFor(side).indexOfFirst { it.isCurrentPlayer }
                .takeIf { it >= 0 }
                ?.let { side to it }
        }

    private fun findPlayerHeroLocation(hero: Hero?, name: String): Pair<TeamSide, Int>? =
        listOf(TeamSide.RADIANT, TeamSide.DIRE).firstNotNullOfOrNull { side ->
            picksFor(side).indexOfFirst { it.matchesPlayerHero(hero, name) }
                .takeIf { it >= 0 }
                ?.let { side to it }
        }

    private fun clearPlayerMark(exceptSide: TeamSide) {
        val otherSide = if (exceptSide == TeamSide.RADIANT) TeamSide.DIRE else TeamSide.RADIANT
        setPicks(otherSide, picksFor(otherSide).map { pick ->
            if (pick.isCurrentPlayer) pick.copy(isCurrentPlayer = false) else pick
        })
    }

    private fun HeroPick.matchesPlayerHero(hero: Hero?, name: String): Boolean =
        (hero != null && this.hero?.id == hero.id) || displayName.equals(name, ignoreCase = true)

    private fun HeroPick.matches(other: HeroPick): Boolean =
        (hero != null && hero.id == other.hero?.id) ||
            displayName.equals(other.displayName, ignoreCase = true)

    private fun applySlotUpdate(
        side: TeamSide,
        index: Int,
        newPick: HeroPick,
        clearOtherPlayers: Boolean
    ) {
        radiantPicks = radiantPicks.mapIndexed { idx, pick ->
            when {
                side == TeamSide.RADIANT && idx == index -> newPick
                clearOtherPlayers && pick.isCurrentPlayer -> pick.copy(isCurrentPlayer = false)
                else -> pick
            }
        }
        direPicks = direPicks.mapIndexed { idx, pick ->
            when {
                side == TeamSide.DIRE && idx == index -> newPick
                clearOtherPlayers && pick.isCurrentPlayer -> pick.copy(isCurrentPlayer = false)
                else -> pick
            }
        }
    }

    private fun recalculateAutoDuration() {
        if (isDurationManual) return
        val diff = computeDurationMinutes(startTime, endTime)
        durationInput = if (diff != null && diff >= 0L) diff.toString() else ""
    }

    companion object {
        private const val AUTO_SAVE_DELAY_MILLIS = 500L
        private val TIME_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)

        fun emptyTeamPicks(): List<HeroPick> =
            List(MatchRecordRepository.TEAM_SIZE) { HeroPick() }

        fun currentFormattedTime(): String =
            LocalDateTime.now().format(TIME_FORMATTER)

        fun parseMatchDateTime(value: String): LocalDateTime? {
            val trimmed = value.trim()
            if (trimmed.isEmpty()) return null
            return try {
                LocalDateTime.parse(trimmed, TIME_FORMATTER)
            } catch (_: DateTimeParseException) {
                null
            }
        }

        fun computeDurationMinutes(startText: String, endText: String): Long? {
            val start = parseMatchDateTime(startText) ?: return null
            val end = parseMatchDateTime(endText) ?: return null
            return ChronoUnit.MINUTES.between(start, end)
        }

        fun validateMatchTiming(
            startText: String,
            endText: String,
            durationText: String
        ): MatchTimingValidation {
            val startInvalid = startText.isNotBlank() && parseMatchDateTime(startText) == null
            val endInvalid = endText.isNotBlank() && parseMatchDateTime(endText) == null
            val diff = computeDurationMinutes(startText, endText)
            val endBeforeStart = diff != null && diff < 0L
            val trimmedDuration = durationText.trim()
            val durationParsed = trimmedDuration.toLongOrNull()
            val durationInvalid = trimmedDuration.isNotEmpty() &&
                (durationParsed == null || durationParsed < 0L)

            return MatchTimingValidation(
                isStartInvalid = startInvalid,
                isEndInvalid = endInvalid,
                isEndBeforeStart = endBeforeStart,
                isDurationInvalid = durationInvalid,
                computedDurationMinutes = diff?.takeIf { it >= 0L }
            )
        }
    }
}
