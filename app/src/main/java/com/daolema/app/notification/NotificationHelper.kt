package com.daolema.app.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.daolema.app.MainActivity
import com.daolema.app.R
import com.daolema.app.data.db.AppDatabase
import com.daolema.app.security.KeyManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class DailyNotificationReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val notificationHelper = NotificationHelper(context)
        notificationHelper.checkAndSendStreakNotification()
    }
}

class NotificationHelper(private val context: Context) {
    
    companion object {
        const val CHANNEL_ID_STREAK = "streak_notification"
        const val NOTIFICATION_ID_STREAK = 1000
        const val REQUEST_CODE_DAILY = 1001
        
        fun scheduleDailyNotification(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 8)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            
            val intent = Intent(context, DailyNotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_DAILY,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
        
        fun cancelDailyNotification(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, DailyNotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_DAILY,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            val streakChannel = NotificationChannel(
                CHANNEL_ID_STREAK,
                "连续天数提醒",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "连续坚持提醒通知"
                enableVibration(true)
            }
            
            notificationManager.createNotificationChannel(streakChannel)
        }
    }

    fun checkAndSendStreakNotification() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val passphrase = KeyManager.getOrCreatePassphrase(context)
                val db = AppDatabase.create(context, passphrase)
                val streakDao = db.streakDao()
                
                val currentStreak = streakDao.getLatestSync()
                val streakDays = currentStreak?.daysCount ?: 0
                
                if (streakDays >= 3) {
                    showStreakNotification(streakDays)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun sendTestNotification(streakDays: Int) {
        showStreakNotification(streakDays)
    }

    private fun showStreakNotification(streakDays: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = "💪 坚持第${streakDays}天！"
        val message = "你已经${streakDays}天没有导了，再接再厉！继续保持！"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_STREAK)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_STREAK + streakDays, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted
        }
    }
}
