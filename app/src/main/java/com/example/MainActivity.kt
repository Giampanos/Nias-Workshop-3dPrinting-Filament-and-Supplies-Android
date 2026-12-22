package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.WorkshopApp
import com.example.ui.theme.NiasWorkshopTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#040607")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#0C1013")),
        )
        setContent {
            NiasWorkshopTheme {
                WorkshopApp()
            }
        }
    }
}
