package com.finpulse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.finpulse.app.ui.navigation.BottomBarNavHost
import com.finpulse.app.ui.theme.FinPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinPulseTheme {
                BottomBarNavHost()
            }
        }
    }
}