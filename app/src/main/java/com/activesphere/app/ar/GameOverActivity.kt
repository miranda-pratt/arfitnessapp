package com.activesphere.app.ar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.activesphere.app.healthConnect.HomeActivity
import com.activesphere.app.ui.Navbar
import com.activesphere.app.R
import com.activesphere.app.ui.theme.ActiveSphereTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Use HiltViewModel to get balloonPoppingCount variable from putExtra [101]
@HiltViewModel
class BalloonTargetViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val balloonPoppingCount = savedStateHandle.get<Int>("balloonPoppingCount")
}

class GameOverActivity : ComponentActivity() {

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
                            DisplayGameOverScreen()
                        }
                    },
                    bottomBar = {
                        val navbar = Navbar(modifier = Modifier)
                        navbar.CreateNavbar()
                    }
                )
            }
        }
    }

    /**
     * Composable method to display the game over screen composables
     * @param viewModel : uses hiltViewModel
     */
    @Composable
    private fun DisplayGameOverScreen(viewModel: BalloonTargetViewModel = hiltViewModel()) {
        Column (
            modifier = Modifier
                .background(color = Color.White)
                .fillMaxSize()
                .zIndex(3f)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Game Over!",
                textAlign = TextAlign.Center,
                color = Color.Red,
                fontSize = 45.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            )

            // Display balloon popping count from variable
            Text(
                text = "Balloons popped: ${viewModel.balloonPoppingCount}",
                fontSize = 16.sp,
                modifier = Modifier
                    .padding(vertical = 50.dp, horizontal = 50.dp)
            )

            val context = LocalContext.current

            // Display button to play AR game again
            Button(
                onClick = {
                    val intent = Intent(context, BalloonPoppingGameActivity::class.java)
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                modifier = Modifier
                    .padding(vertical = 50.dp, horizontal = 50.dp)
            ) {
                Text(
                    text = "Play Again",
                    color = Color.Black,
                )
            }

            // Display button to display home page
            Button(
                onClick = {
                    val intent = Intent(context, HomeActivity::class.java)
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                modifier = Modifier
                    .padding(vertical = 50.dp, horizontal = 50.dp)
            ) {
                Text (
                    text = "Return to home",
                    color = Color.Black,
                )
            }
        }
    }
}