package com.finpulse.app.model

data class Account(
    val id: Int,
    val name: String,
    val balance: Long,
    val currency: String = "RUB"
)