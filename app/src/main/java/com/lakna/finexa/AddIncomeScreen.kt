package com.lakna.finexa

import android.app.DatePickerDialog
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatSpinner
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import java.util.*

class AddIncomeScreen : AppCompatActivity() {

    private lateinit var incomeName: EditText
    private lateinit var incomeAmount: EditText
    private lateinit var incomeDate: EditText
    private lateinit var spinner: AppCompatSpinner
    private lateinit var categoryArray: Array<String>
    private var isEdit = false
    private var editingIncomeId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.addincome_screen)

        incomeName = findViewById(R.id.incomeName)
        incomeAmount = findViewById(R.id.incomeAmount)
        incomeDate = findViewById(R.id.incomeDate)
        spinner = findViewById(R.id.incomeCategorySpinner)

        categoryArray = resources.getStringArray(R.array.income_category)
        val adapter = ArrayAdapter(this, R.layout.spinner_item, categoryArray)
        spinner.adapter = adapter

        isEdit = intent.getBooleanExtra("isEdit", false)

        if (isEdit) {
            val incomeJson = intent.getStringExtra("incomeJson")
            val income = Gson().fromJson(incomeJson, IncomeModel::class.java)
            editingIncomeId = income.id

            incomeName.setText(income.name)
            incomeAmount.setText(income.amount.removePrefix("LKR "))
            incomeDate.setText(income.date)

            val index = categoryArray.indexOfFirst { it.equals(income.category, ignoreCase = true) }
            if (index != -1) spinner.setSelection(index)
        } else {
            val categoryKey = intent.getStringExtra("categoryKey")
            if (categoryKey != null) {
                val categoryName = when (categoryKey) {
                    "income_salary" -> "Salary"
                    "income_others" -> "Others"
                    else -> "Other"
                }
                val index = categoryArray.indexOf(categoryName)
                if (index != -1) spinner.setSelection(index)
            }
        }

        incomeDate.setOnClickListener {
            val c = Calendar.getInstance()
            val dpd = DatePickerDialog(this, { _, y, m, d ->
                incomeDate.setText("$y-${m + 1}-$d")
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            dpd.show()
        }

        val backArrow = findViewById<ImageView>(R.id.addIncomeBack)
        backArrow.setOnClickListener {
            val intent = Intent(this, IncomeScreen::class.java)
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

        findViewById<Button>(R.id.btnAddIncome).setOnClickListener {
            val name = incomeName.text.toString()
            val amount = incomeAmount.text.toString()
            val date = incomeDate.text.toString()

            if (name.isNotEmpty() && amount.isNotEmpty() && date.isNotEmpty()) {
                val finalAmount = "LKR $amount"
                val category = spinner.selectedItem.toString()
                val newIncome = IncomeModel(UUID.randomUUID().toString(), name, finalAmount, date, category)

                saveIncome(newIncome)

                val intent = when (category) {
                    "Salary" -> Intent(this, IncomeScreen::class.java)
                    "Others" -> Intent(this, IncomeScreen::class.java)
                    else -> Intent(this, IncomeScreen::class.java)
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveIncome(income: IncomeModel) {
        val prefs = getSharedPreferences("IncomePrefs", MODE_PRIVATE)
        val gson = Gson()
        val type = object : TypeToken<MutableList<IncomeModel>>() {}.type

        if (isEdit && editingIncomeId != null) {
            removeIncomeById(editingIncomeId!!, gson, prefs, type)
        }

        val categoryKey = when (income.category) {
            "Salary" -> "income_salary"
            "Others" -> "income_others"
            else -> "income_other"
        }

        val categoryListJson = prefs.getString(categoryKey, null)
        val categoryList: MutableList<IncomeModel> = if (categoryListJson != null) {
            gson.fromJson(categoryListJson, type)
        } else {
            mutableListOf()
        }

        categoryList.add(income)
        prefs.edit().putString(categoryKey, gson.toJson(categoryList)).apply()

        Toast.makeText(this, "Income ${if (isEdit) "updated" else "added"} successfully!", Toast.LENGTH_SHORT).show()
    }

    private fun removeIncomeById(incomeId: String, gson: Gson, prefs: SharedPreferences, type: Type) {
        val allCategoryKeys = arrayOf("income_salary", "income_others", "income_other")

        for (categoryKey in allCategoryKeys) {
            val categoryListJson = prefs.getString(categoryKey, null)
            val categoryList: MutableList<IncomeModel> = if (categoryListJson != null) {
                gson.fromJson(categoryListJson, type)
            } else {
                mutableListOf()
            }

            val indexToRemove = categoryList.indexOfFirst { it.id == incomeId }
            if (indexToRemove != -1) {
                categoryList.removeAt(indexToRemove)
                prefs.edit().putString(categoryKey, gson.toJson(categoryList)).apply()
                break
            }
        }
    }
}
