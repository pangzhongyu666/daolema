package com.daolema.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.daolema.app.data.db.dao.*
import com.daolema.app.data.db.entity.*
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [Record::class, StreakRecord::class, Achievement::class, Challenge::class, Goal::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
    abstract fun achievementDao(): AchievementDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun goalDao(): GoalDao
    abstract fun streakDao(): StreakDao

    companion object {
        fun create(context: Context, passphrase: ByteArray): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "daolema.db")
                .openHelperFactory(SupportFactory(passphrase))
                .fallbackToDestructiveMigration()
                .build()
    }
}
