package com.finpulse.app.model

enum class CategoryType { INCOME, EXPENSE }

data class Category(
    val id: Int,
    val title: String,
    val type: CategoryType
)