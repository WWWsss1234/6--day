package com.finpulse.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.finpulse.app.data.AppDatabase
import com.finpulse.app.data.InMemoryStore

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val db = remember { AppDatabase.get(context) }
    val dao = db.transactionDao()

    val allTx by dao.getAll().collectAsState(initial = emptyList())

    val totalBalance = InMemoryStore.accounts.sumOf { it.balance }
    val expenseSum = allTx.filter { it.type == "EXPENSE" }.sumOf { it.amount.toLong() }
    val incomeSum = allTx.filter { it.type == "INCOME" }.sumOf { it.amount.toLong() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("FinPulse — Главная")
        Spacer(Modifier.height(8.dp))
        Text("Баланс счетов (нач. значения): ${totalBalance / 100} ₽")
        Spacer(Modifier.height(8.dp))
        Text("Доходы (из БД): ${incomeSum / 100} ₽")
        Text("Расходы (из БД): ${expenseSum / 100} ₽")
        Spacer(Modifier.height(8.dp))
        Text("Операций в базе: ${allTx.size}")
    }
}