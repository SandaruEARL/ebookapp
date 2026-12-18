package com.earlixlabs.ebookapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.earlixlabs.ebookapp.presentation.navigation.AppNavGraph
import com.earlixlabs.ebookapp.presentation.theme.EbooksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EbooksTheme {
                AppNavGraph()
            }
        }
    }
}
