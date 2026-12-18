package com.kunkka.matchrecord.data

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
)
