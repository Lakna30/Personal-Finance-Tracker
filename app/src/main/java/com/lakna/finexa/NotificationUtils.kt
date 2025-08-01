package com.lakna.finexa

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.*

class NotificationUtils(private val context: Context) {
    companion object {
        private const val TAG = "NotificationUtils"
        const val BUDGET_CHANNEL_ID = "budget_alerts"
        const val REMINDER_CHANNEL_ID = "daily_reminders"
        const val BUDGET_NOTIFICATION_ID = 1
        const val REMINDER_NOTIFICATION_ID = 2
    }

    private val notificationManager: NotificationManager by lazy {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val budgetChannel = NotificationChannel(
                BUDGET_CHANNEL_ID,
                "Budget Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Budget alert notifications"
                enableLights(true)
                lightColor = Color.RED
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
                setShowBadge(true)
            }

            try {
                notificationManager.createNotificationChannel(budgetChannel)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun showBudgetAlert(monthlyExpense: Double, monthlyBudget: Double) {
        // Only show notification if budget is set and expenses are significant
        if (monthlyBudget <= 0) {
            return
        }

        val percentage = (monthlyExpense / monthlyBudget * 100).toInt()
        
        // Only show notification if approaching or exceeding budget
        if (percentage < 80) {
            return
        }

        try {
            val intent = Intent(context, TransactionsScreen::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                pendingIntentFlags
            )

            val message = when {
                percentage >= 100 -> "Monthly budget exceeded! (${percentage}%)\nSpent: LKR ${String.format("%,.2f", monthlyExpense)} of LKR ${String.format("%,.2f", monthlyBudget)}"
                percentage >= 90 -> "Warning: ${percentage}% of monthly budget used\nSpent: LKR ${String.format("%,.2f", monthlyExpense)} of LKR ${String.format("%,.2f", monthlyBudget)}"
                else -> "Approaching monthly budget limit (${percentage}%)\nSpent: LKR ${String.format("%,.2f", monthlyExpense)} of LKR ${String.format("%,.2f", monthlyBudget)}"
            }

            val notification = NotificationCompat.Builder(context, BUDGET_CHANNEL_ID)
                .setSmallIcon(R.drawable.notification)
                .setContentTitle("Monthly Budget Alert")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setColor(Color.RED)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build()

            notificationManager.notify(BUDGET_NOTIFICATION_ID, notification)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showDailyReminder() {
        if (!hasNotificationPermission()) {
            return
        }

        val intent = Intent(context, AddExpensesScreen::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.notification)
            .setContentTitle("Track Your Expenses")
            .setContentText("Don't forget to record your expenses for today!")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Don't forget to record your expenses for today! Keeping track helps you stay within your budget."))
            .setColor(Color.BLUE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(REMINDER_NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Handle the security exception
        }
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
} 