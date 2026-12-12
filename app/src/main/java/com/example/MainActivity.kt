package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.core.ChiBiAppContainer
import com.example.ui.ChiBiSudokuApp
import com.example.ui.theme.ChiBiSudokuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = ChiBiAppContainer(applicationContext)
        setContent {
            ChiBiSudokuTheme {
                ChiBiSudokuApp(container = container)
            }
        }
    }
}
