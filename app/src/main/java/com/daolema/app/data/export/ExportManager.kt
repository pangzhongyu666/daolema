package com.daolema.app.data.export

import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.db.entity.StreakRecord
import com.daolema.app.domain.usecase.ImportResult
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

object ExportManager {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val gson = Gson()

    fun exportCsv(records: List<Record>): String = buildString {
        appendLine("id,timestamp,date,time,duration_min,mood,tags,note")
        records.forEach { r ->
            val date = dateFormat.format(Date(r.timestamp))
            val time = timeFormat.format(Date(r.timestamp))
            val noteEscaped = r.note?.replace("\"", "\"\"")?.replace("\n", "\\n") ?: ""
            val tagsEscaped = r.tags?.replace("\"", "\"\"") ?: ""
            appendLine("${r.id},${r.timestamp},$date,$time,${r.duration ?: ""},${r.mood ?: ""},\"$tagsEscaped\",\"$noteEscaped\"")
        }
    }

    fun exportJson(
        records: List<Record>, 
        streaks: List<StreakRecord>, 
        achievements: List<Achievement>,
        challenges: List<Challenge>
    ): String {
        val exportData = ExportData(
            version = 1,
            exportedAt = System.currentTimeMillis(),
            records = records.map { RecordExport.fromEntity(it) },
            streaks = streaks.map { StreakExport.fromEntity(it) },
            achievements = achievements.map { AchievementExport.fromEntity(it) },
            challenges = challenges.map { ChallengeExport.fromEntity(it) }
        )
        return gson.toJson(exportData)
    }

    fun importCsv(csv: String): List<Record> {
        return csv.lines().drop(1).filter { it.isNotBlank() }.mapNotNull { line ->
            runCatching { parseCsvLine(line) }.getOrNull()
        }
    }

    fun importJson(json: String): ImportResult {
        val jsonObject = JsonParser.parseString(json).asJsonObject
        
        val recordsImported = runCatching {
            val recordsArray = jsonObject.getAsJsonArray("records")
            val recordType = object : TypeToken<List<RecordExport>>() {}.type
            val recordExports: List<RecordExport> = gson.fromJson(recordsArray, recordType)
            recordExports.size
        }.getOrElse { 0 }

        val streaksImported = runCatching {
            val streaksArray = jsonObject.getAsJsonArray("streaks")
            val streakType = object : TypeToken<List<StreakExport>>() {}.type
            val streakExports: List<StreakExport> = gson.fromJson(streaksArray, streakType)
            streakExports.size
        }.getOrElse { 0 }

        val achievementsImported = runCatching {
            val achievementsArray = jsonObject.getAsJsonArray("achievements")
            val achievementType = object : TypeToken<List<AchievementExport>>() {}.type
            val achievementExports: List<AchievementExport> = gson.fromJson(achievementsArray, achievementType)
            achievementExports.size
        }.getOrElse { 0 }

        val challengesImported = runCatching {
            val challengesArray = jsonObject.getAsJsonArray("challenges")
            val challengeType = object : TypeToken<List<ChallengeExport>>() {}.type
            val challengeExports: List<ChallengeExport> = gson.fromJson(challengesArray, challengeType)
            challengeExports.size
        }.getOrElse { 0 }

        return ImportResult(recordsImported, streaksImported, achievementsImported, challengesImported)
    }

    fun parseRecordsFromJson(json: String): List<Record> {
        val jsonObject = JsonParser.parseString(json).asJsonObject
        val recordsArray = jsonObject.getAsJsonArray("records")
        val recordType = object : TypeToken<List<RecordExport>>() {}.type
        val recordExports: List<RecordExport> = gson.fromJson(recordsArray, recordType)
        return recordExports.map { it.toEntity() }
    }

    fun parseStreaksFromJson(json: String): List<StreakRecord> {
        val jsonObject = JsonParser.parseString(json).asJsonObject
        val streaksArray = jsonObject.getAsJsonArray("streaks")
        val streakType = object : TypeToken<List<StreakExport>>() {}.type
        val streakExports: List<StreakExport> = gson.fromJson(streaksArray, streakType)
        return streakExports.map { it.toEntity() }
    }

    fun parseAchievementsFromJson(json: String): List<Achievement> {
        val jsonObject = JsonParser.parseString(json).asJsonObject
        val achievementsArray = jsonObject.getAsJsonArray("achievements")
        val achievementType = object : TypeToken<List<AchievementExport>>() {}.type
        val achievementExports: List<AchievementExport> = gson.fromJson(achievementsArray, achievementType)
        return achievementExports.map { it.toEntity() }
    }

    fun parseChallengesFromJson(json: String): List<Challenge> {
        val jsonObject = JsonParser.parseString(json).asJsonObject
        val challengesArray = jsonObject.getAsJsonArray("challenges")
        val challengeType = object : TypeToken<List<ChallengeExport>>() {}.type
        val challengeExports: List<ChallengeExport> = gson.fromJson(challengesArray, challengeType)
        return challengeExports.map { it.toEntity() }
    }

    private fun parseCsvLine(line: String): Record {
        val parts = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false
        for (c in line) {
            when {
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    parts.add(current.toString())
                    current = StringBuilder()
                }
                else -> current.append(c)
            }
        }
        parts.add(current.toString())

        return Record(
            id = 0,
            timestamp = parts.getOrNull(1)?.toLongOrNull() ?: 0L,
            duration = parts.getOrNull(4)?.toIntOrNull(),
            mood = parts.getOrNull(5)?.toIntOrNull(),
            tags = parts.getOrNull(6)?.takeIf { it.isNotBlank() },
            note = parts.getOrNull(7)?.takeIf { it.isNotBlank() }?.replace("\\n", "\n")
        )
    }
}

data class ExportData(
    val version: Int,
    val exportedAt: Long,
    val records: List<RecordExport>,
    val streaks: List<StreakExport>,
    val achievements: List<AchievementExport>,
    val challenges: List<ChallengeExport>
)

data class RecordExport(
    val timestamp: Long,
    val duration: Int?,
    val mood: Int?,
    val tags: String?,
    val note: String?
) {
    fun toEntity() = Record(
        id = 0,
        timestamp = timestamp,
        duration = duration,
        mood = mood,
        tags = tags,
        note = note
    )

    companion object {
        fun fromEntity(r: Record) = RecordExport(
            timestamp = r.timestamp,
            duration = r.duration,
            mood = r.mood,
            tags = r.tags,
            note = r.note
        )
    }
}

data class StreakExport(
    val startTime: Long,
    val endTime: Long?,
    val daysCount: Int
) {
    fun toEntity() = StreakRecord(
        id = 0,
        startTime = startTime,
        endTime = endTime,
        daysCount = daysCount
    )

    companion object {
        fun fromEntity(s: StreakRecord) = StreakExport(
            startTime = s.startTime,
            endTime = s.endTime,
            daysCount = s.daysCount
        )
    }
}

data class AchievementExport(
    val id: String,
    val unlockedAt: Long,
    val notified: Boolean
) {
    fun toEntity() = Achievement(
        id = id,
        unlockedAt = unlockedAt,
        notified = notified
    )

    companion object {
        fun fromEntity(a: Achievement) = AchievementExport(
            id = a.id,
            unlockedAt = a.unlockedAt,
            notified = a.notified
        )
    }
}

data class ChallengeExport(
    val targetDays: Int,
    val startTime: Long,
    val endTime: Long?,
    val isActive: Boolean,
    val isCompleted: Boolean,
    val note: String?
) {
    fun toEntity() = Challenge(
        id = 0,
        targetDays = targetDays,
        startTime = startTime,
        endTime = endTime,
        isActive = isActive,
        isCompleted = isCompleted,
        note = note
    )

    companion object {
        fun fromEntity(c: Challenge) = ChallengeExport(
            targetDays = c.targetDays,
            startTime = c.startTime,
            endTime = c.endTime,
            isActive = c.isActive,
            isCompleted = c.isCompleted,
            note = c.note
        )
    }
}
