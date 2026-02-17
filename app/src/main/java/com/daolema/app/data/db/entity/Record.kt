package com.daolema.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class Record(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val duration: Int? = null,
    val mood: Int? = null,
    val note: String? = null,
    val tags: String? = null,
    val isRelapse: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
