package com.activesphere.app.healthConnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.health.connect.client.aggregate.AggregationResultGroupedByPeriod
import androidx.health.connect.client.records.StepsRecord
import androidx.lifecycle.lifecycleScope
import com.activesphere.app.R
import com.activesphere.app.ui.Navbar
import com.activesphere.app.ui.theme.ActiveSphereTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class HomeActivity : ComponentActivity() {

    // Initialise enum to indicate Health Connect status
    var healthConnectEnumStatus = HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE

    // Create ExerciseDataActivity object to access and reuse existing methods to keep code DRY
    var exerciseData = ExerciseDataActivity()

    // Boolean to indicate if user has granted Health Connect permissions
    var hasPermissions = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current

            // Create Health Connect object
            val healthConnect = HealthConnect(context)

            // Create mutable variable for current Health Connect status
            val healthConnectStatus by remember { mutableStateOf(healthConnect.isHealthConnectAvailable()) }

            // If Health Connect is available set enum to HEALTH_CONNECT_AVAILABLE
            if (healthConnectStatus) {
                healthConnectEnumStatus = HealthConnectStatus.HEALTH_CONNECT_AVAILABLE
            }

            // Use a LaunchedEffect to get permission status without blocking main thread
            // Get current permissions and update hasPermissions
            LaunchedEffect(healthConnectStatus) {
                if (healthConnectEnumStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
                    exerciseData.getPermissions(
                        context,
                        healthConnect
                    ) { granted ->
                        hasPermissions = granted
                    }
                }
            }

            ActiveSphereTheme {
                Scaffold(
                    content = { padding ->
                        Column(
                            modifier = Modifier.Companion
                                .padding(padding)
                        ) {
                            HomeScreen(healthConnect)
                        }
                    },
                    bottomBar = {
                        val navbar = Navbar(modifier = Modifier.Companion)
                        navbar.CreateNavbar()
                    }
                )
            }
        }
    }

    /**
     * onResume method to handle a case where the current activity is resumed
     * This could be resuming after updating Health Connect permissions
     */
    override fun onResume() {
        super.onResume()
        val healthConnect = HealthConnect(this)
        val context = this

        // Call isHealthConnectAvailable as availability status may have changed
        val healthConnectStatus = healthConnect.isHealthConnectAvailable()
        if (healthConnectStatus) {
            healthConnectEnumStatus = HealthConnectStatus.HEALTH_CONNECT_AVAILABLE
        }

        // If Health Connect is now available check for permissions
        if (healthConnectEnumStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
            lifecycleScope.launch {
                exerciseData.getPermissions(context, healthConnect) { granted ->
                    hasPermissions = granted
                }
            }
        }
    }

    /**
     * HomeScreen method displays composables for the home screen
     * @param healthConnect
     */
    @Composable
    fun HomeScreen(healthConnect: HealthConnect) {
        // Arrange elements vertically
        Column(
            modifier = Modifier.Companion
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.Companion.CenterHorizontally
        )
        {
            // Title text
            Text(
                text = "Home",
                textAlign = TextAlign.Companion.Center,
                color = Color.Companion.Red,
                fontSize = 45.sp,
                fontWeight = FontWeight.Companion.Bold,
                modifier = Modifier.Companion
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            )

            // About the app title text
            Text(
                text = ContextCompat.getString(LocalContext.current, R.string.welcomeToTheAppTitle),
                fontSize = 24.sp,
                textDecoration = TextDecoration.Companion.Underline,
                textAlign = TextAlign.Companion.Center,
                modifier = Modifier.Companion
                    .padding(bottom = 20.dp)
            )

            // About the app info
            Text(
                text = ContextCompat.getString(LocalContext.current, R.string.welcomeToTheApp),
                textAlign = TextAlign.Companion.Center,
            )

            // Add a space
            Spacer(
                modifier = Modifier.Companion
                    .height(50.dp)
            )

            // Steps graph title
            Text(
                text = ContextCompat.getString(LocalContext.current, R.string.stepsGraphTitle),
                fontSize = 24.sp,
                textDecoration = TextDecoration.Companion.Underline,
                textAlign = TextAlign.Companion.Center,
                modifier = Modifier.Companion
                    .padding(bottom = 20.dp)
            )

            // Check if Health Connect permissions are available
            // If permissions not available, display message that steps graph is unable to be displayed
            if (healthConnectEnumStatus == HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE || !hasPermissions) {
                Text(
                    text = ContextCompat.getString(
                        LocalContext.current,
                        R.string.unableToDisplayHealthConnectData
                    ),
                    textAlign = TextAlign.Companion.Center,
                )
            } else {
                // If permissions are available, display steps graph
                var data by remember { mutableStateOf<List<AggregationResultGroupedByPeriod>?>(null) }

                // Call method to get steps data over last 7 days
                LaunchedEffect(Unit) {
                    data = healthConnect.aggregateStepsIntoDays(
                        LocalDateTime.now().minusDays(7),
                        LocalDateTime.now()
                    )
                }

                // Call method to plot the bar graph for the data
                PlotBarChart(stepsData = data)
            }
        }
    }

    /**
     * Composable method to plot the bar chart for the steps data
     * @param stepsData : data to be plotted
     * @param modifier
     */
    @Composable
    fun PlotBarChart(
        stepsData: List<AggregationResultGroupedByPeriod>?,
        modifier: Modifier = Modifier
    ) {
        // If no data available display message
        if (stepsData == null) {
            Text(text = "No steps data available from last 7 days")
            return
        }

        // Create a map of data where the key is the date and value is the number of steps
        val stepsMap = HashMap<LocalDate, Int>()

        // Iterate over the data and place data into HashMap declared above
        for (result in stepsData) {
            val date = result.startTime.atZone(ZoneId.systemDefault()).toLocalDate()
            val steps = result.result[StepsRecord.Companion.COUNT_TOTAL] ?: 0L
            stepsMap[date] = steps.toInt()
        }

        // Sort the HashMap by date
        val stepsSortedMap = stepsMap.toList().sortedByDescending { (date, _) -> date }.toMap()

        // Plot the bar chart
        // Inspired by [108]

        // Styling for bar chart
        val borderColor = MaterialTheme.colorScheme.primary
        val density = LocalDensity.current
        val strokeWidth = with(density) { 1.dp.toPx() }
        val maxHeight = 170.dp
        val maxSteps = stepsSortedMap.values.max()

        Column(
            modifier = modifier.then(
                Modifier.Companion
                    .height(maxHeight + 30.dp)
                    .drawBehind {
                        // draw X-Axis
                        drawLine(
                            color = borderColor,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = strokeWidth
                        )
                        // draw Y-Axis
                        drawLine(
                            color = borderColor,
                            start = Offset(0f, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = strokeWidth
                        )
                    }
            )
        )
        {
            // Lazy row to represent each bar
            LazyRow {
                items(stepsSortedMap.entries.toList()) { item ->
                    Box(
                        modifier = Modifier.Companion
                            .height(maxHeight + 30.dp) // make sure Box fills the full height
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Companion.BottomCenter
                    ) {
                        // Each bar is a column of the bar and label
                        Column(
                            horizontalAlignment = Alignment.Companion.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.Companion
                                .align(Alignment.Companion.BottomStart) // anchor to bottom
                                .offset(y = 20.dp)
                        ) {
                            // This method plots the bar at the correct height
                            Bar(
                                value = item.value,
                                color = Color.Companion.Red,
                                maxHeight = maxHeight,
                                maxSteps = maxSteps
                            )
                            // Date label
                            Text(
                                text = item.key.toString().takeLast(5),
                                fontSize = 10.sp,
                                textAlign = TextAlign.Companion.Center,
                                modifier = Modifier.Companion
                                    .offset(y = 20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Method to plot the individual bars of the bar chart
     * Inspired by [108]
     * @param value : value of bar
     * @param color : colour of bar
     * @param maxHeight : maxHeight of bar chart
     * @param maxSteps : maxSteps of data
     */
    @Composable
    private fun Bar(
        value: Int,
        color: Color,
        maxHeight: Dp,
        maxSteps: Int
    ) {
        // Scale height of bar based off current value and max height
        val itemHeight = (value.toFloat() / maxSteps.toFloat()) * maxHeight.value

        // Setup text measure to style bar label text
        val textMeasurer = rememberTextMeasurer()
        val textStyle = TextStyle(
            fontSize = 10.sp,
        )

        // Use spacer to draw the bar of itemHeight
        Spacer(
            modifier = Modifier.Companion
                .padding(horizontal = 5.dp)
                .height(itemHeight.dp)
                .width(30.dp)
                .background(color)
                .drawBehind {
                    // Draw value indicating number of steps of the bar
                    drawText(
                        textMeasurer = textMeasurer,
                        text = value.toString(),
                        topLeft = Offset(3f, 0F),
                        style = textStyle
                    )
                }
        )
    }
}