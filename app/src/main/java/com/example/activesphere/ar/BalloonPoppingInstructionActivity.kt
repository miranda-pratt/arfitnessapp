package com.example.activesphere.ar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.activesphere.ui.Navbar
import com.example.activesphere.R
import com.example.activesphere.ui.theme.ActiveSphereTheme

class BalloonPoppingInstructionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                Scaffold(
                    content = { padding ->
                        val context = LocalContext.current
                        Column(
                            modifier = Modifier.Companion
                                .padding(padding)
                                .verticalScroll(rememberScrollState())
                        )
                        {
                            Text(
                                text = "AR Balloon Popping Game Instructions",
                                textAlign = TextAlign.Companion.Center,
                                color = Color.Companion.Red,
                                fontSize = 40.sp,
                                lineHeight = 40.sp,
                                fontWeight = FontWeight.Companion.Bold,
                                modifier = Modifier.Companion
                                    .padding(vertical = 10.dp, horizontal = 20.dp)
                            )
                            Text(
                                text = context.getString(R.string.balloon_popping_game),
                                textAlign = TextAlign.Companion.Center,
                                fontSize = 16.sp,
                                modifier = Modifier.Companion.padding(
                                    horizontal = 10.dp,
                                    vertical = 10.dp
                                )
                            )
                            Button(
                                onClick = {
                                    val intent =
                                        Intent(context, BalloonPoppingGameActivity::class.java)
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorResource(
                                        R.color.Orange
                                    )
                                ),
                                modifier = Modifier.Companion
                                    .padding(vertical = 10.dp)
                                    .align(Alignment.Companion.CenterHorizontally)
                            ) {
                                Text(
                                    text = "Start Game",
                                    color = Color.Companion.Black,
                                )
                            }
                        }
                    },
                    bottomBar = {
                        val navbar = Navbar(modifier = Modifier.Companion)
                        navbar.CreateNavbar()
                    }
                )
            }
        }
    }
}