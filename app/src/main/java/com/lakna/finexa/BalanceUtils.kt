package com.lakna.finexa

import android.content.Context
import android.widget.TextView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object BalanceUtils {
    fun calculateAndDisplayTotalBalance(context: Context, totalBalanceTextView: TextView) {
        val expensePrefs = context.getSharedPreferences("ExpensePrefs", Context.MODE_PRIVATE)
        val savingPrefs = context.getSharedPreferences("SavingPrefs", Context.MODE_PRIVATE)
        val incomePrefs = context.getSharedPreferences("IncomePrefs", Context.MODE_PRIVATE)
        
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

        val totalBalance = totalIncome - (totalExpense + totalSavings)
        totalBalanceTextView.text = String.format("LKR %,.2f", totalBalance)
    }
} 