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

class SavingAdapter(
    private var savingList: MutableList<SavingModel>,
    private val context: Context,
    private val categoryKey: String
) : RecyclerView.Adapter<SavingAdapter.SavingViewHolder>() {

    class SavingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.savingName)
        val txtAmount: TextView = itemView.findViewById(R.id.savingAmount)
        val txtDate: TextView = itemView.findViewById(R.id.savingDate)
        val editIcon: ImageView = itemView.findViewById(R.id.editIcon)
        val deleteIcon: ImageView = itemView.findViewById(R.id.deleteIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.saving_item_layout, parent, false)
        return SavingViewHolder(view)
    }

    override fun getItemCount(): Int = savingList.size

    override fun onBindViewHolder(holder: SavingViewHolder, position: Int) {
        val item = savingList[position]
        holder.txtName.text = item.name
        holder.txtAmount.text = item.amount
        holder.txtDate.text = item.date

        // Edit action
        holder.editIcon.setOnClickListener {
            val intent = Intent(context, AddSavingsScreen::class.java)
            intent.putExtra("isEdit", true)
            intent.putExtra("savingJson", Gson().toJson(item))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }

        // Delete action
        holder.deleteIcon.setOnClickListener {
            removeSaving(position)
        }

    }

    private fun removeSaving(position: Int) {
        val prefs = context.getSharedPreferences("SavingPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = prefs.getString(categoryKey, null)
        val type = object : TypeToken<MutableList<SavingModel>>() {}.type
        val savingListStored: MutableList<SavingModel> = if (json != null) gson.fromJson(json, type) else mutableListOf()

        if (position < savingListStored.size) {
            savingListStored.removeAt(position)
            prefs.edit().putString(categoryKey, gson.toJson(savingListStored)).apply()
            Toast.makeText(context, "Saving deleted successfully!", Toast.LENGTH_SHORT).show()

            savingList.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, savingList.size)
        }
    }

    fun updateList(newList: MutableList<SavingModel>) {
        savingList = newList
        notifyDataSetChanged()
    }
}
