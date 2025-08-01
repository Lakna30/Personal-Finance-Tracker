package com.lakna.finexa

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*
import android.media.MediaScannerConnection

class TransactionsScreen : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TransactionAdapter
    private var transactionList = mutableListOf<TransactionModel>()
    private var allTransactions = mutableListOf<TransactionModel>()

    companion object {
        private const val CREATE_FILE = 1
        private const val PICK_JSON_FILE = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request storage permission if needed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
            }
        }
        
        setContentView(R.layout.transaction_screen)

        calculateAndDisplayTotalExpenses()

        recyclerView = findViewById(R.id.transactionRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TransactionAdapter(transactionList, applicationContext)
        recyclerView.adapter = adapter

        loadTransactions()

        findViewById<Button>(R.id.viewAllTransactionButton).setOnClickListener {
            viewAllTransactions()
        }

        findViewById<Button>(R.id.btnDownload).setOnClickListener {
            downloadTransactions()
        }

        findViewById<Button>(R.id.btnRestore).setOnClickListener {
            restoreTransactions()
        }

        val calendarIcon = findViewById<ImageView>(R.id.calendarIconTransaction)
        calendarIcon.setOnClickListener {
            CalendarUtils.showCalendarDialog(this) { month, year ->
                val filteredList = CalendarUtils.filterByMonthAndYear(transactionList, month, year)
                if (filteredList.isNotEmpty()) {
                    adapter.updateList(filteredList as MutableList<TransactionModel>)
                } else {
                    Toast.makeText(this, "No transactions found for selected month and year", Toast.LENGTH_SHORT).show()
                }
            }
        }

        findViewById<ImageView>(R.id.transactionBack).setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        findViewById<ImageView>(R.id.home).setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        findViewById<ImageView>(R.id.analysis).setOnClickListener {
            val intent = Intent(this, AnalysisScreen::class.java)
            startActivity(intent)
            finish()
        }

        findViewById<ImageView>(R.id.profile).setOnClickListener {
            val intent = Intent(this, ProfileScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnCategory = findViewById<ImageView>(R.id.category)
        bottnCategory.setOnClickListener {
            val intent = Intent(this, CategoryScreen::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun loadTransactions() {
        val prefs = getSharedPreferences("IncomePrefs", MODE_PRIVATE)
        val expensePrefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        val gson = Gson()
        val type = object : TypeToken<MutableList<IncomeModel>>() {}.type
        val expenseType = object : TypeToken<MutableList<ExpenseModel>>() {}.type

        transactionList.clear()
        allTransactions.clear()

        // Load all incomes
        val salaryJson = prefs.getString("income_salary", null)
        val othersJson = prefs.getString("income_others", null)

        if (salaryJson != null) {
            val salaryList = gson.fromJson<MutableList<IncomeModel>>(salaryJson, type)
            salaryList.forEach { income ->
                val transaction = TransactionModel(
                    id = income.id,
                    name = income.name,
                    amount = income.amount,
                    date = income.date,
                    category = income.category,
                    type = "Income"
                )
                transactionList.add(transaction)
                allTransactions.add(transaction)
            }
        }

        if (othersJson != null) {
            val othersList = gson.fromJson<MutableList<IncomeModel>>(othersJson, type)
            othersList.forEach { income ->
                val transaction = TransactionModel(
                    id = income.id,
                    name = income.name,
                    amount = income.amount,
                    date = income.date,
                    category = income.category,
                    type = "Income"
                )
                transactionList.add(transaction)
                allTransactions.add(transaction)
            }
        }

        // Load all expenses
        val expenseCategories = arrayOf(
            "expenses_food", "expenses_transport", "expenses_medicine",
            "expenses_grocery", "expenses_rent", "expenses_gifts",
            "expenses_entertainment"
        )

        expenseCategories.forEach { category ->
            val json = expensePrefs.getString(category, null)
            if (json != null) {
                val expenseList = gson.fromJson<MutableList<ExpenseModel>>(json, expenseType)
                expenseList.forEach { expense ->
                    val transaction = TransactionModel(
                        id = expense.id,
                        name = expense.name,
                        amount = expense.amount,
                        date = expense.date,
                        category = expense.category,
                        type = "Expense"
                    )
                    transactionList.add(transaction)
                    allTransactions.add(transaction)
                }
            }
        }

        // Sort by date in descending order
        transactionList.sortByDescending { it.date }
        allTransactions.sortByDescending { it.date }
        adapter.updateList(transactionList)
    }

    private fun viewAllTransactions() {
        adapter.updateList(allTransactions)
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

        val totalExpenseTextView = findViewById<TextView>(R.id.transactionTotEx)
        totalExpenseTextView.text = String.format("LKR %,.2f", totalExpense + totalSavings)

        val totalBalanceTextView = findViewById<TextView>(R.id.transactionBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
    }

    private fun downloadTransactions() {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "transactions_$timestamp.json"
            
            // Save to internal storage
            val internalFile = File(filesDir, fileName)
            
            // Convert transactions to JSON
            val gson = Gson()
            val jsonString = gson.toJson(allTransactions)
            
            // Write JSON data to internal storage
            internalFile.writeText(jsonString)
            
            // Also save to Downloads folder for easy access
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val downloadFile = File(downloadsDir, fileName)
            downloadFile.writeText(jsonString)
            
            // Debug logging
            Log.d("TransactionsScreen", "Internal file path: ${internalFile.absolutePath}")
            Log.d("TransactionsScreen", "Internal file exists: ${internalFile.exists()}")
            Log.d("TransactionsScreen", "Download file path: ${downloadFile.absolutePath}")
            Log.d("TransactionsScreen", "Download file exists: ${downloadFile.exists()}")
            Log.d("TransactionsScreen", "Files in internal directory: ${filesDir.list()?.joinToString()}")
            
            // Ensure the files are visible to the MediaScanner
            MediaScannerConnection.scanFile(
                this,
                arrayOf(internalFile.absolutePath, downloadFile.absolutePath),
                null
            ) { path, uri ->
                Log.d("TransactionsScreen", "Scanned $path")
                Log.d("TransactionsScreen", "-> uri=$uri")
            }
            
            Toast.makeText(this, "Files saved to internal storage and Downloads folder: $fileName", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("TransactionsScreen", "Error saving file", e)
            Toast.makeText(this, "Failed to save file: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun restoreTransactions() {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
            }
            startActivityForResult(intent, PICK_JSON_FILE)
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to initiate restore: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_JSON_FILE && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                try {
                    val jsonString = contentResolver.openInputStream(uri)?.bufferedReader().use { it?.readText() }
                    if (jsonString != null) {
                        val gson = Gson()
                        val type = object : TypeToken<List<TransactionModel>>() {}.type
                        val restoredTransactions = gson.fromJson<List<TransactionModel>>(jsonString, type)
                        
                        // Process restored transactions
                        processRestoredTransactions(restoredTransactions)
                        
                        Toast.makeText(this, "Transactions restored successfully", Toast.LENGTH_SHORT).show()
                        
                        // Reload transactions to update the view
                        loadTransactions()
                    }
                } catch (e: Exception) {
                    Log.e("TransactionsScreen", "Error restoring file", e)
                    Toast.makeText(this, "Failed to restore file: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun processRestoredTransactions(transactions: List<TransactionModel>) {
        val expensePrefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        val incomePrefs = getSharedPreferences("IncomePrefs", MODE_PRIVATE)
        
        // Group transactions by type and category
        val expensesByCategory = mutableMapOf<String, MutableList<ExpenseModel>>()
        val incomesByCategory = mutableMapOf<String, MutableList<IncomeModel>>()
        
        transactions.forEach { transaction ->
            when (transaction.type) {
                "Expense" -> {
                    val expenses = expensesByCategory.getOrPut(transaction.category) { mutableListOf() }
                    expenses.add(ExpenseModel(
                        id = transaction.id,
                        name = transaction.name,
                        amount = transaction.amount,
                        date = transaction.date,
                        category = transaction.category
                    ))
                }
                "Income" -> {
                    val incomes = incomesByCategory.getOrPut(transaction.category) { mutableListOf() }
                    incomes.add(IncomeModel(
                        id = transaction.id,
                        name = transaction.name,
                        amount = transaction.amount,
                        date = transaction.date,
                        category = transaction.category
                    ))
                }
            }
        }
        
        // Save expenses to SharedPreferences
        val expenseEditor = expensePrefs.edit()
        val gson = Gson()
        expensesByCategory.forEach { (category, expenses) ->
            expenseEditor.putString(category, gson.toJson(expenses))
        }
        expenseEditor.apply()
        
        // Save incomes to SharedPreferences
        val incomeEditor = incomePrefs.edit()
        incomesByCategory.forEach { (category, incomes) ->
            incomeEditor.putString(category, gson.toJson(incomes))
        }
        incomeEditor.apply()
    }

    override fun onResume() {
        super.onResume()
        loadTransactions()
        calculateAndDisplayTotalExpenses()
    }
}