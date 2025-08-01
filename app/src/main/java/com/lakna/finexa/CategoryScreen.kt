package com.lakna.finexa

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CategoryScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.category_screen)

        calculateAndDisplayTotalExpenses()

        val bottnHome = findViewById<ImageView>(R.id.home)
        bottnHome.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        findViewById<ImageView>(R.id.analysis).setOnClickListener {
            val intent = Intent(this, AnalysisScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnTransaction = findViewById<ImageView>(R.id.transactions)
        bottnTransaction.setOnClickListener {
            val intent = Intent(this, TransactionsScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnProfile = findViewById<ImageView>(R.id.profile)
        bottnProfile.setOnClickListener {
            val intent = Intent(this, ProfileScreen::class.java)
            startActivity(intent)
            finish()
        }

        val backArrow = findViewById<ImageView>(R.id.categoryBack)
        backArrow.setOnClickListener {
            val intent = Intent(this, ExpenseScreen::class.java)
            startActivity(intent)
            finish()
        }

        val food = findViewById<ImageView>(R.id.categoryFood)
        food.setOnClickListener {
            val intent = Intent(this, FoodScreen::class.java)
            startActivity(intent)
            finish()
        }

        val transport = findViewById<ImageView>(R.id.categoryTransport)
        transport.setOnClickListener {
            val intent = Intent(this, TransportScreen::class.java)
            startActivity(intent)
            finish()
        }

        val medicine = findViewById<ImageView>(R.id.categoryMedicine)
        medicine.setOnClickListener {
            val intent = Intent(this, MedicineScreen::class.java)
            startActivity(intent)
            finish()
        }

        val groceries = findViewById<ImageView>(R.id.categoryGroceries)
        groceries.setOnClickListener {
            val intent = Intent(this, GroceryScreen::class.java)
            startActivity(intent)
            finish()
        }

        val rent = findViewById<ImageView>(R.id.categoryRent)
        rent.setOnClickListener {
            val intent = Intent(this, RentScreen::class.java)
            startActivity(intent)
            finish()
        }

        val gifts = findViewById<ImageView>(R.id.categoryGifts)
        gifts.setOnClickListener {
            val intent = Intent(this, GiftsScreen::class.java)
            startActivity(intent)
            finish()
        }

        val categorySaving = findViewById<ImageView>(R.id.categorySavings)
        categorySaving.setOnClickListener {
            val intent = Intent(this, SavingsScreen::class.java)
            startActivity(intent)
        }

        val entertainment = findViewById<ImageView>(R.id.categoryEntertainment)
        entertainment.setOnClickListener {
            val intent = Intent(this, EntertainmentScreen::class.java)
            startActivity(intent)
            finish()
        }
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

        val totalExpenseTextView = findViewById<TextView>(R.id.categoryTotEx)
        totalExpenseTextView.text = String.format("LKR %,.2f", totalExpense + totalSavings)

        val totalBalanceTextView = findViewById<TextView>(R.id.categoryBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
    }

    override fun onResume() {
        super.onResume()
        calculateAndDisplayTotalExpenses()
    }
}