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
import kotlinx.coroutines.launch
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

    private val app = application
    private val heroRepo = HeroRepository(application)
    private val matchRepo = MatchRecordRepository(application)

    var heroes by mutableStateOf<List<Hero>>(emptyList())
        private set

    var radiantPicks by mutableStateOf(emptyTeamPicks())
        private set

    var direPicks by mutableStateOf(emptyTeamPicks())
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
        activePicker = null
    }

    fun clearHeroPick(side: TeamSide, index: Int) {
        applySlotUpdate(side, index, HeroPick(), clearOtherPlayers = false)
    }

    fun toggleCurrentPlayer(side: TeamSide, index: Int, checked: Boolean) {
        val existing = picksFor(side).getOrNull(index) ?: return
        applySlotUpdate(
            side = side,
            index = index,
            newPick = existing.copy(isCurrentPlayer = checked),
            clearOtherPlayers = checked
        )
    }

    fun onStartTimeChange(value: String) {
        startTime = value
        recalculateAutoDuration()
    }

    fun onEndTimeChange(value: String) {
        endTime = value
        recalculateAutoDuration()
    }

    fun setStartTimeNow() {
        startTime = currentFormattedTime()
        recalculateAutoDuration()
    }

    fun setEndTimeNow() {
        endTime = currentFormattedTime()
        recalculateAutoDuration()
    }

    fun onDurationChange(value: String) {
        isDurationManual = true
        durationInput = value
    }

    fun resetDurationToAuto() {
        isDurationManual = false
        recalculateAutoDuration()
    }

    fun selectResult(selected: MatchResult) {
        result = if (result == selected) null else selected
    }

    /** Loads an existing [MatchRecord] into the editor form. */
    fun loadMatch(record: MatchRecord) {
        radiantPicks = normalizeTeamPicks(record.radiantPicks)
        direPicks = normalizeTeamPicks(record.direPicks)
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
    }

    private fun normalizeTeamPicks(picks: List<HeroPick>): List<HeroPick> =
        List(MatchRecordRepository.TEAM_SIZE) { index ->
            picks.getOrElse(index) { HeroPick() }
        }

    fun resetForm() {
        radiantPicks = emptyTeamPicks()
        direPicks = emptyTeamPicks()
        startTime = ""
        endTime = ""
        durationInput = ""
        isDurationManual = false
        result = null
        activePicker = null
        status = ""
        currentRecordId = UUID.randomUUID().toString()
    }

    fun saveMatch() {
        if (saving) return
        val validation = validateMatchTiming(startTime, endTime, durationInput)
        if (validation.hasErrors) {
            status = app.getString(R.string.validation_fix_errors)
            return
        }

        val hasAnyHero = (radiantPicks + direPicks).any { it.isSelected }
        val hasAnyMetadata = startTime.isNotBlank() || endTime.isNotBlank() || result != null
        if (!hasAnyHero && !hasAnyMetadata) {
            status = app.getString(R.string.validation_pick_at_least_one)
            return
        }

        val parsedDuration = durationInput.trim().toLongOrNull() ?: validation.computedDurationMinutes

        viewModelScope.launch {
            saving = true
            runCatching {
                val record = MatchRecord(
                    id = currentRecordId,
                    radiantPicks = radiantPicks,
                    direPicks = direPicks,
                    startTime = startTime.trim(),
                    endTime = endTime.trim(),
                    durationMinutes = parsedDuration,
                    result = result
                )
                matchRepo.saveMatch(record)
            }.onSuccess { totalCount ->
                status = app.getString(R.string.match_saved_status, totalCount)
            }.onFailure { e ->
                status = app.getString(
                    R.string.match_save_failed_status,
                    e.message ?: e::class.simpleName ?: app.getString(R.string.unknown_error)
                )
            }
            saving = false
        }
    }

    private fun picksFor(side: TeamSide): List<HeroPick> =
        if (side == TeamSide.RADIANT) radiantPicks else direPicks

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
