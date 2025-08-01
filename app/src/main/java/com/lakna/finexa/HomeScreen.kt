package com.lakna.finexa

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class HomeScreen : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var gson: Gson
    private lateinit var budgetAmountTextView: TextView
    private lateinit var budgetProgressTextView: TextView
    private lateinit var budgetProgressBar: ProgressBar
    private lateinit var budgetWarningTextView: TextView
    private lateinit var editBudgetImageView: ImageView

    companion object {
        var hasShownBudgetNotification = false  // ✅ This flag ensures the alert is shown only once per app launch
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home_screen)

        prefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        gson = Gson()

        budgetAmountTextView = findViewById(R.id.budgetAmount)
        budgetProgressTextView = findViewById(R.id.budgetProgress)
        budgetProgressBar = findViewById(R.id.budgetProgressBar)
        budgetWarningTextView = findViewById(R.id.budgetWarning)
        editBudgetImageView = findViewById(R.id.editBudget)

        loadAndDisplayBudget()

        editBudgetImageView.setOnClickListener {
            showEditBudgetDialog()
        }

        calculateAndDisplayTotalExpenses()

        findViewById<ImageView>(R.id.profile).setOnClickListener {
            startActivity(Intent(this, ProfileScreen::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.category).setOnClickListener {
            startActivity(Intent(this, CategoryScreen::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.transactions).setOnClickListener {
            startActivity(Intent(this, TransactionsScreen::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.analysis).setOnClickListener {
            startActivity(Intent(this, AnalysisScreen::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnHomeViewIncome).setOnClickListener {
            startActivity(Intent(this, IncomeScreen::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnHomeViewExpense).setOnClickListener {
            startActivity(Intent(this, ExpenseScreen::class.java))
            finish()
        }
    }

    private fun loadAndDisplayBudget() {
        val monthlyBudget = prefs.getFloat("monthly_budget", 0f)
        budgetAmountTextView.text = String.format("LKR %,.2f", monthlyBudget)

        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        val expenseCategories = listOf(
            "expenses_food", "expenses_transport", "expenses_medicine",
            "expenses_grocery", "expenses_rent", "expenses_gifts", "expenses_entertainment"
        )

        var totalExpenses = 0.0
        for (category in expenseCategories) {
            val json = prefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                val categoryExpenses = gson.fromJson<MutableList<ExpenseModel>>(json, type)
                val monthExpenses = categoryExpenses.filter {
                    val expenseDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(it.date)
                    val expenseCalendar = Calendar.getInstance()
                    expenseCalendar.time = expenseDate
                    expenseCalendar.get(Calendar.MONTH) == currentMonth
                }
                totalExpenses += monthExpenses.sumOf {
                    it.amount.replace("LKR ", "").replace(",", "").toDouble()
                }
            }
        }

        if (monthlyBudget > 0) {
            val progress = (totalExpenses / monthlyBudget * 100).toInt()
            budgetProgressBar.progress = progress
            budgetProgressTextView.text = "$progress% of budget used"

            when {
                progress >= 100 -> {
                    budgetWarningTextView.text = "Budget exceeded!"
                    budgetWarningTextView.visibility = View.VISIBLE
                    budgetProgressBar.progressTintList =
                        android.content.res.ColorStateList.valueOf(getColor(R.color.red))
                }
                progress >= 80 -> {
                    budgetWarningTextView.text = "Approaching budget limit"
                    budgetWarningTextView.visibility = View.VISIBLE
                    budgetProgressBar.progressTintList =
                        android.content.res.ColorStateList.valueOf(getColor(R.color.yellow))
                }
                else -> {
                    budgetWarningTextView.visibility = View.GONE
                    budgetProgressBar.progressTintList =
                        android.content.res.ColorStateList.valueOf(getColor(R.color.green))
                }
            }
        }
    }

    private fun checkMonthlyBudgetAndNotify() {
        if (hasShownBudgetNotification) return  // ✅ Prevent showing notification more than once per app launch

        val expensePrefs = getSharedPreferences("ExpensePrefs", Context.MODE_PRIVATE)
        val monthlyBudget = expensePrefs.getFloat("monthly_budget", 0f)

        if (monthlyBudget > 0) {
            var monthlyExpense = 0.0

            val calendar = Calendar.getInstance()
            val currentMonth = calendar.get(Calendar.MONTH)
            val currentYear = calendar.get(Calendar.YEAR)

            val expenseCategories = listOf(
                "expenses_food", "expenses_transport", "expenses_medicine",
                "expenses_grocery", "expenses_rent", "expenses_gifts", "expenses_entertainment"
            )

            for (category in expenseCategories) {
                val json = expensePrefs.getString(category, null)
                if (json != null) {
                    val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                    val categoryExpenses = Gson().fromJson<MutableList<ExpenseModel>>(json, type)
                    monthlyExpense += categoryExpenses.filter { expense ->
                        val expenseDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(expense.date)
                        val expenseCalendar = Calendar.getInstance()
                        expenseCalendar.time = expenseDate
                        expenseCalendar.get(Calendar.MONTH) == currentMonth &&
                                expenseCalendar.get(Calendar.YEAR) == currentYear
                    }.sumOf {
                        it.amount.replace("LKR ", "").replace(",", "").toDouble()
                    }
                }
            }

            val notificationUtils = NotificationUtils(this)
            notificationUtils.showBudgetAlert(monthlyExpense, monthlyBudget.toDouble())
            hasShownBudgetNotification = true  // ✅ Set the flag after showing
        }
    }

    private fun showEditBudgetDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Set Monthly Budget")

        val input = EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        input.hint = "Enter amount"
        builder.setView(input)

        builder.setPositiveButton("Set") { dialog, _ ->
            val amount = input.text.toString().toFloatOrNull()
            if (amount != null && amount >= 0) {
                prefs.edit().putFloat("monthly_budget", amount).apply()
                loadAndDisplayBudget()
                Toast.makeText(this, "Budget updated successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.cancel()
        }

        builder.show()
    }

    private fun calculateAndDisplayTotalExpenses() {
        val expensePrefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        val savingPrefs = getSharedPreferences("SavingPrefs", MODE_PRIVATE)

        var yearlyExpense = 0.0
        var yearlySavings = 0.0
        var monthlyExpense = 0.0
        var monthlySavings = 0.0

        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        val expenseCategories = listOf(
            "expenses_food", "expenses_transport", "expenses_medicine",
            "expenses_grocery", "expenses_rent", "expenses_gifts", "expenses_entertainment"
        )

        for (category in expenseCategories) {
            val json = expensePrefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                val categoryExpenses = Gson().fromJson<MutableList<ExpenseModel>>(json, type)

                yearlyExpense += categoryExpenses.sumOf {
                    it.amount.replace("LKR ", "").replace(",", "").toDouble()
                }

                monthlyExpense += categoryExpenses.filter { expense ->
                    val expenseDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(expense.date)
                    val expenseCalendar = Calendar.getInstance()
                    expenseCalendar.time = expenseDate
                    expenseCalendar.get(Calendar.MONTH) == currentMonth &&
                            expenseCalendar.get(Calendar.YEAR) == currentYear
                }.sumOf {
                    it.amount.replace("LKR ", "").replace(",", "").toDouble()
                }
            }
        }

        val savingsCategories = listOf("savings_travel", "savings_house", "savings_car")
        for (category in savingsCategories) {
            val json = savingPrefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<SavingModel>>() {}.type
                val categorySavings = Gson().fromJson<MutableList<SavingModel>>(json, type)

                yearlySavings += categorySavings.sumOf {
                    it.amount.replace("LKR ", "").replace(",", "").toDouble()
                }

                monthlySavings += categorySavings.filter { saving ->
                    val savingDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(saving.date)
                    val savingCalendar = Calendar.getInstance()
                    savingCalendar.time = savingDate
                    savingCalendar.get(Calendar.MONTH) == currentMonth &&
                            savingCalendar.get(Calendar.YEAR) == currentYear
                }.sumOf {
                    it.amount.replace("LKR ", "").replace(",", "").toDouble()
                }
            }
        }

        findViewById<TextView>(R.id.homeTotEx).text =
            String.format("LKR %,.2f", yearlyExpense + yearlySavings)

        val totalBalanceTextView = findViewById<TextView>(R.id.homeBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
    }

    override fun onResume() {
        super.onResume()
        loadAndDisplayBudget()
        calculateAndDisplayTotalExpenses()

        if (!hasShownBudgetNotification) {
            checkMonthlyBudgetAndNotify()
        }
    }
}
