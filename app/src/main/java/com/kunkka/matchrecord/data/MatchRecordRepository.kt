package com.kunkka.matchrecord.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Persists match records locally as JSON in filesDir/matches.json.
 */
class MatchRecordRepository(context: Context) {

    private val storageFile = File(context.filesDir, MATCHES_FILE_NAME)

    /** Appends or updates a match record in local storage and returns the total saved count. */
    suspend fun saveMatch(record: MatchRecord): Int = withContext(Dispatchers.IO) {
        val existing = loadMatchesInternal().toMutableList()
        val index = existing.indexOfFirst { it.id == record.id }
        if (index >= 0) {
            existing[index] = record
        } else {
            existing.add(0, record)
        }
        val array = JSONArray()
        existing.forEach { array.put(it.toJson()) }
        storageFile.writeText(array.toString())
        existing.size
    }

    /** Loads all locally saved match records. */
    suspend fun loadMatches(): List<MatchRecord> = withContext(Dispatchers.IO) {
        loadMatchesInternal()
    }

    /** Deletes a saved match by ID and returns whether a record was removed. */
    suspend fun deleteMatch(recordId: String): Boolean = withContext(Dispatchers.IO) {
        val existing = loadMatchesInternal()
        val remaining = existing.filterNot { it.id == recordId }
        if (remaining.size == existing.size) {
            return@withContext false
        }

        val array = JSONArray()
        remaining.forEach { array.put(it.toJson()) }
        storageFile.writeText(array.toString())
        true
    }

    private fun loadMatchesInternal(): List<MatchRecord> {
        if (!storageFile.exists()) return emptyList()
        val text = storageFile.readText()
        if (text.isBlank()) return emptyList()
        val array = JSONArray(text)
        return (0 until array.length()).map { idx ->
            array.getJSONObject(idx).toMatchRecord()
        }
    }

    private fun MatchRecord.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("radiantPicks", JSONArray().apply {
            radiantPicks.forEach { put(it.toJson()) }
        })
        put("direPicks", JSONArray().apply {
            direPicks.forEach { put(it.toJson()) }
        })
        put("startTime", startTime)
        put("endTime", endTime)
        if (durationMinutes != null) {
            put("durationMinutes", durationMinutes)
        } else {
            put("durationMinutes", JSONObject.NULL)
        }
        put("result", result?.name ?: JSONObject.NULL)
        put("updatedAt", updatedAt)
    }

    private fun HeroPick.toJson(): JSONObject = JSONObject().apply {
        put("heroId", hero?.id ?: "")
        put("heroName", hero?.name ?: "")
        put("customName", customName)
        put("isCurrentPlayer", isCurrentPlayer)
    }

    private fun JSONObject.toMatchRecord(): MatchRecord {
        val radiantArr = optJSONArray("radiantPicks") ?: JSONArray()
        val direArr = optJSONArray("direPicks") ?: JSONArray()
        val resultName = optString("result", "")
        return MatchRecord(
            id = optString("id", ""),
            radiantPicks = (0 until radiantArr.length()).map { radiantArr.getJSONObject(it).toHeroPick() },
            direPicks = (0 until direArr.length()).map { direArr.getJSONObject(it).toHeroPick() },
            startTime = optString("startTime", ""),
            endTime = optString("endTime", ""),
            durationMinutes = if (isNull("durationMinutes")) null else optLong("durationMinutes"),
            result = MatchResult.entries.firstOrNull { it.name == resultName },
            updatedAt = optLong("updatedAt", 0L)
        )
    }

    private fun JSONObject.toHeroPick(): HeroPick {
        val heroId = optString("heroId", "")
        val heroName = optString("heroName", "")
        val hero = if (heroId.isNotBlank() && heroName.isNotBlank()) {
            Hero(id = heroId, name = heroName)
        } else {
            null
        }
        return HeroPick(
            hero = hero,
            customName = optString("customName", ""),
            isCurrentPlayer = optBoolean("isCurrentPlayer", false)
        )
    }

    companion object {
        private const val MATCHES_FILE_NAME = "matches.json"
        const val TEAM_SIZE = 5
    }
}
