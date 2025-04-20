package com.example.activesphere.healthConnect

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.FloorsClimbedRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.units.Length
import androidx.lifecycle.lifecycleScope
import com.example.activesphere.Utils.DelayCallback
import com.example.activesphere.ui.theme.ActiveSphereTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import androidx.core.net.toUri
import com.example.activesphere.R
import com.example.activesphere.Utils
import com.example.activesphere.achievements.Firebase
import com.example.activesphere.ui.Navbar

enum class HealthConnectStatus {
    HEALTH_CONNECT_UNAVAILABLE, HEALTH_CONNECT_AVAILABLE
}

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
                        getPermissions(context, healthConnect) { granted ->
                            hasPermissions = granted
                        }
                    }
                }

                Scaffold(
                    content = { padding ->
                        Column(
                            modifier = Modifier
                                .padding(10.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = "Exercise Data",
                                textAlign = TextAlign.Center,
                                color = Color.Red,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 30.dp, horizontal = 35.dp)
                            )
                            Text(
                                text = "Health Connect Status",
                                fontWeight = FontWeight.Bold
                            )

                            if (healthConnectStatus == HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE)
                            {
                                Text(
                                    text = "Health Connect Unavailable. Redirecting to Google Play to download Health Connect."
                                )
                                Utils.delay(5, object : DelayCallback {
                                    override fun afterDelay() {
                                        // Do something after delay
                                        // Optionally redirect to package installer to find a provider, for example:
                                        val providerPackageName = "com.google.android.apps.healthdata"
                                        val uriString = "market://details?id=$providerPackageName&url=healthconnect%3A%2F%2Fonboarding"
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW).apply {
                                                setPackage("com.android.vending")
                                                data = uriString.toUri()
                                                putExtra("overlay", true)
                                                putExtra("callerId", context.packageName)
                                            }
                                        )
                                    }
                                })
                            }
                            else {
                                DisplayHealthConnectStatus(hasPermissions, context)

                                if (hasPermissions)
                                {
                                    DisplayStepsData(healthConnect)
                                    DisplayDistanceData(healthConnect)
                                    DisplayFloorsData(healthConnect)
                                    DisplayExerciseData(healthConnect)

                                    Text (
                                        text = "About Exercise Data",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .padding(vertical = 10.dp)
                                    )

                                    Text (
                                        text = getString(R.string.about_exercise_data),
                                        modifier = Modifier
                                            .padding(bottom = 150.dp)
                                    )
                                }
                            }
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

    override fun onResume() {
        super.onResume()
        val healthConnect = HealthConnect(this)
        val context = this

        healthConnectStatus = isHealthConnectAvailable(healthConnect)

        if (healthConnectStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
            lifecycleScope.launch {
                getPermissions(context, healthConnect) { granted ->
                    hasPermissions = granted
                }
            }
        }
    }

    @Composable
    private fun DisplayHealthConnectStatus(hasPermissions: Boolean, context: Context) {
        Text(
            text = if (hasPermissions) {
                "Health Connect Permissions Granted"
            } else {
                "Health Connect Permissions Not Granted"
            }
        )

        if (!hasPermissions) {
            Button(
                modifier = Modifier
                    .padding(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                onClick = {
                    requestPermissions()
                }) {
                Text(
                    text = "Request Permissions",
                    color = Color.Black
                )
            }
        } else {
            Button(
                modifier = Modifier
                    .padding(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                onClick = { healthConnectSettings(context) }) {
                Text(
                    text = "Open Health Connect to manage permissions",
                    color = Color.Black
                )
            }
        }
    }

    @Composable
    private fun DisplayStepsData(healthConnect: HealthConnect) {
        Text (
            text = "Steps Data",
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(vertical = 10.dp)
        )
        var data by remember { mutableStateOf<Long?>(null) }
        LaunchedEffect(Unit) {
            readStepsData(healthConnect, ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now()) { result ->
                data = result
            }
        }
        if (data == null) {
            Text (text = "No data available")
        } else {
            Text(text = "$data steps")
            if (data!!.toInt() >= 5000) {
                val firebase = Firebase()
                firebase.unlockAchievement("achievement2")
            }
        }
    }

    private fun readStepsData(healthConnect: HealthConnect, start : Instant, end : Instant, callback: (Long?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readStepsInputs(start, end)
            }
            callback(result)
        }
    }

    @Composable
    private fun DisplayDistanceData(healthConnect: HealthConnect) {
        Text (text = "Distance Data",
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(vertical = 10.dp)
        )
        var data by remember { mutableStateOf<Length?>(null) }
        LaunchedEffect(Unit) {
            readDistanceData(healthConnect) { result ->
                data = result
            }
        }

        if (data == null) {
            Text (text = "No data available")
        } else {
            if (data!!.inKilometers >= 2) {
                val firebase = Firebase()
                firebase.unlockAchievement("achievement3")
            }
            Text (text = String.format(Locale.current.platformLocale, "%.2f", data?.inKilometers) + " km")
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
        Text (text = "Floors Climbed Data",
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(vertical = 10.dp)
        )
        var data by remember { mutableStateOf<Double?>(null) }
        LaunchedEffect(Unit) {
            readFloorsData(healthConnect) { result ->
                data = result
            }
        }
        if (data == null) {
            Text (text = "No data available")
        } else {
            Text (text = data!!.toInt().toString() + " floors")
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
        Text (text = "Exercise Data",
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(vertical = 10.dp))
        var data by remember { mutableStateOf <List<ExerciseSessionRecord>?>(null) }
        val exerciseType = ExerciseType()
        LaunchedEffect(Unit) {
            readExerciseData(healthConnect) { result ->
                data = result
            }
        }
        if (data.isNullOrEmpty()) {
            Text (text = "No data available")
        } else {
            for (value in data!!)
            {
                val exerciseData = ExerciseData(value.startTime, value.endTime)
                Text(text = exerciseType.getExerciseType(value.exerciseType) + " - " + exerciseData.getDurationOfExercise().toMinutes() + " minutes")
                val firebase = Firebase()
                if (value.exerciseType == 8 || value.exerciseType == 9) {
                    firebase.unlockAchievement("achievement5")
                }
                if (value.exerciseType == 56 || value.exerciseType == 57) {
                    firebase.unlockAchievement("achievement6")
                }
            }
        }
    }

    private fun readExerciseData(healthConnect: HealthConnect, callback: (List<ExerciseSessionRecord>?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                // Testing line commented out to test with data for a whole week
                //healthConnect.readExerciseInputs(ZonedDateTime.now().minusDays(7).toInstant(), Instant.now())
                healthConnect.readExerciseInputs(ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now())
            }
            callback(result)
        }
    }

    private fun checkPermissions() {
        val healthConnect = HealthConnect(this)
        getPermissions(this, healthConnect) { granted ->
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

    fun getPermissions(context: Context, healthConnect: HealthConnect, callback: (Boolean) -> Unit) {
        val healthConnectClient = HealthConnectClient.getOrCreate(context)
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.canReadHealthConnectData(healthConnectClient)
            }
            callback(result)
        }
    }

    companion object {
        fun healthConnectSettings(context : Context) {
            val intent = Intent()
            intent.action = "android.settings.APPLICATION_DETAILS_SETTINGS"
            intent.data = "package:com.google.android.apps.healthdata".toUri()
            context.startActivity(intent)
        }
    }

    private fun requestPermissions() {
        val permissionStrings = permissions.map { it }.toSet()
        requestPermissionLauncher.launch(permissionStrings)
        checkPermissions()
    }
}