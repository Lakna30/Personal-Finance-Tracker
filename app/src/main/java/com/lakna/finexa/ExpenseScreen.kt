package com.lakna.finexa

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ExpenseScreen : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ExpenseAdapter
    private var expenseList = mutableListOf<ExpenseModel>()
    private var allExpenses = mutableListOf<ExpenseModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.expense_screen)

        calculateAndDisplayTotalExpenses()

        recyclerView = findViewById(R.id.expensesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ExpenseAdapter(expenseList, applicationContext, "all_expenses")
        recyclerView.adapter = adapter

        loadExpenses()

        findViewById<Button>(R.id.viewAllExpensesButton).setOnClickListener {
            viewAllExpenses()
        }

        findViewById<Button>(R.id.btnAddExpenses).setOnClickListener {
            val intent = Intent(this, CategoryScreen::class.java)
            startActivity(intent)
        }

        val calendarIcon = findViewById<ImageView>(R.id.calendarIconExpenses)
        calendarIcon.setOnClickListener {
            CalendarUtils.showCalendarDialog(this) { month, year ->
                val filteredList = CalendarUtils.filterByMonthAndYear(expenseList, month, year)
                adapter.updateList(filteredList as MutableList<ExpenseModel>)
            }
        }

        val backArrow = findViewById<ImageView>(R.id.expensesBack)
        backArrow.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnHome = findViewById<ImageView>(R.id.home)
        bottnHome.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnTransactions = findViewById<ImageView>(R.id.transactions)
        bottnTransactions.setOnClickListener {
            val intent = Intent(this, TransactionsScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnAnalyis = findViewById<ImageView>(R.id.analysis)
        bottnAnalyis.setOnClickListener {
            val intent = Intent(this, AnalysisScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnProfile = findViewById<ImageView>(R.id.profile)
        bottnProfile.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun loadExpenses() {
        val prefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        expenseList.clear()
        allExpenses.clear()

        // Define all expense categories
        val categories = listOf(
            "food", "rent", "shopping", "transport", "medicine", 
            "grocery", "gifts", "entertainment", "other"
        )

        // Load expenses from all categories
        for (category in categories) {
            val key = "expenses_$category"
            val json = prefs.getString(key, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                val categoryExpenses = Gson().fromJson<MutableList<ExpenseModel>>(json, type)
                if (categoryExpenses != null) {
                    expenseList.addAll(categoryExpenses)
                    allExpenses.addAll(categoryExpenses)
                }
            }
        }

        // Sort by date in descending order
        expenseList.sortByDescending { it.date }
        allExpenses.sortByDescending { it.date }
        adapter.updateList(expenseList)
    }

    private fun viewAllExpenses() {
        adapter.updateList(allExpenses)
    }

    private fun calculateAndDisplayTotalExpenses() {
        val expensePrefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        val savingPrefs = getSharedPreferences("SavingPrefs", MODE_PRIVATE)
        val incomePrefs = getSharedPreferences("IncomePrefs", MODE_PRIVATE)
        
        val expenseCategories = listOf(
            "expenses_food",
            "expenses_transport",
            "expenses_medicine",
            "expenses_grocery",
            "expenses_rent",
            "expenses_gifts",
            "expenses_entertainment"
        )
        val savingsCategories = listOf(
            "savings_travel",
            "savings_house",
            "savings_car"
        )
        val incomeCategories = listOf(
            "income_salary",
            "income_others"
        )
        
        var totalExpense = 0.0
        var totalSavings = 0.0
        var totalIncome = 0.0
        
        // Calculate total category expenses
        for (category in expenseCategories) {
            val json = expensePrefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                val categoryExpenses = Gson().fromJson<MutableList<ExpenseModel>>(json, type)
                totalExpense += categoryExpenses.sumOf { 
                    it.amount.replace("LKR ", "").replace(",", "").toDouble() 
                }
            }
        }

        // Calculate total savings
        for (category in savingsCategories) {
            val json = savingPrefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<SavingModel>>() {}.type
                val categorySavings = Gson().fromJson<MutableList<SavingModel>>(json, type)
                totalSavings += categorySavings.sumOf { 
                    it.amount.replace("LKR ", "").replace(",", "").toDouble() 
                }
            }
        }

        // Calculate total income
        for (category in incomeCategories) {
            val json = incomePrefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<IncomeModel>>() {}.type
                val categoryIncomes = Gson().fromJson<MutableList<IncomeModel>>(json, type)
                totalIncome += categoryIncomes.sumOf { 
                    it.amount.replace("LKR ", "").replace(",", "").toDouble() 
                }
            }
        }

        val totalExpenseTextView = findViewById<TextView>(R.id.expensesTotEx)
        totalExpenseTextView.text = String.format("LKR %,.2f", totalExpense + totalSavings)

        val totalBalanceTextView = findViewById<TextView>(R.id.expenseBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
    }

    override fun onResume() {
        super.onResume()
        loadExpenses()
        calculateAndDisplayTotalExpenses()
    }
}