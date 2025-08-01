package com.lakna.finexa

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SavingsScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.savings_screen)

        calculateAndDisplayTotalSavings()

        val btnTravel = findViewById<ImageView>(R.id.saveTravel)
        btnTravel.setOnClickListener {
            val intent = Intent(this, TravelScreen::class.java)
            startActivity(intent)
            finish()
        }

        val btnHouse = findViewById<ImageView>(R.id.saveHouse)
        btnHouse.setOnClickListener {
            val intent = Intent(this, HouseScreen::class.java)
            startActivity(intent)
            finish()
        }

        val btnCar = findViewById<ImageView>(R.id.saveCar)
        btnCar.setOnClickListener {
            val intent = Intent(this, CarScreen::class.java)
            startActivity(intent)
            finish()
        }

        val savingBack = findViewById<ImageView>(R.id.savingBack)
        savingBack.setOnClickListener {
            val intent = Intent(this, CategoryScreen::class.java)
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
            val intent = Intent(this, ProfileScreen::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun calculateAndDisplayTotalSavings() {
        val prefs = getSharedPreferences("SavingPrefs", MODE_PRIVATE)
        val categories = listOf("savings_travel", "savings_house", "savings_car")
        var totalSaving = 0.0
        
        for (category in categories) {
            val json = prefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<SavingModel>>() {}.type
                val categorySavings = Gson().fromJson<MutableList<SavingModel>>(json, type)
                totalSaving += categorySavings.sumOf { 
                    it.amount.replace("LKR ", "").replace(",", "").toDouble() 
                }
            }
        }

        val totalSavingTextView = findViewById<TextView>(R.id.savingsTotSave)
        totalSavingTextView.text = String.format("LKR %,.2f", totalSaving)

        val totalBalanceTextView = findViewById<TextView>(R.id.savingsBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
    }

    private fun calculateAndDisplayTotalExpenses() {
        val savingPrefs = getSharedPreferences("SavingPrefs", MODE_PRIVATE)
        val json = savingPrefs.getString("savings_travel", null)
        var totalExpense = 0.0
        
        if (json != null) {
            val type = object : TypeToken<MutableList<SavingModel>>() {}.type
            val categorySavings = Gson().fromJson<MutableList<SavingModel>>(json, type)
            totalExpense = categorySavings.sumOf { 
                it.amount.replace("LKR ", "").replace(",", "").toDouble() 
            }
        }

        val totalExpenseTextView = findViewById<TextView>(R.id.savingsTotSave)
        totalExpenseTextView.text = String.format("LKR %,.2f", totalExpense)

        val totalBalanceTextView = findViewById<TextView>(R.id.savingsBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
    }

    override fun onResume() {
        super.onResume()
        calculateAndDisplayTotalSavings()
    }
}