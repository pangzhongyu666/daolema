package com.daolema.app.domain.engine

import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.data.db.entity.Goal
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.db.entity.StreakRecord
import com.daolema.app.data.export.ExportManager
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.domain.model.GoalEvaluator
import com.daolema.app.domain.model.GoalType
import com.daolema.app.domain.model.InsightLevel
import com.daolema.app.domain.model.RiskLevel
import com.daolema.app.widget.ZenWidgetSync
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.random.Random

class EngineRegressionTest {

    // region RiskEngine

    @Test
    fun `weekend multiplier uses SQLite day numbering 0=Sunday 6=Saturday`() {
        val hourDist = mapOf(10 to 5)
        // Sunday(0)=4, Saturday(6)=6 -> weekend avg 5/day; Mon-Fri total 10 -> 2/day
        val dayDist = mapOf(0 to 4, 6 to 6, 1 to 2, 2 to 2, 3 to 2, 4 to 2, 5 to 2)

        val prediction = RiskEngine.predict(hourDist, dayDist)

        assertEquals(2.5f, prediction.weekendMultiplier, 0.001f)
    }

    @Test
    fun `weekend multiplier falls back to one when no weekday data`() {
        val hourDist = mapOf(10 to 5)
        val dayDist = mapOf(0 to 4, 6 to 6)

        val prediction = RiskEngine.predict(hourDist, dayDist)

        assertEquals(1f, prediction.weekendMultiplier, 0.001f)
    }

    @Test
    fun `risk is high when current hour count matches the peak`() {
        val hourDist = (0..23).associateWith { 1 }

        val prediction = RiskEngine.predict(hourDist, emptyMap())

        assertEquals(RiskLevel.HIGH, prediction.riskLevel)
        assertTrue(prediction.isCurrentHourRisky)
    }

    @Test
    fun `empty distribution yields low risk`() {
        val prediction = RiskEngine.predict(emptyMap(), emptyMap())

        assertEquals(RiskLevel.LOW, prediction.riskLevel)
        assertFalse(prediction.isCurrentHourRisky)
    }

    // endregion

    // region AchievementEngine

    private val zone: ZoneId = ZoneId.systemDefault()

    private fun recordAt(daysAgo: Int, hour: Int = 10, duration: Int? = null, mood: Int? = null): Record {
        val ts = LocalDateTime.now(zone).minusDays(daysAgo.toLong()).withHour(hour)
            .withMinute(0).withSecond(0).withNano(0)
            .atZone(zone).toInstant().toEpochMilli()
        return Record(timestamp = ts, duration = duration, mood = mood)
    }

    @Test
    fun `streak achievements unlock based on current streak days`() {
        val unlocked = AchievementEngine.check(records = emptyList(), currentStreakDays = 7)

        assertTrue(unlocked.contains(AchievementDef.BEGINNER))
        assertTrue(unlocked.contains(AchievementDef.INTERMEDIATE))
        assertFalse(unlocked.contains(AchievementDef.ADVANCED))
    }

    @Test
    fun `speedrunner requires duration below five minutes`() {
        val fourMinutes = listOf(recordAt(0, duration = 4))
        val fiveMinutes = listOf(recordAt(0, duration = 5))

        assertTrue(AchievementEngine.check(fourMinutes, 0).contains(AchievementDef.SPEEDRUNNER))
        assertFalse(AchievementEngine.check(fiveMinutes, 0).contains(AchievementDef.SPEEDRUNNER))
    }

    @Test
    fun `marathon requires duration over thirty minutes`() {
        val thirtyOne = listOf(recordAt(0, duration = 31))
        val thirty = listOf(recordAt(0, duration = 30))

        assertTrue(AchievementEngine.check(thirtyOne, 0).contains(AchievementDef.MARATHON))
        assertFalse(AchievementEngine.check(thirty, 0).contains(AchievementDef.MARATHON))
    }

    @Test
    fun `daily driver unlocks for activity on three consecutive days`() {
        val records = listOf(recordAt(0), recordAt(1), recordAt(2))

        val unlocked = AchievementEngine.check(records, 0)

        assertTrue(unlocked.contains(AchievementDef.DAILY_DRIVER))
    }

    @Test
    fun `daily driver unlocks even if historical 3-day streak happened earlier`() {
        val records = listOf(recordAt(0), recordAt(5), recordAt(6), recordAt(7))

        val unlocked = AchievementEngine.check(records, 0)

        assertTrue(unlocked.contains(AchievementDef.DAILY_DRIVER))
    }

    @Test
    fun `daily driver does not unlock when a day is missing`() {
        val records = listOf(recordAt(0), recordAt(2), recordAt(3))

        val unlocked = AchievementEngine.check(records, 0)

        assertFalse(unlocked.contains(AchievementDef.DAILY_DRIVER))
    }

    @Test
    fun `challenge achievements follow completed challenge count`() {
        assertTrue(
            AchievementEngine.check(emptyList(), 0, completedChallenges = 1)
                .contains(AchievementDef.CHALLENGE_WINNER)
        )
        assertFalse(
            AchievementEngine.check(emptyList(), 0, completedChallenges = 1)
                .contains(AchievementDef.CHALLENGE_MASTER)
        )
        assertTrue(
            AchievementEngine.check(emptyList(), 0, completedChallenges = 5)
                .contains(AchievementDef.CHALLENGE_MASTER)
        )
    }

    @Test
    fun `fun achievements unlock for shower tag, midnight, multi-daily, and all-day collector`() {
        val baseDay = recordAt(0, hour = 0, mood = 5)
        val sameDayRecords = listOf(
            baseDay.copy(tags = "洗澡,深夜", note = "测试备注"),
            recordAt(0, hour = 7, mood = 4).copy(tags = "清晨,刚醒"),
            recordAt(0, hour = 15, mood = 3).copy(tags = "午休,刷手机"),
            recordAt(1, hour = 20, mood = 4).copy(tags = "睡前")
        )

        val unlocked = AchievementEngine.check(sameDayRecords, 0)

        assertTrue(unlocked.contains(AchievementDef.FIRST_BLOOD))
        assertTrue(unlocked.contains(AchievementDef.SHOWER_THINKER))
        assertTrue(unlocked.contains(AchievementDef.MIDNIGHT_BELL))
        assertTrue(unlocked.contains(AchievementDef.DOUBLE_TAP))
        assertTrue(unlocked.contains(AchievementDef.HAT_TRICK))
        assertTrue(unlocked.contains(AchievementDef.ALL_DAY_COLLECTOR))
        assertTrue(unlocked.contains(AchievementDef.TAG_COLLECTOR))
        assertTrue(unlocked.contains(AchievementDef.ZEN_WEEK))
    }

    @Test
    fun `seven day activity streak and note-mood milestones unlock at threshold`() {
        val records = (0..9).map { i ->
            recordAt(daysAgo = i, hour = 12, mood = 3).copy(note = "随笔 $i")
        }

        val unlocked = AchievementEngine.check(records, 0)

        assertTrue(unlocked.contains(AchievementDef.SEVEN_DAY_ACT))
        assertTrue(unlocked.contains(AchievementDef.MOOD_JOURNALIST))
        assertTrue(unlocked.contains(AchievementDef.WRITER))
    }

    // endregion

    // region InsightEngine

    @Test
    fun `insight engine wraps midnight hour safely without 24-00`() {
        val records = listOf(recordAt(0, hour = 23))
        val insights = InsightEngine.generate(records)

        val peakInsight = insights.first { it.title == "高发时段" }
        assertTrue(peakInsight.description.contains("23:00–00:00"))
    }

    @Test
    fun `insight engine computes positive mood insight for high moods`() {
        val records = listOf(
            recordAt(0, mood = 5),
            recordAt(1, mood = 4),
            recordAt(2, mood = 4)
        )
        val insights = InsightEngine.generate(records)

        val moodInsight = insights.first { it.title == "情绪均值" }
        assertEquals(InsightLevel.POSITIVE, moodInsight.level)
    }

    // endregion

    // region ExportManager

    @Test
    fun `csv export and import preserves commas quotes and newlines`() {
        val original = listOf(
            Record(
                id = 1,
                timestamp = 1_700_000_000_000L,
                duration = 12,
                mood = 4,
                tags = "压力大,睡前",
                note = "测试\"引号\"和,逗号\n以及换行"
            )
        )

        val csv = ExportManager.exportCsv(original)
        val imported = ExportManager.importCsv(csv)

        assertEquals(1, imported.size)
        assertEquals(original[0].timestamp, imported[0].timestamp)
        assertEquals(original[0].duration, imported[0].duration)
        assertEquals(original[0].mood, imported[0].mood)
        assertEquals(original[0].tags, imported[0].tags)
        assertEquals(original[0].note, imported[0].note)
    }

    @Test
    fun `json export and parseAllFromJson round-trips all entities`() {
        val records = listOf(Record(id = 1, timestamp = 1_700_000_000_000L, duration = 10, mood = 3, tags = "独处", note = "hi"))
        val streaks = listOf(StreakRecord(id = 1, startTime = 1_700_000_000_000L, endTime = null, daysCount = 0))
        val achievements = listOf(Achievement(id = "beginner", unlockedAt = 1_700_000_000_000L, notified = true))
        val challenges = listOf(Challenge(id = 1, targetDays = 7, startTime = 1_700_000_000_000L, isActive = true))

        val json = ExportManager.exportJson(records, streaks, achievements, challenges)
        val parsed = ExportManager.parseAllFromJson(json)

        assertEquals(1, parsed.records.size)
        assertEquals(1, parsed.streaks.size)
        assertEquals(1, parsed.achievements.size)
        assertEquals(1, parsed.challenges.size)
        assertEquals("beginner", parsed.achievements.first().id)
        assertEquals(7, parsed.challenges.first().targetDays)
    }

    // endregion

    // region F10 Tag Attribution & F3 Goals & F9 Widget Mask

    @Test
    fun `insight engine computes tag attribution and low mood warning`() {
        val records = listOf(
            recordAt(0, mood = 2).copy(tags = "压力大,刷手机"),
            recordAt(1, mood = 2).copy(tags = "压力大"),
            recordAt(2, mood = 5).copy(tags = "洗澡"),
            recordAt(3, mood = 5).copy(tags = "洗澡"),
            recordAt(4, mood = 4).copy(tags = "压力大")
        )

        val tagStats = InsightEngine.analyzeTags(records)
        assertEquals("压力大", tagStats.first().tag)
        assertEquals(3, tagStats.first().count)
        assertEquals(60, tagStats.first().sharePercent)

        val insights = InsightEngine.generate(records)
        val tagInsight = insights.first { it.title == "高频诱因" }
        assertEquals(InsightLevel.WARNING, tagInsight.level)
        assertTrue(tagInsight.description.contains("压力大"))
    }

    @Test
    fun `goal evaluator evaluates weekly limit, monthly limit, and min interval`() {
        val goals = listOf(
            Goal(id = 1, type = GoalType.WEEKLY_LIMIT.key, value = 2),
            Goal(id = 2, type = GoalType.MONTHLY_LIMIT.key, value = 6),
            Goal(id = 3, type = GoalType.MIN_INTERVAL_DAYS.key, value = 5)
        )

        val progress = GoalEvaluator.evaluate(
            goals = goals,
            weekCount = 1,
            monthCount = 7,
            currentStreakDays = 5,
            hasRecords = true
        )

        assertEquals(3, progress.size)
        assertTrue(progress[0].isWithinPlan) // weekly 1 <= 2
        assertFalse(progress[1].isWithinPlan) // monthly 7 > 6
        assertTrue(progress[2].isWithinPlan) // interval 5 >= 5
    }

    @Test
    fun `zen widget recent 7 day mask shifts cleanly across days`() {
        val today = LocalDate.of(2026, 11, 28)
        val todayTs = today.atTime(10, 0).atZone(zone).toInstant().toEpochMilli()
        val threeDaysAgoTs = today.minusDays(3).atTime(10, 0).atZone(zone).toInstant().toEpochMilli()

        val mask = ZenWidgetSync.computeRecent7DaysMask(
            records = listOf(Record(timestamp = todayTs), Record(timestamp = threeDaysAgoTs)),
            today = today
        )
        val steadyToday = ZenWidgetSync.decodeSteadyDays(mask, today.toString(), today)
        assertEquals(7, steadyToday.size)
        assertFalse(steadyToday[6]) // today has record
        assertFalse(steadyToday[3]) // 3 days ago has record
        assertTrue(steadyToday[5])  // yesterday steady

        // Next day: previous "today" shifts to index 5, new today (index 6) is steady
        val steadyTomorrow = ZenWidgetSync.decodeSteadyDays(mask, today.toString(), today.plusDays(1))
        assertTrue(steadyTomorrow[6])
        assertFalse(steadyTomorrow[5])
    }

    // endregion

    // region DailyLotteryEngine

    @Test
    fun `daily lottery caps at 50 percent when no recent records`() {
        val odds = DailyLotteryEngine.calculateOdds(records = emptyList())
        assertEquals(50, odds.allowChancePercent)
        assertEquals(50, odds.abstainChancePercent)
    }

    @Test
    fun `daily lottery decreases as recent frequency increases and floors at 10 percent today`() {
        val lowFreq = DailyLotteryEngine.calculateOdds(records = listOf(recordAt(daysAgo = 6)))
        val midFreq = DailyLotteryEngine.calculateOdds(records = listOf(recordAt(daysAgo = 1), recordAt(daysAgo = 3)))
        val highFreq = DailyLotteryEngine.calculateOdds(
            records = (1..6).map { recordAt(daysAgo = it) }
        )
        val recordedToday = DailyLotteryEngine.calculateOdds(records = listOf(recordAt(daysAgo = 0, hour = 0)))

        assertTrue(lowFreq.allowChancePercent in 35..50)
        assertTrue(midFreq.allowChancePercent < lowFreq.allowChancePercent)
        assertTrue(highFreq.allowChancePercent < midFreq.allowChancePercent)
        assertTrue(highFreq.allowChancePercent >= 10)
        assertEquals(10, recordedToday.allowChancePercent)
    }

    @Test
    fun `daily lottery applies mild adjustment for active challenge and goal limit`() {
        val base = DailyLotteryEngine.calculateOdds(records = emptyList())
        val withChallenge = DailyLotteryEngine.calculateOdds(
            records = emptyList(),
            hasActiveChallenge = true
        )
        val withBoth = DailyLotteryEngine.calculateOdds(
            records = emptyList(),
            hasActiveChallenge = true,
            hasReachedOrExceededLimit = true
        )

        assertEquals(50, base.allowChancePercent)
        assertEquals(40, withChallenge.allowChancePercent) // 0.80x
        assertEquals(35, withBoth.allowChancePercent)      // floored at 0.70x
        assertTrue(withChallenge.challengeAdjusted)
        assertTrue(withBoth.goalLimitAdjusted)
    }

    @Test
    fun `daily lottery draw respects odds threshold`() {
        val odds = DailyLotteryEngine.calculateOdds(records = emptyList()) // 50%
        val result = DailyLotteryEngine.draw(odds, LocalDate.of(2026, 11, 28), Random(42))
        assertEquals("2026-11-28", result.dateKey)
        assertEquals(50, result.chancePercent)
        assertTrue(result.quote.isNotBlank())
    }

    // endregion
}
