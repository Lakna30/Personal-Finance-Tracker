package com.lakna.finexa

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Spinner
import java.text.SimpleDateFormat
import java.util.*

class CalendarUtils {
    companion object {
        private val months = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )

        fun showCalendarDialog(
            context: Context,
            onFilterApplied: (month: Int, year: Int) -> Unit
        ) {
            val dialogView = LayoutInflater.from(context).inflate(R.layout.calendar_dialog, null)
            val monthSpinner = dialogView.findViewById<Spinner>(R.id.monthSpinner)
            val yearSpinner = dialogView.findViewById<Spinner>(R.id.yearSpinner)

            // Setup month spinner
            val monthAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, months)
            monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            monthSpinner.adapter = monthAdapter

            // Setup year spinner
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)
            val years = (currentYear - 5..currentYear + 5).map { it.toString() }
            val yearAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, years)
            yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            yearSpinner.adapter = yearAdapter

            // Set current month and year
            val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
            monthSpinner.setSelection(currentMonth)
            yearSpinner.setSelection(5) // Current year is in the middle of the range

            val dialog = AlertDialog.Builder(context)
                .setTitle("Filter by Date")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .create()

            dialogView.findViewById<android.widget.Button>(R.id.btnApplyFilter).setOnClickListener {
                val selectedMonth = monthSpinner.selectedItemPosition + 1 // Months are 1-based
                val selectedYear = yearSpinner.selectedItem.toString().toInt()
                onFilterApplied(selectedMonth, selectedYear)
                dialog.dismiss()
            }

            dialog.show()
        }

        fun filterByMonthAndYear(
            list: List<Any>,
            month: Int,
            year: Int
        ): List<Any> {
            return list.filter { item ->
                val date = when (item) {
                    is IncomeModel -> SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(item.date)
                    is ExpenseModel -> SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(item.date)
                    is TransactionModel -> SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(item.date)
                    else -> null
                }
                date?.let {
                    val cal = Calendar.getInstance()
                    cal.time = it
                    cal.get(Calendar.MONTH) + 1 == month && cal.get(Calendar.YEAR) == year
                } ?: false
            }
        }
    }
} 