package com.makmur.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.makmur.app.navigation.MakMurNavHost
import com.makmur.app.ui.theme.MakMurTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MakMurTheme {
                MakMurNavHost()
            }
        }
    }
}