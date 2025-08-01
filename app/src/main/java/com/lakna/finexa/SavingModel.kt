package com.lakna.finexa

import java.util.UUID

data class SavingModel(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val amount: String,
    val date: String,
    val category: String
)