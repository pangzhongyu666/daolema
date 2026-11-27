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
import java.util.Date
import java.util.Locale

object ExportManager {

    private val gson = Gson()

    fun exportCsv(records: List<Record>): String = buildString {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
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
        val parsed = parseAllFromJson(json)
        return ImportResult(
            recordsImported = parsed.records.size,
            streaksImported = parsed.streaks.size,
            achievementsImported = parsed.achievements.size,
            challengesImported = parsed.challenges.size
        )
    }

    fun parseAllFromJson(json: String): ParsedBackup {
        val root = JsonParser.parseString(json).asJsonObject
        val records = runCatching {
            val arr = root.getAsJsonArray("records") ?: return@runCatching emptyList<Record>()
            val type = object : TypeToken<List<RecordExport>>() {}.type
            gson.fromJson<List<RecordExport>>(arr, type).orEmpty().map { it.toEntity() }
        }.getOrElse { emptyList() }

        val streaks = runCatching {
            val arr = root.getAsJsonArray("streaks") ?: return@runCatching emptyList<StreakRecord>()
            val type = object : TypeToken<List<StreakExport>>() {}.type
            gson.fromJson<List<StreakExport>>(arr, type).orEmpty().map { it.toEntity() }
        }.getOrElse { emptyList() }

        val achievements = runCatching {
            val arr = root.getAsJsonArray("achievements") ?: return@runCatching emptyList<Achievement>()
            val type = object : TypeToken<List<AchievementExport>>() {}.type
            gson.fromJson<List<AchievementExport>>(arr, type).orEmpty().map { it.toEntity() }
        }.getOrElse { emptyList() }

        val challenges = runCatching {
            val arr = root.getAsJsonArray("challenges") ?: return@runCatching emptyList<Challenge>()
            val type = object : TypeToken<List<ChallengeExport>>() {}.type
            gson.fromJson<List<ChallengeExport>>(arr, type).orEmpty().map { it.toEntity() }
        }.getOrElse { emptyList() }

        return ParsedBackup(records, streaks, achievements, challenges)
    }

    fun parseRecordsFromJson(json: String): List<Record> = parseAllFromJson(json).records
    fun parseStreaksFromJson(json: String): List<StreakRecord> = parseAllFromJson(json).streaks
    fun parseAchievementsFromJson(json: String): List<Achievement> = parseAllFromJson(json).achievements
    fun parseChallengesFromJson(json: String): List<Challenge> = parseAllFromJson(json).challenges

    /**
     * 严格遵循 RFC 4180 CSV 双引号转义规则（"" -> "）。
     */
    private fun parseCsvLine(line: String): Record {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i += 2
                    continue
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    parts.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        parts.add(current.toString())

        val ts = parts.getOrNull(1)?.trim()?.toLongOrNull()
            ?: throw IllegalArgumentException("Invalid timestamp in CSV row")

        return Record(
            id = 0,
            timestamp = ts,
            duration = parts.getOrNull(4)?.trim()?.toIntOrNull(),
            mood = parts.getOrNull(5)?.trim()?.toIntOrNull(),
            tags = parts.getOrNull(6)?.takeIf { it.isNotBlank() },
            note = parts.getOrNull(7)?.takeIf { it.isNotBlank() }?.replace("\\n", "\n")
        )
    }
}

data class ParsedBackup(
    val records: List<Record>,
    val streaks: List<StreakRecord>,
    val achievements: List<Achievement>,
    val challenges: List<Challenge>
)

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
