package com.lakna.finexa

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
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

class IncomeScreen : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: IncomeAdapter
    private var incomeList = mutableListOf<IncomeModel>()
    private var allIncome = mutableListOf<IncomeModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.income_screen)

        recyclerView = findViewById(R.id.incomesRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = IncomeAdapter(incomeList, applicationContext, "all_incomes")
        recyclerView.adapter = adapter

        loadIncome()
        calculateAndDisplayTotalIncome()

        findViewById<Button>(R.id.viewAllIncomesButton).setOnClickListener {
            viewAllIncome()
        }

        val btnAddIncome = findViewById<Button>(R.id.btnAddIncomes)
        btnAddIncome.setOnClickListener {
            val intent = Intent(this, AddIncomeScreen::class.java)
            startActivity(intent)
        }

        val calendarIcon = findViewById<ImageView>(R.id.calendarIconIncomes)
        calendarIcon.setOnClickListener {
            CalendarUtils.showCalendarDialog(this) { month, year ->
                val filteredList = CalendarUtils.filterByMonthAndYear(incomeList, month, year)
                adapter.updateList(filteredList as MutableList<IncomeModel>)
            }
        }

        val backArrow = findViewById<ImageView>(R.id.incomesBack)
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
            val intent = Intent(this, HomeScreen::class.java)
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

    private fun loadIncome() {
        val prefs = getSharedPreferences("IncomePrefs", MODE_PRIVATE)
        val gson = Gson()
            val type = object : TypeToken<MutableList<IncomeModel>>() {}.type

        // Load both salary and other incomes
        val salaryJson = prefs.getString("income_salary", null)
        val othersJson = prefs.getString("income_others", null)

        incomeList.clear()
        allIncome.clear()

        if (salaryJson != null) {
            val salaryList = gson.fromJson<MutableList<IncomeModel>>(salaryJson, type)
            incomeList.addAll(salaryList)
            allIncome.addAll(salaryList)
        }

        if (othersJson != null) {
            val othersList = gson.fromJson<MutableList<IncomeModel>>(othersJson, type)
            incomeList.addAll(othersList)
            allIncome.addAll(othersList)
        }

        // Sort by date in descending order
        incomeList.sortByDescending { it.date }
        allIncome.sortByDescending { it.date }

            adapter.updateList(incomeList)
        }

    private fun calculateAndDisplayTotalIncome() {
        val prefs = getSharedPreferences("IncomePrefs", MODE_PRIVATE)
        val gson = Gson()
        val type = object : TypeToken<MutableList<IncomeModel>>() {}.type

        var totalIncome = 0.0

        // Calculate total income from all categories
        val incomeCategories = listOf("income_salary", "income_others")
        for (category in incomeCategories) {
            val json = prefs.getString(category, null)
            if (json != null) {
                val categoryIncomes = gson.fromJson<MutableList<IncomeModel>>(json, type)
                totalIncome += categoryIncomes.sumOf { 
                    it.amount.replace("LKR ", "").replace(",", "").toDouble() 
                }
            }
        }

        // Display total income
        val totalIncomeTextView = findViewById<TextView>(R.id.incomeTotEx)
        totalIncomeTextView.text = String.format("LKR %,.2f", totalIncome)

        // Display total balance
        val totalBalanceTextView = findViewById<TextView>(R.id.incomeBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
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
                filterIncomeByMonth(selectedYear, selectedMonth)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun filterIncomeByMonth(year: Int, month: Int) {
        val filteredList = incomeList.filter {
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
    }

    private fun viewAllIncome() {
        adapter.updateList(allIncome)
    }

    override fun onResume() {
        super.onResume()
        loadIncome()
        calculateAndDisplayTotalIncome()
    }
}