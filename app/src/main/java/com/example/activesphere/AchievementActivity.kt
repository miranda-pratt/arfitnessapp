package com.example.activesphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.activesphere.ui.theme.ActiveSphereTheme

class AchievementActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                AchievementScreen()
            }
        }
    }
}

@Composable
fun AchievementScreen(modifier: Modifier = Modifier) {
    Text (
        text = "Achievement Screen"
    )
}