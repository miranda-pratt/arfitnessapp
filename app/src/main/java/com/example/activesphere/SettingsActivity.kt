package com.example.activesphere

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.activesphere.ExerciseDataActivity.Companion.healthConnectSettings
import com.example.activesphere.ui.theme.ActiveSphereTheme

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                Scaffold (
                    content = { padding ->
                        Column (
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 20.dp)
                        ) {
                            Text(
                                text = "Settings",
                                textAlign = TextAlign.Center,
                                color = Color.Red,
                                fontSize = 45.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 30.dp, horizontal = 40.dp)
                            )

                            val context = LocalContext.current

                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                                onClick = {
                                    healthConnectSettings(context)
                                }) {
                                Text(
                                    text = "Open Health Connect to manage data and permissions",
                                    color = Color.Black
                                )
                            }

                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                                onClick = {
                                    val intent = Intent(context, PrivacyActivity::class.java)
                                    intent.putExtra("displaySettingsPage",true)
                                    startActivity(intent)
                                }) {
                                Text(
                                    text = "View privacy policy",
                                    color = Color.Black
                                )
                            }

                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                                onClick = {
                                    val intent = Intent(context, HealthAndSafetyActivity::class.java)
                                    intent.putExtra("displaySettingsPage",true)
                                    startActivity(intent)
                                }) {
                                Text(
                                    text = "View health and safety notice",
                                    color = Color.Black
                                )
                            }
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