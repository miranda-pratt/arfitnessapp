package com.example.activesphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.activesphere.ui.theme.ActiveSphereTheme
import com.google.ar.core.ArCoreApk
import kotlinx.coroutines.launch

class BalloonPoppingGameActivity : ComponentActivity() {

    private var isARAvailable by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                Scaffold(
                    content = { padding ->
                        Column(
                            modifier = Modifier
                                .padding(padding)
                                .verticalScroll(rememberScrollState())
                        )
                        {
                            Text(
                                text = "Balloon Popping Game",
                                textAlign = TextAlign.Center,
                                color = Color.Red,
                                fontSize = 40.sp,
                                lineHeight = 40.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 50.dp, horizontal = 20.dp)
                            )

                            isARAvailable()

                            var isARAvailableText : String = ""
                            if (isARAvailable)
                            {
                                isARAvailableText = "AR is available"
                            }
                            else {
                                isARAvailableText = "AR is not available"
                            }

                            Text (
                                text = isARAvailableText
                            )
                        }
                    }
                )
            }
        }
    }

    fun isARAvailable(){
        ArCoreApk.getInstance().checkAvailabilityAsync(this) { availability ->
            if (availability.isSupported) {
                isARAvailable = true
                println("True")
            }
            else {
                isARAvailable = false
                println("False")
            }
        }
    }
}
