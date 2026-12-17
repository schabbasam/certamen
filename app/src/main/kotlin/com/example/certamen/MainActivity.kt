
package com.example.certamen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

enum class Tab { Today, Board, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceSaved: Bundle?) {
        super.onCreate(savedInstanceSaved)
        setContent {
            // stuff
        }
    }
}
