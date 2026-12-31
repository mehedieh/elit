package com.mehedi.elit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mehedi.elit.ui.ElitApp
import com.mehedi.elit.ui.ElitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElitTheme {
                ElitApp()
            }
        }
    }
}
