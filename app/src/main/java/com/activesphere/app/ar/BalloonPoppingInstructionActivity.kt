package com.activesphere.app.ar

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
import com.activesphere.app.ui.Navbar
import com.activesphere.app.R
import com.activesphere.app.ui.theme.ActiveSphereTheme

class BalloonPoppingInstructionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                Scaffold(
                    content = { padding ->
                        val context = LocalContext.current

                        // Column to arrange compose elements vertically
                        Column(
                            modifier = Modifier.Companion
                                .padding(padding)
                                .verticalScroll(rememberScrollState())
                        )
                        {
                            // Title text composable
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

                            // Game instructions in strings.xml
                            Text(
                                text = context.getString(R.string.balloon_popping_game),
                                textAlign = TextAlign.Companion.Center,
                                fontSize = 16.sp,
                                modifier = Modifier.Companion.padding(
                                    horizontal = 10.dp,
                                    vertical = 10.dp
                                )
                            )

                            // Start game button
                            Button(
                                // Onclick 'start game' button, start activity for BalloonPoppingGameActivity intent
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
                                // Button text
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