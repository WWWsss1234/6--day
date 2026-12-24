package com.finpulse.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.finpulse.app.data.AppDatabase
import com.finpulse.app.data.InMemoryStore
import com.finpulse.app.data.TransactionEntity
import com.finpulse.app.model.CategoryType
import com.finpulse.app.model.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun TransactionsScreen() {
    val context = LocalContext.current
    val db = remember { AppDatabase.get(context) }
    val dao = db.transactionDao()
    val scope = rememberCoroutineScope()

    val allTx by dao.getAll().collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Операции")
        Spacer(Modifier.height(8.dp))

        Button(onClick = { showDialog = true }) {
            Text("Добавить операцию")
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn {
            items(allTx) { tx ->
                val cat = InMemoryStore.categories.find { it.id == tx.categoryId }
                val acc = InMemoryStore.accounts.find { it.id == tx.accountId }
                val sign = if (tx.type == "EXPENSE") "-" else "+"
                Text("$sign${tx.amount / 100} ₽ | ${cat?.title ?: "?"} | ${acc?.name ?: "?"} (${tx.note})")
            }
        }
    }

    if (showDialog) {
        AddTransactionDialog(
            onDismiss = { showDialog = false },
            onAdd = { tx ->
                scope.launch(Dispatchers.IO) {
                    dao.insert(
                        TransactionEntity(
                            accountId = tx.accountId,
                            categoryId = tx.categoryId,
                            amount = tx.amount,
                            type = tx.type.name,
                            note = tx.note
                        )
                    )
                }
                InMemoryStore.addTransaction(tx)
                showDialog = false
            }
        )
    }
}

@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onAdd: (Transaction) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf(InMemoryStore.categories.first().id) }
    var accountId by remember { mutableStateOf(InMemoryStore.accounts.first().id) }
    var isExpense by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая операция") },
        text = {
            Column {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Сумма (₽)") }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Комментарий") }
                )
                Spacer(Modifier.height(8.dp))

                Text("Категория:")
                InMemoryStore.categories.forEach { cat ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected = categoryId == cat.id, onClick = { categoryId = cat.id })
                        Text(cat.title)
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Счёт:")
                InMemoryStore.accounts.forEach { acc ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected = accountId == acc.id, onClick = { accountId = acc.id })
                        Text(acc.name)
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = isExpense, onCheckedChange = { isExpense = it })
                    Text("Это расход")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toLongOrNull() ?: return@TextButton
                val tx = Transaction(
                    id = InMemoryStore.transactions.size + 1,
                    accountId = accountId,
                    categoryId = categoryId,
                    amount = amount * 100,
                    type = if (isExpense) CategoryType.EXPENSE else CategoryType.INCOME,
                    note = note
                )
                onAdd(tx)
            }) { Text("Добавить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}