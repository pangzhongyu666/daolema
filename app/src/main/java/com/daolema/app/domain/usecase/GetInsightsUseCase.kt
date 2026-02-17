package com.daolema.app.domain.usecase

import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.engine.InsightEngine
import com.daolema.app.domain.model.Insight
import javax.inject.Inject

class GetInsightsUseCase @Inject constructor(
    private val repo: RecordRepository
) {
    suspend operator fun invoke(): List<Insight> {
        val records = repo.getAll()
        return InsightEngine.generate(records)
    }
}
