package com.finpulse.app.model

data class Transaction(
    val id: Int,
    val accountId: Int,
    val categoryId: Int,
    val amount: Long,
    val type: CategoryType,
    val note: String = ""
)