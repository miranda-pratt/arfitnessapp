package com.example.activesphere

import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.activesphere.ui.theme.ActiveSphereTheme

class HomeActivity : ComponentActivity() {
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
                            HomeScreen()
                        }
                    },
                    bottomBar = {
                        Navbar(modifier = Modifier)
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Column (
      Modifier
          .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
    )
    {
        Text(
            text = "Welcome",
            textAlign = TextAlign.Center,
            color = Color.Red,
            fontSize = 45.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 20.dp)
        )
    }
}

@Composable
fun Navbar(modifier: Modifier) {
    val context = LocalContext.current
    BottomNavigation (
        backgroundColor = Color.White,
        contentColor = colorResource(R.color.Orange),
        modifier = Modifier
            .offset(y = (-50).dp)
    ) {
        BottomNavigationItem (
            icon = {
                Icon (
                painter = painterResource(id = R.drawable.home),
                contentDescription = "Home",
                modifier = Modifier
                    .height(40.dp)
                    .width(40.dp)
            ) },
            selected = false,
            onClick = {
                val intent = Intent(context, HomeActivity::class.java)
                context.startActivity(intent)
            }
        )
        BottomNavigationItem (
            icon = {
                Icon (
                    painter = painterResource(id = R.drawable.ar),
                    contentDescription = "AR Fitness Games",
                    modifier = Modifier
                        .height(40.dp)
                        .width(40.dp)
                ) },
            selected = false,
            onClick = {
                val intent = Intent(context, ARGamesActivity::class.java)
                context.startActivity(intent)
            }
        )
        BottomNavigationItem (
            icon = {
                Icon (
                    painter = painterResource(id = R.drawable.run),
                    contentDescription = "Exercise Data",
                    modifier = Modifier
                        .height(40.dp)
                        .width(40.dp)
                ) },
            selected = false,
            onClick = {
                val intent = Intent(context, ExerciseDataActivity::class.java)
                context.startActivity(intent)
            }
        )
        BottomNavigationItem (
            icon = {
                Icon (
                    painter = painterResource(id = R.drawable.trophy),
                    contentDescription = "Achievements",
                    modifier = Modifier
                        .height(40.dp)
                        .width(40.dp)
                ) },
            selected = false,
            onClick = {
                val intent = Intent(context, AchievementActivity::class.java)
                context.startActivity(intent)
            }
        )
        BottomNavigationItem (
            icon = {
                Icon (
                    painter = painterResource(id = R.drawable.settings),
                    contentDescription = "Settings",
                    modifier = Modifier
                        .height(40.dp)
                        .width(40.dp)
                ) },
            selected = false,
            onClick = {
                val intent = Intent(context, SettingsActivity::class.java)
                context.startActivity(intent)
            }
        )
    }
}