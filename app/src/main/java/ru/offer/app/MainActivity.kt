package ru.offer.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import ru.offer.app.simulator.SimulatorApp
import ru.offer.app.ui.OfferTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sharedText = if (intent.action == Intent.ACTION_SEND) intent.getStringExtra(Intent.EXTRA_TEXT) else null
        val preferences = getSharedPreferences("appearance", MODE_PRIVATE)
        setContent {
            var dynamicColor by rememberSaveable { mutableStateOf(preferences.getBoolean("dynamic_color", true)) }
            OfferTheme(dynamicColor = dynamicColor) {
                SimulatorApp(viewModel(), sharedText, dynamicColor) { enabled ->
                    dynamicColor = enabled
                    preferences.edit().putBoolean("dynamic_color", enabled).apply()
                }
            }
        }
    }
}
