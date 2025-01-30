package com.example.activesphere

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.FloorsClimbedRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.units.Length
import com.example.activesphere.ui.theme.ActiveSphereTheme
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

class ExerciseDataActivity : ComponentActivity() {

    private val permissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(FloorsClimbedRecord::class)
    )

    private val requestPermissionLauncher =
        registerForActivityResult(PermissionController.createRequestPermissionResultContract()) { grantedPermissions ->
            if (grantedPermissions.containsAll(permissions)) {
                checkPermissions() // Refresh permissions
            }
        }

    enum class HealthConnectStatus {
        HEALTH_CONNECT_UNAVAILABLE, HEALTH_CONNECT_AVAILABLE
    }

    private var healthConnectStatus = HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE
    private var hasPermissions by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                val context = LocalContext.current
                val healthConnect = HealthConnect(context)

                val healthConnectStatus by remember { mutableStateOf(isHealthConnectAvailable(healthConnect)) }

                LaunchedEffect(healthConnectStatus) {
                    if (healthConnectStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
                        getPermissions(healthConnect) { granted ->
                            hasPermissions = granted
                        }
                    }
                }

                Scaffold(
                    content = { padding ->
                        Column(
                            modifier = Modifier.padding(padding)
                        ) {
                            Text(text = "Exercise Data")

                            Text(
                                text = when (healthConnectStatus) {
                                    HealthConnectStatus.HEALTH_CONNECT_AVAILABLE -> "Health Connect Available"
                                    HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE -> "Health Connect Unavailable"
                                }
                            )

                            DisplayHealthConnectStatus(hasPermissions)

                            if (hasPermissions)
                            {
                                DisplayStepsData(healthConnect)
                                DisplayDistanceData(healthConnect)
                                DisplayFloorsData(healthConnect)
                                DisplayExerciseData(healthConnect)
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

    override fun onResume() {
        super.onResume()
        val healthConnect = HealthConnect(this)

        healthConnectStatus = isHealthConnectAvailable(healthConnect)

        if (healthConnectStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
            lifecycleScope.launch {
                getPermissions(healthConnect) { granted ->
                    hasPermissions = granted
                }
            }
        }
    }

    @Composable
    private fun DisplayHealthConnectStatus(hasPermissions: Boolean) {
        Text(
            text = if (hasPermissions) {
                "Permissions Granted"
            } else {
                "Permissions Not Granted"
            }
        )

        if (!hasPermissions) {
            Button(onClick = { requestPermissions() }) {
                Text(text = "Request Permissions")
            }
        } else {
            Button(onClick = { healthConnectSettings() }) {
                Text(text = "Open Health Connect to manage permissions")
            }
        }
    }

    @Composable
    private fun DisplayStepsData(healthConnect: HealthConnect) {
        Text (text = "Steps Data")
        var data by remember { mutableStateOf<Long?>(null) }
        LaunchedEffect(Unit) {
            readStepsData(healthConnect) { result ->
                data = result
            }
        }
        if (data == null) {
            Text (text = "No data available")
        } else {
            Text (text = data.toString())
        }
    }

    private fun readStepsData(healthConnect: HealthConnect, callback: (Long?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readStepsInputs(ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now())
            }
            callback(result)
        }
    }

    @Composable
    private fun DisplayDistanceData(healthConnect: HealthConnect) {
        Text (text = "Distance Data")
        var data by remember { mutableStateOf<Length?>(null) }
        LaunchedEffect(Unit) {
            readDistanceData(healthConnect) { result ->
                data = result
            }
        }
        if (data == null) {
            Text (text = "No data available")
        } else {
            Text (text = data.toString())
        }
    }

    private fun readDistanceData(healthConnect: HealthConnect, callback: (Length?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readDistanceInputs(ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now())
            }
            callback(result)
        }
    }

    @Composable
    private fun DisplayFloorsData(healthConnect: HealthConnect) {
        Text (text = "Floors Climbed Data")
        var data by remember { mutableStateOf<Double?>(null) }
        LaunchedEffect(Unit) {
            readFloorsData(healthConnect) { result ->
                data = result
            }
        }
        if (data == null) {
            Text (text = "No data available")
        } else {
            Text (text = data.toString())
        }
    }

    private fun readFloorsData(healthConnect: HealthConnect, callback: (Double?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readFloorsClimbedInputs(ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now())
            }
            callback(result)
        }
    }

    @Composable
    private fun DisplayExerciseData(healthConnect: HealthConnect) {
        Text (text = "Exercise Data")
        var data by remember { mutableStateOf <List<ExerciseSessionRecord>?>(null) }
        val exerciseType = ExerciseType()
        LaunchedEffect(Unit) {
            readExerciseData(healthConnect) { result ->
                data = result
            }
        }
        if (data == null) {
            Text (text = "No data available")
        } else {
            for (value in data!!)
            {
                Text(text = exerciseType.getExerciseType(value.exerciseType))
            }
        }
    }

    private fun readExerciseData(healthConnect: HealthConnect, callback: (List<ExerciseSessionRecord>?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readExerciseInputs(ZonedDateTime.now().minusDays(2).toInstant(), Instant.now())
            }
            callback(result)
        }
    }

    private fun checkPermissions() {
        val healthConnect = HealthConnect(this)
        getPermissions(healthConnect) { granted ->
            hasPermissions = granted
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
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.canReadHealthConnectData(healthConnectClient)
            }
            callback(result)
        }
    }

    private fun healthConnectSettings() {
        val intent = Intent().apply {
            action = "android.settings.APPLICATION_DETAILS_SETTINGS"
            data = Uri.parse("package:com.google.android.apps.healthdata")
        }
        startActivity(intent)
    }

    private fun requestPermissions() {
        val permissionStrings = permissions.map { it }.toSet()
        requestPermissionLauncher.launch(permissionStrings)
        checkPermissions()
    }
}