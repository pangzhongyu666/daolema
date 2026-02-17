package com.daolema.app.data.export

import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.db.entity.StreakRecord
import com.google.gson.Gson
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
            val noteEscaped = r.note?.replace("\"", "\"\"") ?: ""
            val tagsEscaped = r.tags ?: ""
            appendLine("${r.id},${r.timestamp},$date,$time,${r.duration ?: ""},${r.mood ?: ""},\"$tagsEscaped\",\"$noteEscaped\"")
        }
    }

    fun exportJson(records: List<Record>, streaks: List<StreakRecord>, achievements: List<Achievement>): String {
        return gson.toJson(
            mapOf(
                "version" to 1,
                "exportedAt" to System.currentTimeMillis(),
                "records" to records,
                "streaks" to streaks,
                "achievements" to achievements
            )
        )
    }

    fun importCsv(csv: String): List<Record> {
        return csv.lines().drop(1).filter { it.isNotBlank() }.mapNotNull { line ->
            runCatching { parseCsvLine(line) }.getOrNull()
        }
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
            id = parts[0].toLong(),
            timestamp = parts[1].toLong(),
            duration = parts.getOrNull(4)?.toIntOrNull(),
            mood = parts.getOrNull(5)?.toIntOrNull(),
            tags = parts.getOrNull(6)?.takeIf { it.isNotBlank() },
            note = parts.getOrNull(7)?.takeIf { it.isNotBlank() }
        )
    }
}
