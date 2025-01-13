package com.example.activesphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.FloorsClimbedRecord
import androidx.health.connect.client.records.StepsRecord
import com.example.activesphere.ui.theme.ActiveSphereTheme
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ExerciseDataActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(PermissionController.createRequestPermissionResultContract()) { grantedPermissions ->
            grantedPermissions.containsAll(permissions)
        }

    private val permissions =
        setOf(
            HealthPermission.getReadPermission(StepsRecord::class),
            HealthPermission.getReadPermission(DistanceRecord::class),
            HealthPermission.getReadPermission(ExerciseSessionRecord::class),
            HealthPermission.getReadPermission(FloorsClimbedRecord::class)
        )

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
                        ) {
                            Text(
                                text = "Exercise Data Screen"
                            )
                            ExerciseDataScreen()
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

    fun ExerciseDataScreen(modifier: Modifier = Modifier) {
        val context = this
        val healthConnect = HealthConnect(context)

        if (healthConnect.isHealthConnectAvailable()) {
            val healthConnectClient = HealthConnectClient.getOrCreate(context)

            // Use lifecycleScope to create coroutine to run a suspend function
            lifecycleScope.launch {
                if (healthConnect.canReadHealthConnectData(healthConnectClient)) {
                    println("Health Connect is connected!")
                } else {
                    println("Health Connect permisssions not granted")
                    requestPermissions()
                }
            }
        }
        else
        {
            println("Health Connect is not available")
        }
    }

    private fun requestPermissions() {
        val permissionStrings = permissions.map { it.toString() }.toSet()
        requestPermissionLauncher.launch(permissionStrings)
    }
}