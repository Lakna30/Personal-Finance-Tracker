package com.lakna.finexa

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.animation.Easing
import java.text.SimpleDateFormat
import java.util.*

class AnalysisScreen : AppCompatActivity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var gson: Gson
    private lateinit var pieChart: PieChart
    private lateinit var lineChart: LineChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.analysis_screen)

        prefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        gson = Gson()
        pieChart = findViewById(R.id.pieChart)
        lineChart = findViewById(R.id.lineChart)

        // Calculate and display total expenses
        calculateAndDisplayTotalExpenses()
        setupPieChart()
        setupLineChart()

        val bottnHome = findViewById<ImageView>(R.id.bottomHome)
        bottnHome.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }

        val bottnProfile = findViewById<ImageView>(R.id.profile)
        bottnProfile.setOnClickListener {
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

        val bottnTransaction = findViewById<ImageView>(R.id.transactions)
        bottnTransaction.setOnClickListener {
            val intent = Intent(this, TransactionsScreen::class.java)
            startActivity(intent)
            finish()
        }

        val backArrow = findViewById<ImageView>(R.id.analysisBack)
        backArrow.setOnClickListener {
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setupPieChart() {
        val pieChart = findViewById<PieChart>(R.id.pieChart)
        
        // Configure chart appearance
        pieChart.setUsePercentValues(false)
        pieChart.description.isEnabled = false
        pieChart.setExtraOffsets(20f, 20f, 20f, 20f)
        pieChart.dragDecelerationFrictionCoef = 0.95f
        pieChart.isDrawHoleEnabled = true
        pieChart.setHoleColor(Color.WHITE)
        pieChart.setTransparentCircleColor(Color.WHITE)
        pieChart.setTransparentCircleAlpha(110)
        pieChart.holeRadius = 50f
        pieChart.transparentCircleRadius = 55f
        pieChart.setDrawCenterText(false)
        pieChart.rotationAngle = 0f
        pieChart.isRotationEnabled = true
        pieChart.isHighlightPerTapEnabled = true
        pieChart.animateY(1400, Easing.EaseInOutQuad)
        
        // Configure legend
        val legend = pieChart.legend
        legend.isEnabled = true
        legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        legend.orientation = Legend.LegendOrientation.VERTICAL
        legend.setDrawInside(false)
        legend.xEntrySpace = 0f
        legend.yEntrySpace = 15f
        legend.yOffset = 30f
        legend.textColor = Color.parseColor("#1B0E3E")
        legend.textSize = 18f
        legend.form = Legend.LegendForm.CIRCLE
        legend.formSize = 15f
        legend.formToTextSpace = 8f
        pieChart.setDrawEntryLabels(false)

        // Set data
        val entries = ArrayList<PieEntry>()
        val expensePrefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        val expenseCategories = listOf(
            "expenses_food",
            "expenses_transport",
            "expenses_medicine",
            "expenses_grocery",
            "expenses_rent",
            "expenses_gifts",
            "expenses_entertainment"
        )

        var hasData = false
        for (category in expenseCategories) {
            val json = expensePrefs.getString(category, null)
            if (json != null) {
                val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                val categoryExpenses = Gson().fromJson<MutableList<ExpenseModel>>(json, type)
                val total = categoryExpenses.sumOf {
                    it.amount.replace("LKR ", "").replace(",", "").toDouble()
                }
                if (total > 0) {
                    hasData = true
                    val categoryName = category.replace("expenses_", "").capitalize()
                    entries.add(PieEntry(total.toFloat(), categoryName))
                    android.util.Log.d("PieChart", "Added entry: $categoryName - $total")
                }
            }
        }

        if (!hasData) {
            // Add some sample data if no real data exists
            entries.add(PieEntry(100f, "Food"))
            entries.add(PieEntry(200f, "Transport"))
            entries.add(PieEntry(150f, "Rent"))
            android.util.Log.d("PieChart", "Using sample data")
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.sliceSpace = 2f
        dataSet.selectionShift = 5f
        dataSet.setDrawValues(false)

        // Set colors - using distinct colors for better visibility
        val colors = ArrayList<Int>()
        colors.add(Color.parseColor("#6395EE"))
        colors.add(Color.parseColor("#734E5B"))
        colors.add(Color.parseColor("#F1B5FF"))
        colors.add(Color.parseColor("#754480"))
        colors.add(Color.parseColor("#8DD691"))
        colors.add(Color.parseColor("#FFF88F"))
        colors.add(Color.parseColor("#FF634A"))
        dataSet.colors = colors

        val data = PieData(dataSet)
        pieChart.data = data
        pieChart.invalidate()
        pieChart.visibility = View.VISIBLE
        
        // Force a layout update
        pieChart.requestLayout()
        pieChart.postInvalidate()
    }

    private fun setupLineChart() {
        // Configure chart appearance
        lineChart.description.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.setPinchZoom(true)
        lineChart.setDrawGridBackground(false)
        lineChart.animateY(1400, Easing.EaseInOutQuad)

        // Configure X axis
        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        xAxis.textColor = Color.parseColor("#1B0E3E")
        xAxis.textSize = 12f
        xAxis.valueFormatter = object : ValueFormatter() {
            private val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            override fun getFormattedValue(value: Float): String {
                return months[value.toInt()]
            }
        }

        // Configure Y axis
        val yAxis = lineChart.axisLeft
        yAxis.setDrawGridLines(true)
        yAxis.textColor = Color.parseColor("#1B0E3E")
        yAxis.textSize = 12f
        yAxis.axisMinimum = 0f
        yAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return String.format("LKR %,.0f", value)
            }
        }

        // Disable right Y axis
        lineChart.axisRight.isEnabled = false

        // Configure legend
        val legend = lineChart.legend
        legend.isEnabled = false

        // Get monthly expense data
        val entries = ArrayList<Entry>()
        val expensePrefs = getSharedPreferences("ExpensePrefs", MODE_PRIVATE)
        val expenseCategories = listOf(
            "expenses_food",
            "expenses_transport",
            "expenses_medicine",
            "expenses_grocery",
            "expenses_rent",
            "expenses_gifts",
            "expenses_entertainment"
        )

        // Get current month
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)

        // Calculate expenses for each month
        for (month in 0..currentMonth) {
            var monthlyTotal = 0f
            for (category in expenseCategories) {
                val json = expensePrefs.getString(category, null)
                if (json != null) {
                    val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                    val categoryExpenses = Gson().fromJson<MutableList<ExpenseModel>>(json, type)
                    val monthExpenses = categoryExpenses.filter {
                        val expenseDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(it.date)
                        val expenseCalendar = Calendar.getInstance()
                        expenseCalendar.time = expenseDate
                        expenseCalendar.get(Calendar.MONTH) == month
                    }
                    monthlyTotal += monthExpenses.map { expense ->
                        expense.amount.replace("LKR ", "").replace(",", "").toFloat()
                    }.sum()
                }
            }
            entries.add(Entry(month.toFloat(), monthlyTotal))
        }

        val dataSet = LineDataSet(entries, "Monthly Expenses")
        dataSet.color = Color.parseColor("#FF5252")
        dataSet.lineWidth = 2.5f
        dataSet.circleRadius = 4f
        dataSet.setDrawCircleHole(false)
        dataSet.setDrawValues(false)
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.cubicIntensity = 0.2f
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#FF5252")
        dataSet.fillAlpha = 50

        val data = LineData(dataSet)
        lineChart.data = data
        lineChart.invalidate()
        lineChart.visibility = View.VISIBLE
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

        val totalExpenseTextView = findViewById<TextView>(R.id.analysisTotEx)
        totalExpenseTextView.text = String.format("LKR %,.2f", totalExpense + totalSavings)

        val totalBalanceTextView = findViewById<TextView>(R.id.analysisBalance)
        BalanceUtils.calculateAndDisplayTotalBalance(this, totalBalanceTextView)
    }

    override fun onResume() {
        super.onResume()
        calculateAndDisplayTotalExpenses()
        setupPieChart()
        setupLineChart()
    }
}