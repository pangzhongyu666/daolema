package com.daolema.app.domain.model

data class Insight(
    val emoji: String,
    val title: String,
    val description: String,
    val level: InsightLevel
)

enum class InsightLevel { INFO, WARNING, POSITIVE }
