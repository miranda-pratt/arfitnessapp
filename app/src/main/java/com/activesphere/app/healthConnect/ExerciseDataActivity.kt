package com.activesphere.app.healthConnect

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
import com.activesphere.app.Utils.DelayCallback
import com.activesphere.app.ui.theme.ActiveSphereTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import androidx.core.net.toUri
import com.activesphere.app.Utils
import com.activesphere.app.achievements.Firebase
import com.activesphere.app.ui.Navbar
import com.activesphere.app.R

// Declare an enum to be used to indicate Health Connect status (available or unavailable)
enum class HealthConnectStatus {
    HEALTH_CONNECT_UNAVAILABLE, HEALTH_CONNECT_AVAILABLE
}

class ExerciseDataActivity : ComponentActivity() {

    // Declare set of Health Connect permissions to be checked [77]
    private val permissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(FloorsClimbedRecord::class)
    )

    /**
     * Create Health Connect permissions launcher and refresh permissions
     * Inspired by [77]
     */
    private val requestPermissionLauncher =
        registerForActivityResult(PermissionController.createRequestPermissionResultContract()) { grantedPermissions ->
            if (grantedPermissions.containsAll(permissions)) {
                checkPermissions() // Refresh permissions
            }
        }

    // Initialise healthConnectStatus
    private var healthConnectStatus = HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE

    // Create mutable variable to reflect permission status
    private var hasPermissions by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                val context = LocalContext.current

                // Create Health Connect object
                val healthConnect = HealthConnect(context)

                // Create mutable variable for Health Connect status
                val healthConnectStatus by remember { mutableStateOf(isHealthConnectAvailable(healthConnect)) }

                // Get current Health Connect permissions granted
                // Use a launched effect as a side effect [95] to call getPermission to avoid blocking main thread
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
                            // Title text
                            Text(
                                text = "Exercise Data",
                                textAlign = TextAlign.Center,
                                color = Color.Red,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 30.dp, horizontal = 35.dp)
                            )

                            // Health Connect status title
                            Text(
                                text = "Health Connect Status",
                                fontWeight = FontWeight.Bold
                            )

                            // If Health Connect is unavailable display message user, wait a few seconds and go to Google Play to download Health Connect
                            if (healthConnectStatus == HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE)
                            {
                                // Display message to user
                                Text(
                                    text = "Health Connect Unavailable. Redirecting to Google Play to download Health Connect."
                                )

                                // Wait a few seconds
                                Utils.delay(5, object : DelayCallback {
                                    override fun afterDelay() {
                                        // Redirect to package installer to find a provider, for example:
                                        // Inspired by [77]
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

                            // Else if Health Connect is available display Health Connect data
                            else {
                                // Display Health Connect status
                                DisplayHealthConnectStatus(hasPermissions, context)

                                // If all permissions are granted call methods to display data
                                if (hasPermissions)
                                {
                                    // Steps
                                    DisplayStepsData(healthConnect)

                                    // Distance
                                    DisplayDistanceData(healthConnect)

                                    // Floors Climbed
                                    DisplayFloorsData(healthConnect)

                                    // Exercise
                                    DisplayExerciseData(healthConnect)

                                    // About exercise data title
                                    Text (
                                        text = "About Exercise Data",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .padding(vertical = 10.dp)
                                    )

                                    // Exercise data info text from strings.xml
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

    /**
     * Method to handle on resuming this activity
     * E.g. after requesting permission or redirecting the user to download Health Connect
     */
    override fun onResume() {
        super.onResume()

        // Recreate Health Connect
        val healthConnect = HealthConnect(this)
        val context = this

        // Check if Health Connect is now available
        healthConnectStatus = isHealthConnectAvailable(healthConnect)

        // If Health Connect is now available check if all permissions are granted
        if (healthConnectStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
            lifecycleScope.launch {
                getPermissions(context, healthConnect) { granted ->
                    hasPermissions = granted
                }
            }
        }
    }

    /**
     * Composable method to display Health Connect status
     * @param hasPermissions : boolean representing if Health Connect permissions are granted
     * @param context
     */
    @Composable
    private fun DisplayHealthConnectStatus(hasPermissions: Boolean, context: Context) {
        // Display info regarding if Health Connect permissions are granted
        Text(
            text = if (hasPermissions) {
                "Health Connect Permissions Granted"
            } else {
                "Health Connect Permissions Not Granted"
            }
        )

        // If permissions not granted add a button to request permissions
        if (!hasPermissions) {
            Button(
                modifier = Modifier
                    .padding(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                onClick = {
                    // Onclick call method to open permissions launcher
                    requestPermissions()
                }) {
                // Button text
                Text(
                    text = "Request Permissions",
                    color = Color.Black
                )
            }
        } else {
            // If permissions are granted add a button to open Health Connect to manage permissions
            Button(
                modifier = Modifier
                    .padding(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                // Onclick call method to open Health Connect
                onClick = { healthConnectSettings(context) }) {
                // Button text
                Text(
                    text = "Open Health Connect to manage permissions",
                    color = Color.Black
                )
            }
        }
    }

    /**
     * Composable method to display steps data
     * @param healthConnect : object to call Health Connect methods
     */
    @Composable
    private fun DisplayStepsData(healthConnect: HealthConnect) {
        // Steps data title
        Text (
            text = "Steps Data",
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(vertical = 10.dp)
        )
        var data by remember { mutableStateOf<Long?>(null) }

        // Get steps data
        LaunchedEffect(Unit) {
            readStepsData(healthConnect, ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now()) { result ->
                data = result
            }
        }

        // If no data display message to user
        if (data == null) {
            Text (text = "No data available")
        } else {
            // Display data
            Text(text = "$data steps")

            // If steps is more than 5000 steps unlock achievement 2
            if (data!!.toInt() >= 5000) {
                val firebase = Firebase()
                firebase.unlockAchievement("achievement2")
            }
        }
    }

    /**
     * Method to call Health Connect to read steps data
     * @param healthConnect : object to call Health Connect methods
     * @param start : start of time period to read steps data
     * @param end : end of time period to read steps data
     * @param callback : callback data (type long)
     */
    private fun readStepsData(healthConnect: HealthConnect, start : Instant, end : Instant, callback: (Long?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readStepsInputs(start, end)
            }
            callback(result) // [104]
        }
    }

    /**
     * Composable method to display distance data
     * @param healthConnect : object to call Health Connect methods
     */
    @Composable
    private fun DisplayDistanceData(healthConnect: HealthConnect) {
        // Distance data title
        Text (text = "Distance Data",
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(vertical = 10.dp)
        )
        var data by remember { mutableStateOf<Length?>(null) }

        // Get data
        LaunchedEffect(Unit) {
            readDistanceData(healthConnect) { result ->
                data = result
            }
        }

        // Display message if no data available
        if (data == null) {
            Text (text = "No data available")
        } else {
            // Else display data
            // If distance is more than 2km unlock achievement 3
            if (data!!.inKilometers >= 2) {
                val firebase = Firebase()
                firebase.unlockAchievement("achievement3")
            }
            Text (text = String.format(Locale.current.platformLocale, "%.2f", data?.inKilometers) + " km")
        }
    }

    /**
     * Method to call Health Connect to read distance data
     * @param healthConnect : object to call Health Connect methods
     * @param callback : callback data (type length)
     */
    private fun readDistanceData(healthConnect: HealthConnect, callback: (Length?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readDistanceInputs(ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now())
            }
            callback(result)
        }
    }

    /**
     * Composable method to display floors climbed data
     * @param healthConnect : object to call Health Connect methods
     */
    @Composable
    private fun DisplayFloorsData(healthConnect: HealthConnect) {
        // Floors climbed title
        Text (text = "Floors Climbed Data",
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(vertical = 10.dp)
        )
        var data by remember { mutableStateOf<Double?>(null) }

        // Get data
        LaunchedEffect(Unit) {
            readFloorsData(healthConnect) { result ->
                data = result
            }
        }

        // If data is null display message to user
        if (data == null) {
            Text (text = "No data available")
        } else {
            // Else display floors climbed data
            Text (text = data!!.toInt().toString() + " floors")
        }
    }

    /**
     * Method to call Health Connect to read floors climbed data
     * @param healthConnect : object to call Health Connect methods
     * @param callback : callback data (type double)
     */
    private fun readFloorsData(healthConnect: HealthConnect, callback: (Double?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readFloorsClimbedInputs(ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now())
            }
            callback(result)
        }
    }

    /**
     * Composable method to display exercise data
     * @param healthConnect : object to call Health Connect methods
     */
    @Composable
    private fun DisplayExerciseData(healthConnect: HealthConnect) {
        // Exercise data heading
        Text (text = "Exercise Data",
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(vertical = 10.dp))

        var data by remember { mutableStateOf <List<ExerciseSessionRecord>?>(null) }
        val exerciseType = ExerciseType()

        // Read exercise data
        LaunchedEffect(Unit) {
            readExerciseData(healthConnect) { result ->
                data = result
            }
        }

        // If no data display message to user
        if (data.isNullOrEmpty()) {
            Text (text = "No data available")
        } else {
            // Else display exercise data list
            for (value in data!!)
            {
                val exerciseData = ExerciseData(value.startTime, value.endTime)

                // getExerciseType to convert exercise type int into to user readable string
                Text(text = exerciseType.getExerciseType(value.exerciseType) + " - " + exerciseData.getDurationOfExercise().toMinutes() + " minutes")
                val firebase = Firebase()
                // If cycling exercise (outdoor or indoor) unlock achievement 5
                if (value.exerciseType == 8 || value.exerciseType == 9) {
                    firebase.unlockAchievement("achievement5")
                }
                // If running exercise (outdoor or treadmill) unlock achivement 6
                if (value.exerciseType == 56 || value.exerciseType == 57) {
                    firebase.unlockAchievement("achievement6")
                }
            }
        }
    }

    /**
     * Method to call Health Connect to read exercise data
     * @param healthConnect : object to call Health Connect methods
     * @param callback : callback data (type list of exerciseSessionRecord)
     */
    private fun readExerciseData(healthConnect: HealthConnect, callback: (List<ExerciseSessionRecord>?) -> Unit)  {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.readExerciseInputs(ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS).toInstant(), Instant.now())
            }
            callback(result)
        }
    }

    /**
     * Method to call getPermissions to see if user has granted Health Connect permissions
     */
    private fun checkPermissions() {
        val healthConnect = HealthConnect(this)
        getPermissions(this, healthConnect) { granted ->
            hasPermissions = granted
        }
    }

    /**
     * Method that calls isHealthConnectAvailable to set Health Connect status
     * @param healthConnect : to call Health Connect methods
     * @returns HealthConnectStatus
     */
    private fun isHealthConnectAvailable(healthConnect: HealthConnect): HealthConnectStatus {
        return if (healthConnect.isHealthConnectAvailable()) {
            HealthConnectStatus.HEALTH_CONNECT_AVAILABLE
        } else {
            HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE
        }
    }

    /**
     * Method that calls canReadHealthConnect data in a coroutine and returns a callback
     * @param context
     * @param healthConnect
     * @returns callback : boolean result
     */
    fun getPermissions(context: Context, healthConnect: HealthConnect, callback: (Boolean) -> Unit) {
        val healthConnectClient = HealthConnectClient.getOrCreate(context)
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                healthConnect.canReadHealthConnectData(healthConnectClient)
            }
            callback(result)
        }
    }

    /**
     * HealthConnectSettings object to launch Google Play to download Health Connect
     * Inspired by [109]
     */
    companion object {
        fun healthConnectSettings(context : Context) {
            // Create intent to download Health Connect
            val intent = Intent()
            intent.action = "android.settings.APPLICATION_DETAILS_SETTINGS"
            intent.data = "package:com.google.android.apps.healthdata".toUri()
            context.startActivity(intent)
        }
    }

    /**
     * Method to call requestPermissionsLauncher to request Health Connect Permissions
     */
    private fun requestPermissions() {
        val permissionStrings = permissions.map { it }.toSet()
        requestPermissionLauncher.launch(permissionStrings)
        checkPermissions()
    }
}