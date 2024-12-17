package com.example.activesphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.activesphere.ui.theme.ActiveSphereTheme

class ExerciseDataActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                ExerciseDataScreen()
            }
        }
    }
}

@Composable
fun ExerciseDataScreen(modifier: Modifier = Modifier) {
    Text (
        text = "Exercise Data Screen"
    )
}