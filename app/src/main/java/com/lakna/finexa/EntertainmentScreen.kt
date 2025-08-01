package com.lakna.finexa

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

class EntertainmentScreen : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ExpenseAdapter
    private var expenseList = mutableListOf<ExpenseModel>()
    private var allExpenses = mutableListOf<ExpenseModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.entertainment_screen)

        recyclerView = findViewById(R.id.entertainmentRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ExpenseAdapter(expenseList, applicationContext, "expenses_entertainment")
        recyclerView.adapter = adapter

        loadExpenses()
        calculateAndDisplayTotalExpenses()

        findViewById<Button>(R.id.viewAllEntertainmentButton).setOnClickListener {
            viewAllExpenses()
        }

        val btnAddFood = findViewById<Button>(R.id.btnAddEntertainment)
        btnAddFood.setOnClickListener {
            val intent = Intent(this, AddExpensesScreen::class.java)
            intent.putExtra("categoryKey", "expenses_entertainment")
            startActivity(intent)
        }

        findViewById<ImageView>(R.id.calendarIconEntertainment).setOnClickListener {
            showMonthYearPicker()
        }

        val backArrow = findViewById<ImageView>(R.id.entertainmentBack)
        backArrow.setOnClickListener {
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
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnAnalyis = findViewById<ImageView>(R.id.analysis)
        bottnAnalyis.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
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
        val json = prefs.getString("expenses_entertainment", null)
        if (json != null) {
            val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
            expenseList = Gson().fromJson(json, type)

            expenseList.sortByDescending { it.date }
            allExpenses = expenseList.toMutableList()
            adapter.updateList(expenseList)
            calculateAndDisplayTotalExpenses()
        }
    }

    private fun showMonthYearPicker() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_month_year_picker, null)
        val spinnerYear = dialogView.findViewById<Spinner>(R.id.spinnerYear)
        val spinnerMonth = dialogView.findViewById<Spinner>(R.id.spinnerMonth)

        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)

        val years = (2000..currentYear).toList().reversed()
        val months = (1..12).map { it.toString().padStart(2, '0') }

        spinnerYear.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, years)
        spinnerMonth.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, months)

        AlertDialog.Builder(this)
            .setTitle("Select Year and Month")
            .setView(dialogView)
            .setPositiveButton("OK") { _, _ ->
                val selectedYear = spinnerYear.selectedItem as Int
                val selectedMonth = (spinnerMonth.selectedItem as String).toInt()
                filterExpensesByMonth(selectedYear, selectedMonth)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun filterExpensesByMonth(year: Int, month: Int) {
        val filteredList = expenseList.filter {
            val dateParts = it.date.split("-")
            if (dateParts.size == 3) {
                val itemYear = dateParts[0].toIntOrNull()
                val itemMonth = dateParts[1].toIntOrNull()
                itemYear == year && itemMonth == month
            } else {
                false
            }
        }.toMutableList()

        adapter.updateList(filteredList)
        calculateAndDisplayTotalExpenses()
    }

    private fun viewAllExpenses() {
        adapter.updateList(allExpenses)
        calculateAndDisplayTotalExpenses()
    }

    private fun calculateAndDisplayTotalExpenses() {
        val expensePrefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        val json = expensePrefs.getString("expenses_entertainment", null)
        var totalExpense = 0.0
        
        if (json != null) {
            val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
            val categoryExpenses = Gson().fromJson<MutableList<ExpenseModel>>(json, type)
            totalExpense = categoryExpenses.sumOf { 
                it.amount.replace("LKR ", "").replace(",", "").toDouble() 
            }
        }

        val totalExpenseTextView = findViewById<TextView>(R.id.entertainmentTotEx)
        totalExpenseTextView.text = String.format("LKR %,.2f", totalExpense)

        val totalBalanceTextView = findViewById<TextView>(R.id.entertainmentBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
    }

    override fun onResume() {
        super.onResume()
        loadExpenses()
    }
}
