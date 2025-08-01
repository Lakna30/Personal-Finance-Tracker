package com.lakna.finexa

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

data class BudgetModel(
    val amount: Double,
    val month: String,
    val category: String
)

class NotificationService(private val context: Context) {
    private val CHANNEL_ID = "budget_alerts"
    private val NOTIFICATION_ID = 1
    private val TAG = "NotificationService"

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Budget Alerts"
            val descriptionText = "Notifications for budget alerts"
            val importance = NotificationManager.IMPORTANCE_MAX
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
                lightColor = android.graphics.Color.RED
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setShowBadge(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun checkAndNotifyBudget(expenseAmount: Double, category: String) {
        val prefs = context.getSharedPreferences("ExpensePrefs", Context.MODE_PRIVATE)
        val monthlyBudget = prefs.getFloat("monthly_budget", 0f)
        
        Log.d(TAG, "Checking budget. Monthly budget: $monthlyBudget")
        
        if (monthlyBudget > 0) {
            val totalExpenses = getTotalExpensesForMonth()
            val remainingBudget = monthlyBudget - totalExpenses
            val percentageUsed = (totalExpenses / monthlyBudget * 100).toInt()
            
            Log.d(TAG, "Detailed calculation:")
            Log.d(TAG, "Total expenses: $totalExpenses")
            Log.d(TAG, "Monthly budget: $monthlyBudget")
            Log.d(TAG, "Percentage used: $percentageUsed%")
            Log.d(TAG, "Remaining budget: $remainingBudget")
            
            if (remainingBudget <= 0) {
                showNotification("Budget Exceeded", "You have exceeded your monthly budget!")
            } else if (remainingBudget <= monthlyBudget * 0.2) {
                showNotification("Budget Warning", "You have used $percentageUsed% of your monthly budget!")
            }
        } else {
            Log.d(TAG, "No monthly budget set")
        }
    }

    private fun getTotalExpensesForMonth(): Double {
        val prefs = context.getSharedPreferences("ExpensePrefs", Context.MODE_PRIVATE)
        val expenseCategories = listOf(
            "expenses_food", "expenses_transport", "expenses_medicine",
            "expenses_grocery", "expenses_rent", "expenses_gifts", "expenses_entertainment"
        )

        var totalExpenses = 0.0
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        Log.d(TAG, "Calculating expenses for month: $currentMonth, year: $currentYear")

        for (category in expenseCategories) {
            val json = prefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                val expenses = Gson().fromJson<MutableList<ExpenseModel>>(json, type)
                val monthExpenses = expenses.filter { expense ->
                    val expenseDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(expense.date)
                    val expenseCalendar = Calendar.getInstance()
                    expenseCalendar.time = expenseDate
                    val matches = expenseCalendar.get(Calendar.MONTH) == currentMonth &&
                            expenseCalendar.get(Calendar.YEAR) == currentYear
                    if (matches) {
                        Log.d(TAG, "Including expense: ${expense.amount} from ${expense.date}")
                    }
                    matches
                }
                val categoryTotal = monthExpenses.sumOf { 
                    val amount = it.amount.replace("LKR ", "").replace(",", "").toDouble()
                    Log.d(TAG, "Processing amount: ${it.amount} -> $amount")
                    amount
                }
                totalExpenses += categoryTotal
                Log.d(TAG, "Category $category total: $categoryTotal")
            }
        }
        Log.d(TAG, "Final total expenses: $totalExpenses")
        return totalExpenses
    }

    private fun showNotification(title: String, content: String) {
        Log.d(TAG, "Showing notification: $title - $content")
        
        val intent = Intent(context, HomeScreen::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.notification)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(0, 1000, 500, 1000))
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setFullScreenIntent(pendingIntent, true)
            .setOngoing(false)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_ALL)

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(NOTIFICATION_ID, builder.build())
                Log.d(TAG, "Notification sent successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error showing notification: ${e.message}")
            }
        }
    }
} 