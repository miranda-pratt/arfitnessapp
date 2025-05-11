package com.activesphere.app.welcomeSequence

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
import com.activesphere.app.healthConnect.HomeActivity
import com.activesphere.app.R
import com.activesphere.app.settings.SettingsActivity
import com.activesphere.app.ui.theme.ActiveSphereTheme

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

/**
 * Method to display the health and safety screen composables
 */
@Composable
fun HealthAndSafetyScreen() {
    val context = LocalContext.current

    // Column structures composables vertically
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    )
    {
        // Title text
        Text (
            text = "Health and Safety",
            textAlign = TextAlign.Center,
            color = Color.Red,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 15.dp)
        )
        // Description text - stored in strings.xml
        Text (
            text = context.getString(R.string.health_and_safety),
            textAlign = TextAlign.Center,
            modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 15.dp)
        )
        // Call method to display health and safety button
        HealthAndSafetyButton()
    }
}

/**
 * Composable method to display the Health and safety button
 * @param viewModel : uses hiltViewModel to access putExtra variables to determine if
 * the settings page or home page should be displayed next []
 */
@Composable
fun HealthAndSafetyButton(viewModel: TargetViewModel = hiltViewModel()) {
    val context = LocalContext.current
    Button(
        onClick = {
            // Get displaySettingsPage value
            val displaySettingsPage = viewModel.displaySettingsPage

            // If displaySettingsPage is true create intent for settingsActivity
            // Else create intent for home activity
            val intent: Intent = if (displaySettingsPage){
                Intent(context, SettingsActivity::class.java)
            } else {
                Intent(context, HomeActivity::class.java)
            }

            // Start the intent
            context.startActivity(intent)
        },
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
        modifier = Modifier
            .padding(vertical = 20.dp)
    )
    {
        // Button text
        Text(
            text = "I have read and understood the above",
            color = Color.Black,
        )
    }
}