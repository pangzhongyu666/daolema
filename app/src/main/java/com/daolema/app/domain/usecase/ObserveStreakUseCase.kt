package com.daolema.app.domain.usecase

import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.repository.RecordRepository
import com.daolema.app.domain.model.StreakState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject

class ObserveStreakUseCase @Inject constructor(
    private val repo: RecordRepository
) {
    private data class Snapshot(
        val latest: Record?,
        val longestStreak: Int,
        val previousStreak: Int
    )

    /**
     * 每秒发送一次 [StreakState]：
     * - 通过 Room Flow 实时监听最新记录变化，变化时立即原子更新快照并推送最新状态
     * - 历史最长/上次天数仅在数据变动时查询，避免每秒轮询数据库
     */
    operator fun invoke(): Flow<StreakState> = channelFlow {
        val snapshotRef = AtomicReference(
            Snapshot(
                latest = repo.getLatest(),
                longestStreak = repo.getLongestStreak(),
                previousStreak = repo.getPreviousStreak()
            )
        )

        fun buildState(): StreakState {
            val snap = snapshotRef.get()
            val current = snap.latest
            return if (current == null) {
                StreakState(0, 0, 0, 0, 0L, false, snap.longestStreak, snap.previousStreak)
            } else {
                val elapsed = (System.currentTimeMillis() - current.timestamp).coerceAtLeast(0L)
                val totalSec = elapsed / 1000L
                val currentDays = (totalSec / 86400L).toInt()
                StreakState(
                    currentDays = currentDays,
                    currentHours = ((totalSec % 86400L) / 3600L).toInt(),
                    currentMinutes = ((totalSec % 3600L) / 60L).toInt(),
                    currentSeconds = (totalSec % 60L).toInt(),
                    totalSeconds = totalSec,
                    isActive = true,
                    longestDays = maxOf(snap.longestStreak, currentDays),
                    previousDays = snap.previousStreak
                )
            }
        }

        val recordJob = launch {
            repo.getRecentFlow(1).collect { records ->
                snapshotRef.set(
                    Snapshot(
                        latest = records.firstOrNull(),
                        longestStreak = repo.getLongestStreak(),
                        previousStreak = repo.getPreviousStreak()
                    )
                )
                send(buildState())
            }
        }

        try {
            while (true) {
                send(buildState())
                delay(1000L)
            }
        } finally {
            recordJob.cancel()
        }
    }
}
