package com.example.activesphere

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Yellow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role.Companion.Button
import androidx.compose.ui.semantics.Role.Companion.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.activesphere.ui.theme.WelcomeTheme

class WelcomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WelcomeTheme {
            }
        }
    }
}

@Composable
fun WelcomeScreen(modifier: Modifier = Modifier)
{
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    )
        {
        Text (
            text = "Welcome To",
            textAlign = TextAlign.Center,
            color = Color.Red,
            fontSize = 50.sp,
            fontWeight = FontWeight.Bold
        )
        Image (
            painter = painterResource(id = R.drawable.activesphere_logo),
            contentDescription = "ActiveSphere logo",
            modifier = Modifier
                .height(300.dp)
                .width(300.dp)
        )
        Text (
            text = "ActiveSphere",
            textAlign = TextAlign.Center,
            color = Color.Red,
            fontSize = 50.sp,
            fontWeight = FontWeight.Bold
        )

        GetStartedButton(modifier)
    }
}

@Composable
fun GetStartedButton(modifier: Modifier) {
    val context = LocalContext.current
    Button(
        onClick = {
            val intent = Intent(context, HealthAndSafetyActivity::class.java)
            context.startActivity(intent)
        },
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
        modifier = Modifier
            .padding(vertical = 30.dp)
    )
    {
        Text(
            text = "Get Started",
            color = Color.Black,
        )
    }
}
