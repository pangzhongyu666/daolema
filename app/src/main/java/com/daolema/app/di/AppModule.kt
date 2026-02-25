package com.daolema.app.di

import android.content.Context
import com.daolema.app.backup.CloudBackupManager
import com.daolema.app.data.db.AppDatabase
import com.daolema.app.data.db.dao.*
import com.daolema.app.notification.NotificationHelper
import com.daolema.app.security.KeyManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        val passphrase = KeyManager.getOrCreatePassphrase(context)
        return AppDatabase.create(context, passphrase)
    }

    @Provides
    fun provideRecordDao(db: AppDatabase): RecordDao = db.recordDao()

    @Provides
    fun provideAchievementDao(db: AppDatabase): AchievementDao = db.achievementDao()

    @Provides
    fun provideChallengeDao(db: AppDatabase): ChallengeDao = db.challengeDao()

    @Provides
    fun provideGoalDao(db: AppDatabase): GoalDao = db.goalDao()

    @Provides
    fun provideStreakDao(db: AppDatabase): StreakDao = db.streakDao()

    @Provides
    @Singleton
    fun provideNotificationHelper(@ApplicationContext context: Context): NotificationHelper {
        return NotificationHelper(context)
    }

    @Provides
    @Singleton
    fun provideCloudBackupManager(
        @ApplicationContext context: Context,
        recordDao: RecordDao,
        streakDao: StreakDao,
        challengeDao: ChallengeDao,
        achievementDao: AchievementDao
    ): CloudBackupManager {
        return CloudBackupManager(context, recordDao, streakDao, challengeDao, achievementDao)
    }
}
