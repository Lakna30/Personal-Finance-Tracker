package com.lakna.finexa

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class ExpenseAdapter(
    private var expenseList: MutableList<ExpenseModel>,
    private val context: Context,
    private val categoryKey: String
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.expenseName)
        val txtAmount: TextView = itemView.findViewById(R.id.expenseAmount)
        val txtDate: TextView = itemView.findViewById(R.id.expenseDate)
        val editIcon: ImageView = itemView.findViewById(R.id.editIcon)
        val deleteIcon: ImageView = itemView.findViewById(R.id.deleteIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.expense_item_layout, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun getItemCount(): Int = expenseList.size

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val item = expenseList[position]
        holder.txtName.text = item.name
        holder.txtAmount.text = item.amount
        holder.txtDate.text = item.date

        // Edit action
        holder.editIcon.setOnClickListener {
            val intent = Intent(context, AddExpensesScreen::class.java)
            intent.putExtra("isEdit", true)
            intent.putExtra("expenseJson", Gson().toJson(item))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }

        // Delete action
        holder.deleteIcon.setOnClickListener {
            removeExpense(position)
        }
    }

    private fun removeExpense(position: Int) {
        val expenseToRemove = expenseList[position]
        val prefs = context.getSharedPreferences("ExpensePrefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val gson = Gson()

        // If category is "all_expenses", we need to find and remove from the correct category
        if (categoryKey == "all_expenses") {
            val categories = listOf("expenses_food", "expenses_transport", "expenses_medicine", 
                "expenses_rent", "expenses_grocery", "expenses_other")
            for (cat in categories) {
                val json = prefs.getString(cat, null)
                if (json != null) {
                    val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                    val expenses = gson.fromJson<MutableList<ExpenseModel>>(json, type)
                    val index = expenses.indexOfFirst { it.id == expenseToRemove.id }
                    if (index != -1) {
                        expenses.removeAt(index)
                        editor.putString(cat, gson.toJson(expenses))
                        break
                    }
                }
            }
        } else {
        val json = prefs.getString(categoryKey, null)
            if (json != null) {
        val type = object : TypeToken<MutableList<ExpenseModel>>() {}.type
                val expenses = gson.fromJson<MutableList<ExpenseModel>>(json, type)
                val index = expenses.indexOfFirst { it.id == expenseToRemove.id }
                if (index != -1) {
                    expenses.removeAt(index)
                    editor.putString(categoryKey, gson.toJson(expenses))
                }
            }
        }

        editor.apply()
        expenseList.removeAt(position)
        notifyItemRemoved(position)
        Toast.makeText(context, "Expense deleted successfully", Toast.LENGTH_SHORT).show()
    }

    fun updateList(newList: MutableList<ExpenseModel>) {
        expenseList = newList
        notifyDataSetChanged()
    }
}

data class Expense(
    val category: String,
    val amount: Double,
    val date: Date
)
