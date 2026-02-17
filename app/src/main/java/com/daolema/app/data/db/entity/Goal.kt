package com.daolema.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val value: Int,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
