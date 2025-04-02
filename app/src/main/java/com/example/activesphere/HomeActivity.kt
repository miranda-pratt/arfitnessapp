package com.example.activesphere

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.getString
import androidx.health.connect.client.aggregate.AggregationResultGroupedByPeriod
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.lifecycle.lifecycleScope
import com.example.activesphere.ui.theme.ActiveSphereTheme
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

private var healthConnectEnumStatus = HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE
private var hasPermissions by mutableStateOf(false)
private var exerciseData = ExerciseDataActivity()

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val context = LocalContext.current
            val healthConnect = HealthConnect(context)
            val healthConnectStatus by remember { mutableStateOf(healthConnect.isHealthConnectAvailable()) }

            if (healthConnectStatus) {
                healthConnectEnumStatus = HealthConnectStatus.HEALTH_CONNECT_AVAILABLE
            }

            LaunchedEffect(healthConnectStatus) {
                if (healthConnectEnumStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
                    exerciseData.getPermissions(context, healthConnect) { granted ->
                        hasPermissions = granted
                    }
                }
            }

            ActiveSphereTheme {
                Scaffold (
                    content = { padding ->
                        Column (
                            modifier = Modifier
                                .padding(padding)
                        ) {
                            HomeScreen(healthConnect)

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
        val context = this

        val healthConnectStatus = healthConnect.isHealthConnectAvailable()
        if (healthConnectStatus) {
            healthConnectEnumStatus = HealthConnectStatus.HEALTH_CONNECT_AVAILABLE
        }

        if (healthConnectEnumStatus == HealthConnectStatus.HEALTH_CONNECT_AVAILABLE) {
            lifecycleScope.launch {
                exerciseData.getPermissions(context, healthConnect) { granted ->
                    hasPermissions = granted
                }
            }
        }
    }

    @Composable
    fun HomeScreen(healthConnect: HealthConnect, modifier: Modifier = Modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            Text(
                text = "Home",
                textAlign = TextAlign.Center,
                color = Color.Red,
                fontSize = 45.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            )

            Text(
                text = getString(LocalContext.current, R.string.welcomeToTheAppTitle),
                fontSize = 24.sp,
                textDecoration = TextDecoration.Underline,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(bottom = 20.dp)
            )

            Text(
                text = getString(LocalContext.current, R.string.welcomeToTheApp),
                textAlign = TextAlign.Center,
            )

            Spacer(
                modifier = Modifier
                    .height(50.dp)
            )

            Text (
                text = getString(LocalContext.current, R.string.stepsGraphTitle),
                fontSize = 24.sp,
                textDecoration = TextDecoration.Underline,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(bottom = 20.dp)
            )

            if (healthConnectEnumStatus == HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE || !hasPermissions) {
                Text (
                    text = getString(LocalContext.current, R.string.unableToDisplayHealthConnectData),
                    textAlign = TextAlign.Center,
                )
            }
            else {
                var data by remember { mutableStateOf<List<AggregationResultGroupedByPeriod>?>(null) }
                LaunchedEffect(Unit) {
                    data = healthConnect.aggregateStepsIntoDays(LocalDateTime.now().minusDays(7), LocalDateTime.now())
                }
                PlotBarChart(stepsData = data)
            }
        }
    }

    @Composable
    fun PlotBarChart(
        stepsData: List<AggregationResultGroupedByPeriod>?,
        modifier: Modifier = Modifier
    ) {
        if (stepsData == null) {
            Text(text = "No steps data available from last 7 days")
            return
        }

        val stepsMap = HashMap<LocalDate, Int>()

        for (result in stepsData) {
            val date = result.startTime.atZone(ZoneId.systemDefault()).toLocalDate()
            val steps = result.result[StepsRecord.COUNT_TOTAL] ?: 0L
            stepsMap[date] = steps.toInt()
        }

        val stepsSortedMap = stepsMap.toList().sortedByDescending { (date, _) -> date }.toMap()

        val borderColor = MaterialTheme.colorScheme.primary
        val density = LocalDensity.current
        val strokeWidth = with(density) { 1.dp.toPx() }
        val maxHeight = 200.dp
        val maxSteps = stepsSortedMap.values.max()

        Row(
            modifier = modifier.then(
                Modifier
                    .padding(horizontal = 5.dp)
                    .height(maxHeight)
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
            ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            stepsSortedMap.forEach { item ->
                Bar(
                    value = item.value,
                    color = Color.Red,
                    maxHeight = maxHeight,
                    maxSteps = maxSteps
                )
            }
        }
        Column (
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .rotate(90F)
                .offset(x = (-50).dp)
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            var index = 0;
            stepsSortedMap.forEach { item ->
                Text(text = item.key.toString(),
                    modifier = Modifier
                        .padding(5.dp)
                        .offset(y = ((-55).dp) + (index * 19).dp)
                )
                index++
            }
        }
    }

    @Composable
    private fun RowScope.Bar(
        value: Int,
        color: Color,
        maxHeight: Dp,
        maxSteps: Int
    ) {
        val itemHeight = (value.toFloat() / maxSteps.toFloat()) * maxHeight.value
        val textMeasurer = rememberTextMeasurer()

        Spacer(
            modifier = Modifier
                .padding(horizontal = 5.dp)
                .height(itemHeight.dp)
                .weight(1f)
                .background(color)
                .drawBehind {
                    val textLayoutResult = textMeasurer.measure(value.toString()) // Measure text size
                    val textWidth = textLayoutResult.size.width.toFloat()
                    val centerX = size.width / 2 - textWidth / 2 // Center horizontally

                    drawText(
                        textMeasurer = textMeasurer,
                        text = value.toString(),
                        topLeft = Offset(centerX, 0F) // Set text position
                    )
                }
        )

    }
}
