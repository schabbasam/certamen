package com.example.certamen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.certamen.ui.AppRoot
import com.example.certamen.ui.theme.CertamenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // fullscreen

        // setContent is the compose entry point
        setContent {
            CertamenTheme {
                AppRoot()
            }
        }
    }
}
