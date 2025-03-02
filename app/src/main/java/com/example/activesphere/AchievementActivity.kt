package com.example.activesphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role.Companion.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.activesphere.ui.theme.ActiveSphereTheme

class AchievementActivity : ComponentActivity() {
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
                            AchievementScreen()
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
fun AchievementScreen(modifier: Modifier = Modifier) {
    Text(
        text = "Achievements",
        textAlign = TextAlign.Center,
        color = Color.Red,
        fontSize = 45.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .padding(vertical = 30.dp, horizontal = 40.dp)
    )

    Row (
        modifier = Modifier
            .padding(50.dp)
    ) {
        AchievementImage(modifier = modifier, R.drawable.orange_rocket)
        Spacer(modifier = Modifier.weight(1f))
        AchievementImage(modifier = modifier, R.drawable.orange_compass)
    }


    Row (
        modifier = Modifier
            .padding(50.dp)
    ) {
        AchievementImage(modifier = modifier, R.drawable.orange_hiker)
        Spacer(modifier = Modifier.weight(1f))
        AchievementImage(modifier = modifier, R.drawable.orange_binoculars)
    }

    Row (
        modifier = Modifier
            .padding(50.dp)
    ) {
        AchievementImage(modifier = modifier, R.drawable.orange_cyclist)
        Spacer(modifier = Modifier.weight(1f))
        AchievementImage(modifier = modifier, R.drawable.orange_runner)
    }
}

@Composable
fun AchievementImage(modifier: Modifier, image : Int) {
    Image (
        painter = painterResource(image),
        contentDescription = "Orange Trophy",
        modifier = modifier
            .height(100.dp)
            .width(100.dp)
    )
}