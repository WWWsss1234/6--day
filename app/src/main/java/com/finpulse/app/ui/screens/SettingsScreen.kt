package com.finpulse.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.finpulse.app.data.InMemoryStore

@Composable
fun SettingsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Настройки")
        Spacer(Modifier.height(8.dp))
        Text("Счета:")
        InMemoryStore.accounts.forEach { acc ->
            Text("  ${acc.name}: ${acc.balance / 100} ₽")
        }
    }
}