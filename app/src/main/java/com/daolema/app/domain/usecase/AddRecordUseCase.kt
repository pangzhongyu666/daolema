package com.daolema.app.domain.usecase

import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.repository.RecordRepository
import javax.inject.Inject

class AddRecordUseCase @Inject constructor(
    private val repo: RecordRepository
) {
    suspend operator fun invoke(
        timestamp: Long = System.currentTimeMillis(),
        duration: Int? = null,
        mood: Int? = null,
        note: String? = null,
        tags: List<String> = emptyList()
    ): Long {
        val record = Record(
            timestamp = timestamp,
            duration = duration,
            mood = mood,
            note = note?.takeIf { it.isNotBlank() },
            tags = tags.joinToString(",").takeIf { it.isNotBlank() }
        )
        return repo.addRecord(record)
    }
}
