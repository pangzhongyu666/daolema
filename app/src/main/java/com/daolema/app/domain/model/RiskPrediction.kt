package com.daolema.app.domain.model

data class RiskPrediction(
    val peakHour: Int,
    val peakHourCount: Int,
    val isCurrentHourRisky: Boolean,
    val weekendMultiplier: Float,
    val riskLevel: RiskLevel
)

enum class RiskLevel { LOW, MEDIUM, HIGH }
