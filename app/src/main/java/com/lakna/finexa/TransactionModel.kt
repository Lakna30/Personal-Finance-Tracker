package com.lakna.finexa

data class TransactionModel(
    val id: String,
    val name: String,
    val amount: String,
    val date: String,
    val category: String,
    val type: String // "Income" or "Expense"
)