package com.finpulse.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.finpulse.app.data.AppDatabase
import com.finpulse.app.data.InMemoryStore
import com.finpulse.app.model.CategoryType

@Composable
fun BudgetsScreen() {
    val context = LocalContext.current
    val db = remember { AppDatabase.get(context) }
    val dao = db.transactionDao()

    val allTx by dao.getAll().collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Бюджеты")
        Spacer(Modifier.height(8.dp))

        InMemoryStore.budgets.forEach { budget ->
            val cat = InMemoryStore.categories.find { it.id == budget.categoryId }
            val spent = allTx
                .filter { it.categoryId == budget.categoryId && it.type == CategoryType.EXPENSE.name }
                .sumOf { it.amount.toLong() }
            val progress = (spent.toFloat() / budget.limitAmount.toFloat()).coerceIn(0f, 1f)

            Text("${cat?.title ?: "?"}: ${spent / 100} / ${budget.limitAmount / 100} ₽")
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
    }
}