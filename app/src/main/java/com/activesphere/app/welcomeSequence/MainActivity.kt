package com.activesphere.app.welcomeSequence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.activesphere.app.ui.theme.ActiveSphereTheme

/**
 * Class for main starting activity of the app
 * Calls the WelcomeScreen in WelcomeActivity.kt
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                WelcomeScreen()
            }
        }
    }
}