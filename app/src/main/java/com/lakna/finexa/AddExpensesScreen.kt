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

class AddExpensesScreen : AppCompatActivity() {

    private lateinit var expenseName: EditText
    private lateinit var expenseAmount: EditText
    private lateinit var expenseDate: EditText
    private lateinit var spinner: AppCompatSpinner
    private lateinit var categoryArray: Array<String>
    private var isEdit = false
    private var editingExpenseId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.addexpenses_screen)

        expenseName = findViewById(R.id.expenseName)
        expenseAmount = findViewById(R.id.expenseAmount)
        expenseDate = findViewById(R.id.expenseDate)
        spinner = findViewById(R.id.expenseCategorySpinner)

        categoryArray = resources.getStringArray(R.array.expense_category)
        val adapter = ArrayAdapter(this, R.layout.spinner_item, categoryArray)
        spinner.adapter = adapter

        isEdit = intent.getBooleanExtra("isEdit", false)

        if (isEdit) {
            val expenseJson = intent.getStringExtra("expenseJson")
            val expense = Gson().fromJson(expenseJson, ExpenseModel::class.java)
            editingExpenseId = expense.id

            expenseName.setText(expense.name)
            expenseAmount.setText(expense.amount.removePrefix("LKR "))
            expenseDate.setText(expense.date)

            val index = categoryArray.indexOfFirst { it.equals(expense.category, ignoreCase = true) }
            if (index != -1) spinner.setSelection(index)
        } else {
            val categoryKey = intent.getStringExtra("categoryKey")
            if (categoryKey != null) {
                val categoryName = when (categoryKey) {
                    "expenses_food" -> "Food"
                    "expenses_transport" -> "Transport"
                    "expenses_medicine" -> "Medicine"
                    "expenses_grocery" -> "Groceries"
                    "expenses_rent" -> "Rent"
                    "expenses_gifts" -> "Gifts"
                    "expenses_entertainment" -> "Entertainment"
                    else -> "Other"
                }
                val index = categoryArray.indexOf(categoryName)
                if (index != -1) spinner.setSelection(index)
            }
        }

        expenseDate.setOnClickListener {
            val c = Calendar.getInstance()
            val dpd = DatePickerDialog(this, { _, y, m, d ->
                expenseDate.setText("$y-${m + 1}-$d")
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            dpd.show()
        }

        val backArrow = findViewById<ImageView>(R.id.addExpensesBack)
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

        findViewById<Button>(R.id.btnAddExpenses).setOnClickListener {
            val name = expenseName.text.toString()
            val amount = expenseAmount.text.toString()
            val date = expenseDate.text.toString()

            if (name.isNotEmpty() && amount.isNotEmpty() && date.isNotEmpty()) {
                val finalAmount = "LKR $amount"
                val category = spinner.selectedItem.toString()
                val newExpense = ExpenseModel(UUID.randomUUID().toString(), name, finalAmount, date, category)

                saveExpense(newExpense)

                val intent = when (category) {
                    "Food" -> Intent(this, FoodScreen::class.java)
                    "Transport" -> Intent(this, TransportScreen::class.java)
                    "Medicine" -> Intent(this, MedicineScreen::class.java)
                    "Groceries" -> Intent(this, GroceryScreen::class.java)
                    "Rent" -> Intent(this, RentScreen::class.java)
                    "Gifts" -> Intent(this, GiftsScreen::class.java)
                    "Entertainment" -> Intent(this, EntertainmentScreen::class.java)
                    else -> Intent(this, CategoryScreen::class.java)
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveExpense(expense: ExpenseModel) {
        val prefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        val gson = Gson()
        val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type

        if (isEdit && editingExpenseId != null) {
            removeExpenseById(editingExpenseId!!, gson, prefs, type)
        }

        val categoryKey = when (expense.category) {
            "Food" -> "expenses_food"
            "Transport" -> "expenses_transport"
            "Medicine" -> "expenses_medicine"
            "Groceries" -> "expenses_grocery"
            "Rent" -> "expenses_rent"
            "Gifts" -> "expenses_gifts"
            "Entertainment" -> "expenses_entertainment"
            else -> "expenses_other"
        }

        val categoryListJson = prefs.getString(categoryKey, null)
        val categoryList: MutableList<ExpenseModel> = if (categoryListJson != null) {
            gson.fromJson(categoryListJson, type)
        } else {
            mutableListOf()
        }

        categoryList.add(expense)
        prefs.edit().putString(categoryKey, gson.toJson(categoryList)).apply()

        // Check budget and show notification if needed
        val amount = expense.amount.removePrefix("LKR ").toDouble()
        NotificationService(this).checkAndNotifyBudget(amount, expense.category)

        Toast.makeText(this, "Expense ${if (isEdit) "updated" else "added"} successfully!", Toast.LENGTH_SHORT).show()
    }

    private fun removeExpenseById(expenseId: String, gson: Gson, prefs: SharedPreferences, type: Type) {
        val allCategoryKeys = arrayOf("expenses_food", "expenses_transport", "expenses_medicine", "expenses_grocery", "expenses_rent", "expenses_gifts", "expenses_entertainment", "expenses_other")

        for (categoryKey in allCategoryKeys) {
            val categoryListJson = prefs.getString(categoryKey, null)
            val categoryList: MutableList<ExpenseModel> = if (categoryListJson != null) {
                gson.fromJson(categoryListJson, type)
            } else {
                mutableListOf()
            }

            val indexToRemove = categoryList.indexOfFirst { it.id == expenseId }
            if (indexToRemove != -1) {
                categoryList.removeAt(indexToRemove)
                prefs.edit().putString(categoryKey, gson.toJson(categoryList)).apply()
                break
            }
        }
    }
}
