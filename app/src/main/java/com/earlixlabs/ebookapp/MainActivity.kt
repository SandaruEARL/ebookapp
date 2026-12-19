package com.earlixlabs.ebookapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.earlixlabs.ebookapp.presentation.navigation.AppNavGraph
import com.earlixlabs.ebookapp.presentation.theme.EbooksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always white, so system bar icons must always be dark
        // (the default would turn them white on a phone set to dark mode).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            EbooksTheme {
                AppNavGraph()
            }
        }
    }
}
