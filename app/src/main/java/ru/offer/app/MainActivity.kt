package ru.offer.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.offer.app.ui.OfferApp
import ru.offer.app.ui.theme.OfferTheme
import ru.offer.app.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sharedText =
            if (intent.action == Intent.ACTION_SEND) intent.getStringExtra(Intent.EXTRA_TEXT)
            else null
        val preferences = getSharedPreferences("appearance", MODE_PRIVATE)
        setContent {
            var dynamicColor by rememberSaveable {
                mutableStateOf(preferences.getBoolean("dynamic_color_v2", false))
            }
            var themeMode by rememberSaveable {
                mutableStateOf(ThemeMode.fromKey(preferences.getString("theme_mode", null)))
            }
            val darkTheme =
                when (themeMode) {
                    ThemeMode.System -> isSystemInDarkTheme()
                    ThemeMode.Light -> false
                    ThemeMode.Dark -> true
                }
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle =
                        if (darkTheme) SystemBarStyle.dark(Color.TRANSPARENT)
                        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                    navigationBarStyle =
                        if (darkTheme) SystemBarStyle.dark(Color.TRANSPARENT)
                        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                )
                onDispose {}
            }
            OfferTheme(dynamicColor = dynamicColor, darkTheme = darkTheme) {
                OfferApp(
                    vm = viewModel(),
                    sharedText = sharedText,
                    showIntroInitially =
                        sharedText.isNullOrBlank() && !preferences.getBoolean("intro_seen", false),
                    onIntroFinished = { preferences.edit().putBoolean("intro_seen", true).apply() },
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = { enabled ->
                        dynamicColor = enabled
                        preferences.edit().putBoolean("dynamic_color_v2", enabled).apply()
                    },
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        preferences.edit().putString("theme_mode", mode.key).apply()
                    },
                )
            }
        }
    }
}
