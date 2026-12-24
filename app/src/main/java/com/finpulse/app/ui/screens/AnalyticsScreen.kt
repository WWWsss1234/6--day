package com.finpulse.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.finpulse.app.data.AppDatabase
import com.finpulse.app.data.InMemoryStore

@Composable
fun AnalyticsScreen() {
    val context = LocalContext.current
    val db = remember { AppDatabase.get(context) }
    val dao = db.transactionDao()

    val allTx by dao.getAll().collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Аналитика расходов")
        Spacer(Modifier.height(16.dp))

        val expenses = allTx.filter { it.type == "EXPENSE" }
        if (expenses.isEmpty()) {
            Text("Пока нет расходов.")
            return@Column
        }

        val byCat = expenses.groupBy { it.categoryId }
            .mapValues { it.value.sumOf { t -> t.amount.toLong() } }
        val total = byCat.values.sum()

        val colors = listOf(
            Color(0xFFE95420),
            Color(0xFF2C7FB8),
            Color(0xFF7FCDBB),
            Color(0xFFEDC948),
            Color(0xFFB07AA1)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(180.dp)) {
                var startAngle = -90f
                byCat.values.forEachIndexed { index, value ->
                    val sweep = (value.toFloat() / total.toFloat()) * 360f
                    drawArc(
                        color = colors[index % colors.size],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = 40f)
                    )
                    startAngle += sweep
                }
            }

            Spacer(Modifier.width(16.dp))

            Column {
                byCat.entries.forEachIndexed { index, entry ->
                    val cat = InMemoryStore.categories.firstOrNull { it.id == entry.key }
                    val percent = (entry.value.toFloat() / total.toFloat() * 100).toInt()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(modifier = Modifier.size(12.dp)) {
                            drawCircle(color = colors[index % colors.size])
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("${cat?.title ?: "?"} — $percent%")
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Всего расходов: ${total / 100} ₽")
    }
}