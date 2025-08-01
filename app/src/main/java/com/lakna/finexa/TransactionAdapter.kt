package com.lakna.finexa

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TransactionAdapter(
    private var transactionList: MutableList<TransactionModel>,
    private val context: Context
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.transactionName)
        val txtAmount: TextView = itemView.findViewById(R.id.transactionAmount)
        val txtDate: TextView = itemView.findViewById(R.id.transactionDate)
        val txtType: TextView = itemView.findViewById(R.id.transactionType)
        val txtCategory: TextView = itemView.findViewById(R.id.transactionCategory)
        val imgType: ImageView = itemView.findViewById(R.id.transactionTypeIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.transaction_item_layout, parent, false)
        return TransactionViewHolder(view)
    }

    override fun getItemCount(): Int = transactionList.size

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val item = transactionList[position]
        holder.txtName.text = item.name
        holder.txtAmount.text = item.amount
        holder.txtDate.text = item.date
        holder.txtType.text = item.type
        holder.txtCategory.text = item.category
        
        // Set icon based on transaction type
        val iconRes = if (item.type == "Income") {
            R.drawable.income_icon
        } else {
            R.drawable.expense_icon
        }
        holder.imgType.setImageResource(iconRes)
    }

    fun updateList(newList: MutableList<TransactionModel>) {
        transactionList = newList
        notifyDataSetChanged()
    }
}