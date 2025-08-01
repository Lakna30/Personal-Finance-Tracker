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

class TravelScreen : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SavingAdapter
    private var savingList = mutableListOf<SavingModel>()
    private var allSavings = mutableListOf<SavingModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.travel_screen)

        recyclerView = findViewById(R.id.travelRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = SavingAdapter(savingList, applicationContext, "savings_travel")
        recyclerView.adapter = adapter

        loadSavings()

        findViewById<Button>(R.id.viewAllTravelButton).setOnClickListener {
            viewAllSavings()
        }

        val btnAddTravel = findViewById<Button>(R.id.btnAddTravel)
        btnAddTravel.setOnClickListener {
            val intent = Intent(this, AddSavingsScreen::class.java)
            intent.putExtra("categoryKey", "savings_travel")
            startActivity(intent)
        }

        findViewById<ImageView>(R.id.calendarIconTravel).setOnClickListener {
            showMonthYearPicker()
        }

        val backArrow = findViewById<ImageView>(R.id.travelBack)
        backArrow.setOnClickListener {
            val intent = Intent(this, SavingsScreen::class.java)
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

    private fun loadSavings() {
        val prefs = getSharedPreferences("SavingPrefs", MODE_PRIVATE)
        val json = prefs.getString("savings_travel", null)
        if (json != null) {
            val type = object : TypeToken<MutableList<SavingModel>>() {}.type
            savingList = Gson().fromJson(json, type)
            // Sort by date in descending order
            savingList.sortByDescending { it.date }
            allSavings = savingList.toMutableList()
            adapter.updateList(savingList)
            calculateAndDisplayTotalExpenses()
        }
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

        val totalExpenseTextView = findViewById<TextView>(R.id.travelTotSave)
        totalExpenseTextView.text = String.format("LKR %,.2f", totalExpense)

        val totalBalanceTextView = findViewById<TextView>(R.id.travelBalance)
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
                filterSavingsByMonth(selectedYear, selectedMonth)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun filterSavingsByMonth(year: Int, month: Int) {
        val filteredList = savingList.filter {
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

    private fun viewAllSavings() {
        adapter.updateList(allSavings)
        calculateAndDisplayTotalExpenses()
    }

    override fun onResume() {
        super.onResume()
        loadSavings()
    }
}