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

class AddSavingsScreen : AppCompatActivity() {

    private lateinit var savingName: EditText
    private lateinit var savingAmount: EditText
    private lateinit var savingDate: EditText
    private lateinit var spinner: AppCompatSpinner
    private lateinit var categoryArray: Array<String>
    private var isEdit = false
    private var editingSavingId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.addsavings_screen)

        savingName = findViewById(R.id.savingName)
        savingAmount = findViewById(R.id.savingAmount)
        savingDate = findViewById(R.id.savingDate)
        spinner = findViewById(R.id.savingCategorySpinner)

        categoryArray = resources.getStringArray(R.array.saving_category)
        val adapter = ArrayAdapter(this, R.layout.spinner_item, categoryArray)
        spinner.adapter = adapter

        isEdit = intent.getBooleanExtra("isEdit", false)

        if (isEdit) {
            val savingJson = intent.getStringExtra("savingJson")
            val saving = Gson().fromJson(savingJson, SavingModel::class.java)
            editingSavingId = saving.id

            savingName.setText(saving.name)
            savingAmount.setText(saving.amount.removePrefix("LKR "))
            savingDate.setText(saving.date)

            val index = categoryArray.indexOfFirst { it.equals(saving.category, ignoreCase = true) }
            if (index != -1) spinner.setSelection(index)
        } else {
            val categoryKey = intent.getStringExtra("categoryKey")
            if (categoryKey != null) {
                val categoryName = when (categoryKey) {
                    "savings_travel" -> "Travel"
                    "savings_house" -> "House"
                    "savings_car" -> "Car"
                    else -> "Other"
                }
                val index = categoryArray.indexOf(categoryName)
                if (index != -1) spinner.setSelection(index)
            }
        }

        savingDate.setOnClickListener {
            val c = Calendar.getInstance()
            val dpd = DatePickerDialog(this, { _, y, m, d ->
                savingDate.setText("$y-${m + 1}-$d")
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            dpd.show()
        }

        val backArrow = findViewById<ImageView>(R.id.addSavingsBack)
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

        findViewById<Button>(R.id.btnAddSavings).setOnClickListener {
            val name = savingName.text.toString()
            val amount = savingAmount.text.toString()
            val date = savingDate.text.toString()

            if (name.isNotEmpty() && amount.isNotEmpty() && date.isNotEmpty()) {
                val finalAmount = "LKR $amount"
                val category = spinner.selectedItem.toString()
                val newSaving = SavingModel(UUID.randomUUID().toString(), name, finalAmount, date, category)

                saveSaving(newSaving)

                val intent = when (category) {
                    "Travel" -> Intent(this, TravelScreen::class.java)
                    "House" -> Intent(this, HouseScreen::class.java)
                    "Car" -> Intent(this, CarScreen::class.java)
                    else -> Intent(this, SavingsScreen::class.java)
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveSaving(saving: SavingModel) {
        val prefs = getSharedPreferences("SavingPrefs", MODE_PRIVATE)
        val gson = Gson()
        val type = object : TypeToken<MutableList<SavingModel>>() {}.type

        if (isEdit && editingSavingId != null) {
            removeSavingById(editingSavingId!!, gson, prefs, type)
        }

        val categoryKey = when (saving.category) {
            "Travel" -> "savings_travel"
            "House" -> "savings_house"
            "Car" -> "savings_car"
            else -> "savings_other"
        }

        val categoryListJson = prefs.getString(categoryKey, null)
        val categoryList: MutableList<SavingModel> = if (categoryListJson != null) {
            gson.fromJson(categoryListJson, type)
        } else {
            mutableListOf()
        }

        categoryList.add(saving)
        prefs.edit().putString(categoryKey, gson.toJson(categoryList)).apply()

        Toast.makeText(this, "Saving ${if (isEdit) "updated" else "added"} successfully!", Toast.LENGTH_SHORT).show()
    }

    private fun removeSavingById(savingId: String, gson: Gson, prefs: SharedPreferences, type: Type) {
        val allCategoryKeys = arrayOf("savings_travel", "savings_house", "savings_car", "savings_other")

        for (categoryKey in allCategoryKeys) {
            val categoryListJson = prefs.getString(categoryKey, null)
            val categoryList: MutableList<SavingModel> = if (categoryListJson != null) {
                gson.fromJson(categoryListJson, type)
            } else {
                mutableListOf()
            }

            val indexToRemove = categoryList.indexOfFirst { it.id == savingId }
            if (indexToRemove != -1) {
                categoryList.removeAt(indexToRemove)
                prefs.edit().putString(categoryKey, gson.toJson(categoryList)).apply()
                break
            }
        }
    }
}
