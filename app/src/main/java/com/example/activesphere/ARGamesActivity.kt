package com.example.activesphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.activesphere.ui.theme.ActiveSphereTheme

class ARGamesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                Scaffold (
                    content = { padding ->
                        Column (
                            modifier = Modifier
                                .padding(padding)
                        ) {
                            ARGamesScreen()
                        }
                    },
                    bottomBar = {
                        val navbar = Navbar(modifier = Modifier)
                        navbar.Navbar()
                    }
                )
            }
        }
    }
}

@Composable
fun ARGamesScreen() {
    Text(
        text = "AR Fitness Games",
        textAlign = TextAlign.Center,
        color = Color.Red,
        fontSize = 40.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .padding(vertical = 30.dp, horizontal = 30.dp)
    )
}