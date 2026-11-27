package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.BazarAppRoot
import com.example.ui.theme.BazarKorunTheme
import com.example.util.InAppUpdateHost
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isEmpty()) {
            try {
                FirebaseApp.initializeApp(this)
            } catch (_: Exception) {
            }
        }
        enableEdgeToEdge()
        setContent {
            BazarKorunTheme {
                InAppUpdateHost {
                    BazarAppRoot()
                }
            }
        }
    }
}
