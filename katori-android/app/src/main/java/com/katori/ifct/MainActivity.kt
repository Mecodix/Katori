package com.katori.ifct

import android.graphics.Color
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
        applyEdgeToEdge("dimmed")
        setContent {
            KatoriAppRoot(
                vm = vm,
                onThemeModeChanged = { mode -> applyEdgeToEdge(mode) }
            )
        }
    }

    private fun applyEdgeToEdge(mode: String) {
        val style = if (mode == "light") {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        } else {
            SystemBarStyle.dark(Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
