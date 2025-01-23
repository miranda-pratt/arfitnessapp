package com.example.activesphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExerciseDataActivity : ComponentActivity() {

    private val permissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(FloorsClimbedRecord::class)
    )

    private val requestPermissionLauncher =
        registerForActivityResult(PermissionController.createRequestPermissionResultContract()) { grantedPermissions ->
            grantedPermissions.containsAll(permissions)
        }

    enum class HealthConnectStatus {
        HEALTH_CONNECT_UNAVAILABLE, HEALTH_CONNECT_AVAILABLE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {

                val healthConnect = HealthConnect(LocalContext.current)
                val healthConnectStatus = isHealthConnectAvailable(healthConnect)
                var hasPermissions by remember { mutableStateOf(false) }

                // Check permissions if Health Connect is available
                if (healthConnectStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
                    getPermissions(healthConnect) { permissionsGranted ->
                        hasPermissions = permissionsGranted
                    }
                }

                Scaffold(
                    content = { padding ->
                        Column(
                            modifier = Modifier
                                .padding(padding)
                        ) {
                            Text(
                                text = "Exercise Data"
                            )

                            Text(
                                text = when (healthConnectStatus) {
                                    HealthConnectStatus.HEALTH_CONNECT_AVAILABLE -> "Health Connect Available"
                                    HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE -> "Health Connect Unavailable"
                                }
                            )

                            Text(
                                text = if (hasPermissions) {
                                    "Permissions Granted"
                                } else {
                                    "Permissions Not Granted"
                                }
                            )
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

    private fun isHealthConnectAvailable(healthConnect: HealthConnect): HealthConnectStatus {
        return if (healthConnect.isHealthConnectAvailable()) {
            HealthConnectStatus.HEALTH_CONNECT_AVAILABLE
        } else {
            HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE
        }
    }

    private fun getPermissions(healthConnect: HealthConnect, callback: (Boolean) -> Unit) {
        val healthConnectClient = HealthConnectClient.getOrCreate(this)

        hasHealthConnectPermissions(healthConnect, healthConnectClient) { permissionsGranted ->
            callback(permissionsGranted)
        }
    }

    private fun requestPermissions() {
        val permissionStrings = permissions.map { it }.toSet()
        requestPermissionLauncher.launch(permissionStrings)
    }

    private fun hasHealthConnectPermissions(
        healthConnect: HealthConnect,
        healthConnectClient: HealthConnectClient,
        callback: (Boolean) -> Unit
    ) {
        // Use lifecycleScope to create coroutine to run a suspend function
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.canReadHealthConnectData(healthConnectClient)
            }
            callback(result)
        }
    }
}