package com.lakna.finexa

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import java.util.*

class ReminderService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var notificationUtils: NotificationUtils

    override fun onCreate() {
        super.onCreate()
        notificationUtils = NotificationUtils(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        scheduleDailyReminder()
        return START_STICKY
    }

    private fun scheduleDailyReminder() {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20) // 8 PM
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        val now = Calendar.getInstance()
        if (calendar.before(now)) {
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        val delay = calendar.timeInMillis - now.timeInMillis

        handler.postDelayed({
            notificationUtils.showDailyReminder()
            scheduleDailyReminder()
        }, delay)
    }

    override fun onBind(intent: Intent?): IBinder? = null
} 