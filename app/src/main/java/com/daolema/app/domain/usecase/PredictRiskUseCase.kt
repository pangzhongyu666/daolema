package com.daolema.app.domain.usecase

import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.engine.RiskEngine
import com.daolema.app.domain.model.RiskPrediction
import javax.inject.Inject

class PredictRiskUseCase @Inject constructor(
    private val repo: RecordRepository
) {
    suspend operator fun invoke(): RiskPrediction {
        val hourDist = repo.getHourlyDistribution().associate { it.hour to it.count }
        val dayDist = repo.getDayOfWeekDistribution().associate { it.hour to it.count }
        return RiskEngine.predict(hourDist, dayDist)
    }
}
