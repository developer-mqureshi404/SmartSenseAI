package com.example.smartsenseai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartsenseai.navigation.AppNavGraph
import com.example.smartsenseai.presentation.theme.SmartSenseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Observe dark mode preference — recomposes SmartSenseTheme immediately on change
            val isDarkMode by mainViewModel.isDarkMode.collectAsStateWithLifecycle()

            SmartSenseTheme(darkTheme = isDarkMode, dynamicColor = false) {
                AppNavGraph()
            }
        }
    }
}
