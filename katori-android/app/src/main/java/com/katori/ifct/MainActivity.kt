package com.katori.ifct

import android.app.UiModeManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.katori.ifct.ui.KatoriAppRoot
import com.katori.ifct.ui.KatoriViewModel

class MainActivity : ComponentActivity() {
    private val vm: KatoriViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedMode = getSharedPreferences("katori_v2_prefs", Context.MODE_PRIVATE)
            .getString("theme_mode_v2", "dimmed") ?: "dimmed"
        applyThemeChrome(savedMode)
        setContent {
            KatoriAppRoot(
                vm = vm,
                onThemeModeChanged = { mode -> applyThemeChrome(mode) }
            )
        }
    }

    private fun applyThemeChrome(mode: String) {
        val bgColor = when (mode) {
            "light" -> 0xFFF4EFE6.toInt()
            "oled" -> 0xFF000000.toInt()
            else -> 0xFF0F0F0E.toInt()
        }
        window.decorView.setBackgroundColor(bgColor)
        val style = if (mode == "light") {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        } else {
            SystemBarStyle.dark(Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val umm = getSystemService(UiModeManager::class.java)
            val nightMode = if (mode == "light") UiModeManager.MODE_NIGHT_NO else UiModeManager.MODE_NIGHT_YES
            umm?.setApplicationNightMode(nightMode)
        }
    }
}
