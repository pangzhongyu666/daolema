package com.daolema.app.domain.engine

import com.daolema.app.domain.model.RiskLevel
import com.daolema.app.domain.model.RiskPrediction
import java.util.Calendar

object RiskEngine {

    fun predict(hourDist: Map<Int, Int>, dayDist: Map<Int, Int>): RiskPrediction {
        if (hourDist.isEmpty()) {
            return RiskPrediction(0, 0, false, 1f, RiskLevel.LOW)
        }

        val peakEntry = hourDist.maxByOrNull { it.value }
            ?: return RiskPrediction(0, 0, false, 1f, RiskLevel.LOW)

        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val currentHourCount = hourDist[currentHour] ?: 0
        val maxCount = peakEntry.value

        val isRisky = maxCount > 0 && currentHourCount >= maxCount * 0.7f
        val level = when {
            maxCount > 0 && currentHourCount >= maxCount * 0.9f -> RiskLevel.HIGH
            isRisky -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }

        // Weekend multiplier: (weekend per day) / (weekday per day)
        // dayDist comes from SQLite strftime('%w'): 0=Sunday .. 6=Saturday
        val weekendTotal = (dayDist[0] ?: 0) + (dayDist[6] ?: 0)
        val weekdayTotal = (1..5).sumOf { dayDist[it] ?: 0 }
        val multiplier = if (weekdayTotal > 0) (weekendTotal / 2f) / (weekdayTotal / 5f) else 1f

        return RiskPrediction(
            peakHour = peakEntry.key,
            peakHourCount = peakEntry.value,
            isCurrentHourRisky = isRisky,
            weekendMultiplier = multiplier,
            riskLevel = level
        )
    }
}
