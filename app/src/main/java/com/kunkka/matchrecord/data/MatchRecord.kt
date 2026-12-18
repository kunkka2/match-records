package com.kunkka.matchrecord.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Represents the two competing sides in a match. */
enum class TeamSide {
    RADIANT,
    DIRE
}

/** Represents the final outcome of a match. */
enum class MatchResult {
    WIN,
    LOSS
}

/**
 * Represents a single hero pick slot in a team's 5-hero draft.
 *
 * @property hero Selected hero from cached hero data, if chosen from the list.
 * @property customName Fallback custom hero name when no cached hero is selected.
 * @property isCurrentPlayer True when this slot belongs to the local player.
 */
data class HeroPick(
    val hero: Hero? = null,
    val customName: String = "",
    val isCurrentPlayer: Boolean = false
) {
    val displayName: String
        get() = hero?.name ?: customName.trim()

    val isSelected: Boolean
        get() = displayName.isNotBlank()
}

/** Represents a recorded match draft and outcome. */
data class MatchRecord(
    val id: String,
    val radiantPicks: List<HeroPick>,
    val direPicks: List<HeroPick>,
    val startTime: String,
    val endTime: String,
    val durationMinutes: Long?,
    val result: MatchResult?,
    val updatedAt: Long = System.currentTimeMillis()
) {
    /** True when the match has no end time recorded yet (still in progress). */
    val isOngoing: Boolean
        get() = endTime.isBlank()

    /** Returns the team side and pick marked as the current player, or null if unmarked. */
    fun currentPlayerPick(): Pair<TeamSide, HeroPick>? {
        radiantPicks.firstOrNull { it.isCurrentPlayer }?.let { return TeamSide.RADIANT to it }
        direPicks.firstOrNull { it.isCurrentPlayer }?.let { return TeamSide.DIRE to it }
        return null
    }

    /** Resolves the primary timestamp for sorting (startTime, else endTime, else updatedAt). */
    fun resolveSortTimestampMillis(zoneId: ZoneId = ZoneId.systemDefault()): Long {
        val dt = parseDateTime(startTime) ?: parseDateTime(endTime)
        return dt?.atZone(zoneId)?.toInstant()?.toEpochMilli() ?: updatedAt
    }

    /** Resolves the calendar date used for daily filtering. */
    fun resolveDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        val dt = parseDateTime(startTime) ?: parseDateTime(endTime)
        return dt?.toLocalDate() ?: Instant.ofEpochMilli(updatedAt).atZone(zoneId).toLocalDate()
    }

    companion object {
        val MATCH_TIME_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)

        fun parseDateTime(value: String): LocalDateTime? {
            val trimmed = value.trim()
            if (trimmed.isEmpty()) return null
            return try {
                LocalDateTime.parse(trimmed, MATCH_TIME_FORMATTER)
            } catch (_: DateTimeParseException) {
                null
            }
        }
    }
}

