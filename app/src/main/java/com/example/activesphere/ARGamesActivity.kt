package com.example.activesphere

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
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
                                .padding(15.dp)
                                .verticalScroll(rememberScrollState())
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
    val context = LocalContext.current

    Text(
        text = "AR Fitness Games",
        textAlign = TextAlign.Center,
        color = Color.Red,
        fontSize = 40.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .padding(vertical = 50.dp, horizontal = 20.dp)
    )

    Button(
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
        onClick = {
            val intent = Intent(context, BalloonPoppingActivity::class.java)
            context.startActivity(intent)
        },
        contentPadding = (PaddingValues(horizontal = 20.dp, vertical = 20.dp)),
        modifier = Modifier
            .padding(20.dp)
    ) {
        Row (
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
            .padding(horizontal = 10.dp)
        ) {
            Image (
                painter = painterResource(id = R.drawable.balloon_black),
                contentDescription = "Black balloon image",
                modifier = Modifier
                    .height(50.dp)
            )
            Text (
                text = "Balloon Popping",
                color = Color.Black,
                modifier = Modifier
                    .padding(horizontal = 10.dp)
            )
            Image (
                painter = painterResource(id = R.drawable.balloon_black),
                contentDescription = "Black balloon image",
                modifier = Modifier
                    .height(50.dp)
            )
        }
    }

    Button(
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
        onClick = {
            val intent = Intent(context, EnemyDodgingActivity::class.java)
            context.startActivity(intent)
        },
        contentPadding = (PaddingValues(horizontal = 20.dp, vertical = 20.dp)),
        modifier = Modifier
            .padding(20.dp)
    ) {
        Row (
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 10.dp)
        ) {
            Image (
                painter = painterResource(id = R.drawable.ghost_black),
                contentDescription = "Black ghost image",
                modifier = Modifier
                    .height(50.dp)
            )
            Text (
                text = "Enemy Dodging",
                color = Color.Black,
                modifier = Modifier
                .padding(horizontal = 10.dp)
            )
            Image (
                painter = painterResource(id = R.drawable.ghost_black),
                contentDescription = "Black ghost image",
                modifier = Modifier
                    .height(50.dp)
            )
        }
    }

    Button(
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
        onClick = {
            val intent = Intent(context, DragonFightingActivity::class.java)
            context.startActivity(intent)
        },
        contentPadding = (PaddingValues(horizontal = 20.dp, vertical = 20.dp)),
        modifier = Modifier
            .padding(20.dp)
    ) {
        Row (
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 10.dp)
        )
        {
            Image (
                painter = painterResource(id = R.drawable.dragon_black),
                contentDescription = "Black dragon image",
                modifier = Modifier
                    .height(50.dp)
            )
            Text (
                text = "Dragon Fighting",
                color = Color.Black,
                modifier = Modifier
                    .padding(horizontal = 10.dp)
            )
            Image (
                painter = painterResource(id = R.drawable.dragon_black),
                contentDescription = "Black dragon image",
                modifier = Modifier
                    .height(50.dp)
            )
        }
    }
}