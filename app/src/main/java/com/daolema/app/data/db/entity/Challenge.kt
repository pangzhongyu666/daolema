package com.daolema.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetDays: Int,
    val startTime: Long,
    val endTime: Long? = null,
    val isActive: Boolean = true,
    val isCompleted: Boolean = false,
    val note: String? = null
)

