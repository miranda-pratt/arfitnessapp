package com.example.activesphere.welcomeSequence

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.activesphere.healthConnect.HomeActivity
import com.example.activesphere.R
import com.example.activesphere.settings.SettingsActivity
import com.example.activesphere.ui.theme.ActiveSphereTheme

class HealthAndSafetyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                HealthAndSafetyScreen()
            }
        }
    }
}

@Composable
fun HealthAndSafetyScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    )
    {
        Text (
            text = "Health and Safety",
            textAlign = TextAlign.Center,
            color = Color.Red,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 15.dp)
        )
        Text (
            text = context.getString(R.string.health_and_safety),
            textAlign = TextAlign.Center,
            modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 15.dp)
        )
        HealthAndSafetyButton()
    }
}

@Composable
fun HealthAndSafetyButton(viewModel: TargetViewModel = hiltViewModel()) {
    val context = LocalContext.current
    Button(
        onClick = {
            val displaySettingsPage = viewModel.displaySettingsPage
            val intent: Intent = if (displaySettingsPage){
                Intent(context, SettingsActivity::class.java)
            } else {
                Intent(context, HomeActivity::class.java)
            }
            context.startActivity(intent)

        },
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
        modifier = Modifier
            .padding(vertical = 20.dp)
    )
    {
        Text(
            text = "I have read and understood the above",
            color = Color.Black,
        )
    }
}