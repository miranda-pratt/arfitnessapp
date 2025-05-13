package com.activesphere.app.welcomeSequence

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.activesphere.app.R

/**
 * Initialise WelcomeActivity class
 * Although class is almost empty as WelcomeScreen is called in MainActivity.kt
 */
class WelcomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
        }
    }
}

/**
 * Method to display WelcomeScreen composables
 */
@Composable
fun WelcomeScreen()
{
    // Column to display compose elements vertically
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

        // Display ActiveSphere logo image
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

        // Call method to display getStartedButton
        GetStartedButton()
    }
}

/**
 * Method to display the GetStartedButton
 * When pressed, starts an intent to proceed to privacyActivity
 */
@Composable
fun GetStartedButton() {
    val context = LocalContext.current

    // Create the button composable
    Button(
        // When clicked, create and start intent for privacyActivity [101]
        onClick = {
            val intent = Intent(context, PrivacyActivity::class.java)
            context.startActivity(intent)
        },
        // Get orange colour resource (as orange isn't a predefined colour)
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
        modifier = Modifier
            .padding(vertical = 30.dp)
    )
    {
        // Button text
        Text(
            text = "Get Started",
            color = Color.Black,
        )
    }
}