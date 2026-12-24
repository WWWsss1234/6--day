package com.finpulse.app.data

import com.finpulse.app.model.Account
import com.finpulse.app.model.Budget
import com.finpulse.app.model.Category
import com.finpulse.app.model.CategoryType
import com.finpulse.app.model.Transaction

object InMemoryStore {
    val accounts = mutableListOf(
        Account(1, "Основная карта", 150_000_00L),
        Account(2, "Наличные", 25_000_00L)
    )

    val categories = mutableListOf(
        Category(1, "Продукты", CategoryType.EXPENSE),
        Category(2, "Транспорт", CategoryType.EXPENSE),
        Category(3, "Зарплата", CategoryType.INCOME),
        Category(4, "Развлечения", CategoryType.EXPENSE)
    )

    val transactions = mutableListOf<Transaction>()

    val budgets = mutableListOf(
        Budget(1, categoryId = 1, limitAmount = 25_000_00L),
        Budget(2, categoryId = 2, limitAmount = 5_000_00L)
    )

    fun addTransaction(tx: Transaction) {
        transactions.add(tx)
        val idx = accounts.indexOfFirst { it.id == tx.accountId }
        if (idx == -1) return
        val acc = accounts[idx]
        val delta = if (tx.type == CategoryType.EXPENSE) -tx.amount else tx.amount
        accounts[idx] = acc.copy(balance = acc.balance + delta)
    }
}