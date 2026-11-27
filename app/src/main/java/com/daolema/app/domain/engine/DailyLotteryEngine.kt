package com.daolema.app.domain.engine

import com.daolema.app.data.db.entity.Record
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

data class LotteryOdds(
    val allowChancePercent: Int,
    val recent7DaysCount: Int,
    val todayCount: Int,
    val daysSinceLast: Int?,
    val challengeAdjusted: Boolean,
    val goalLimitAdjusted: Boolean
) {
    val abstainChancePercent: Int get() = 100 - allowChancePercent
}

data class SavedDailyLottery(
    val dateKey: String,
    val isAllowed: Boolean,
    val chancePercent: Int,
    val quote: String
)

object DailyLotteryEngine {

    const val MIN_CHANCE = 10
    const val MAX_CHANCE = 50
    private const val DECAY_BASE = 0.72
    private const val FREQUENCY_SLOPE = 0.85

    private val allowQuotes = listOf(
        "顺其自然，适可而止。",
        "偶尔松弛，亦可自持。",
        "张弛有度，不必自责。",
        "随心一次，之后归于平静。"
    )

    private val abstainQuotes = listOf(
        "起身喝杯温水，出去走十分钟。",
        "念起即觉，觉之即无，把精力留给更重要的事。",
        "做十几个俯卧撑，把躁动化作汗水。",
        "放下手机片刻，读几页书或听一首安静的歌。",
        "守住今天，明天会更轻盈。"
    )

    /**
     * 计算今日抽到「放行（可导）」的概率：
     * - 最近 14 日频率越高（且越靠近今天），时间衰减频率分越高，概率越低；
     * - 严格封顶 50%，保底 10%；
     * - 若今天已有记录，直接压至保底 10%；
     * - 若有进行中挑战（×0.80）或已达减频上限（×0.85），轻度下调（合计最低 ×0.70）。
     */
    fun calculateOdds(
        records: List<Record>,
        hasActiveChallenge: Boolean = false,
        hasReachedOrExceededLimit: Boolean = false,
        nowMillis: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault()
    ): LotteryOdds {
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        var weightedFreq = 0.0
        var recent7Days = 0
        var todayCount = 0
        var minDiffDays: Int? = null

        for (record in records) {
            if (record.timestamp > nowMillis) continue
            val recordDate = Instant.ofEpochMilli(record.timestamp).atZone(zone).toLocalDate()
            val diffDays = ChronoUnit.DAYS.between(recordDate, today).toInt()
            if (diffDays < 0) continue

            if (minDiffDays == null || diffDays < minDiffDays) {
                minDiffDays = diffDays
            }
            if (diffDays == 0) todayCount++
            if (diffDays in 0..6) recent7Days++
            if (diffDays in 0..13) {
                weightedFreq += DECAY_BASE.pow(diffDays.toDouble())
            }
        }

        if (todayCount > 0) {
            return LotteryOdds(
                allowChancePercent = MIN_CHANCE,
                recent7DaysCount = recent7Days,
                todayCount = todayCount,
                daysSinceLast = 0,
                challengeAdjusted = false,
                goalLimitAdjusted = false
            )
        }

        var chance = MAX_CHANCE.toDouble() / (1.0 + FREQUENCY_SLOPE * weightedFreq)

        var multiplier = 1.0
        if (hasActiveChallenge) multiplier *= 0.80
        if (hasReachedOrExceededLimit) multiplier *= 0.85
        if (multiplier < 0.70) multiplier = 0.70
        chance *= multiplier

        val finalPercent = chance.roundToInt().coerceIn(MIN_CHANCE, MAX_CHANCE)
        return LotteryOdds(
            allowChancePercent = finalPercent,
            recent7DaysCount = recent7Days,
            todayCount = todayCount,
            daysSinceLast = minDiffDays,
            challengeAdjusted = hasActiveChallenge,
            goalLimitAdjusted = hasReachedOrExceededLimit
        )
    }

    fun draw(
        odds: LotteryOdds,
        today: LocalDate = LocalDate.now(),
        random: Random = Random.Default
    ): SavedDailyLottery {
        val roll = random.nextInt(100) // 0..99
        val isAllowed = roll < odds.allowChancePercent
        val pool = if (isAllowed) allowQuotes else abstainQuotes
        val quote = pool[random.nextInt(pool.size)]
        return SavedDailyLottery(
            dateKey = today.toString(),
            isAllowed = isAllowed,
            chancePercent = odds.allowChancePercent,
            quote = quote
        )
    }
}
