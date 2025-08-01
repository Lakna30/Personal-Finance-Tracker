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

class IncomeAdapter(
    private var incomeList: MutableList<IncomeModel>,
    private val context: Context,
    private val categoryKey: String
) : RecyclerView.Adapter<IncomeAdapter.IncomeViewHolder>() {

    class IncomeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.incomeName)
        val txtAmount: TextView = itemView.findViewById(R.id.incomeAmount)
        val txtDate: TextView = itemView.findViewById(R.id.incomeDate)
        val editIcon: ImageView = itemView.findViewById(R.id.editIcon)
        val deleteIcon: ImageView = itemView.findViewById(R.id.deleteIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncomeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.income_item_layout, parent, false)
        return IncomeViewHolder(view)
    }

    override fun getItemCount(): Int = incomeList.size

    override fun onBindViewHolder(holder: IncomeViewHolder, position: Int) {
        val item = incomeList[position]
        holder.txtName.text = item.name
        holder.txtAmount.text = item.amount
        holder.txtDate.text = item.date

        holder.editIcon.setOnClickListener {
            val intent = Intent(context, AddIncomeScreen::class.java)
            intent.putExtra("isEdit", true)
            intent.putExtra("incomeJson", Gson().toJson(item))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }

        holder.deleteIcon.setOnClickListener {
            removeIncome(position)
        }

    }

    private fun removeIncome(position: Int) {
        val incomeToRemove = incomeList[position]
        val prefs = context.getSharedPreferences("IncomePrefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val gson = Gson()

        // If category is "all_incomes", we need to find and remove from the correct category
        if (categoryKey == "all_incomes") {
            val categories = listOf("income_salary", "income_others")
            for (cat in categories) {
                val json = prefs.getString(cat, null)
                if (json != null) {
                    val type = object : TypeToken<MutableList<IncomeModel>>() {}.type
                    val incomes = gson.fromJson<MutableList<IncomeModel>>(json, type)
                    val index = incomes.indexOfFirst { it.id == incomeToRemove.id }
                    if (index != -1) {
                        incomes.removeAt(index)
                        editor.putString(cat, gson.toJson(incomes))
                        break
                    }
                }
            }
        } else {
        val json = prefs.getString(categoryKey, null)
            if (json != null) {
        val type = object : TypeToken<MutableList<IncomeModel>>() {}.type
                val incomes = gson.fromJson<MutableList<IncomeModel>>(json, type)
                val index = incomes.indexOfFirst { it.id == incomeToRemove.id }
                if (index != -1) {
                    incomes.removeAt(index)
                    editor.putString(categoryKey, gson.toJson(incomes))
                }
            }
        }

        editor.apply()
        incomeList.removeAt(position)
        notifyItemRemoved(position)
        Toast.makeText(context, "Income deleted successfully", Toast.LENGTH_SHORT).show()
    }

    fun updateList(newList: MutableList<IncomeModel>) {
        incomeList = newList
        notifyDataSetChanged()
    }
}
