package com.example.activesphere.healthConnect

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
import com.example.activesphere.R
import com.example.activesphere.ui.Navbar
import com.example.activesphere.ui.theme.ActiveSphereTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class HomeActivity : ComponentActivity() {
    var healthConnectEnumStatus = HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE
    var exerciseData = ExerciseDataActivity()
    var hasPermissions = true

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
    fun HomeScreen(healthConnect: HealthConnect) {
        Column(
            modifier = Modifier.Companion
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.Companion.CenterHorizontally
        )
        {
            Text(
                text = "Home",
                textAlign = TextAlign.Companion.Center,
                color = Color.Companion.Red,
                fontSize = 45.sp,
                fontWeight = FontWeight.Companion.Bold,
                modifier = Modifier.Companion
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            )

            Text(
                text = ContextCompat.getString(LocalContext.current, R.string.welcomeToTheAppTitle),
                fontSize = 24.sp,
                textDecoration = TextDecoration.Companion.Underline,
                textAlign = TextAlign.Companion.Center,
                modifier = Modifier.Companion
                    .padding(bottom = 20.dp)
            )

            Text(
                text = ContextCompat.getString(LocalContext.current, R.string.welcomeToTheApp),
                textAlign = TextAlign.Companion.Center,
            )

            Spacer(
                modifier = Modifier.Companion
                    .height(50.dp)
            )

            Text(
                text = ContextCompat.getString(LocalContext.current, R.string.stepsGraphTitle),
                fontSize = 24.sp,
                textDecoration = TextDecoration.Companion.Underline,
                textAlign = TextAlign.Companion.Center,
                modifier = Modifier.Companion
                    .padding(bottom = 20.dp)
            )

            if (healthConnectEnumStatus == HealthConnectStatus.HEALTH_CONNECT_UNAVAILABLE || !hasPermissions) {
                Text(
                    text = ContextCompat.getString(
                        LocalContext.current,
                        R.string.unableToDisplayHealthConnectData
                    ),
                    textAlign = TextAlign.Companion.Center,
                )
            } else {
                var data by remember { mutableStateOf<List<AggregationResultGroupedByPeriod>?>(null) }
                LaunchedEffect(Unit) {
                    data = healthConnect.aggregateStepsIntoDays(
                        LocalDateTime.now().minusDays(7),
                        LocalDateTime.now()
                    )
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
            val steps = result.result[StepsRecord.Companion.COUNT_TOTAL] ?: 0L
            stepsMap[date] = steps.toInt()
        }

        val stepsSortedMap = stepsMap.toList().sortedByDescending { (date, _) -> date }.toMap()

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
            LazyRow {
                items(stepsSortedMap.entries.toList()) { item ->
                    Box(
                        modifier = Modifier.Companion
                            .height(maxHeight + 30.dp) // make sure Box fills the full height
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Companion.BottomCenter
                    ) {
                        Column(
                            horizontalAlignment = Alignment.Companion.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.Companion
                                .align(Alignment.Companion.BottomStart) // anchor to bottom
                                .offset(y = 20.dp)
                        ) {
                            Bar(
                                value = item.value,
                                color = Color.Companion.Red,
                                maxHeight = maxHeight,
                                maxSteps = maxSteps
                            )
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

    @Composable
    private fun Bar(
        value: Int,
        color: Color,
        maxHeight: Dp,
        maxSteps: Int
    ) {
        val itemHeight = (value.toFloat() / maxSteps.toFloat()) * maxHeight.value
        val textMeasurer = rememberTextMeasurer()

        val textStyle = TextStyle(
            fontSize = 10.sp,
        )

        Spacer(
            modifier = Modifier.Companion
                .padding(horizontal = 5.dp)
                .height(itemHeight.dp)
                .width(30.dp)
                .background(color)
                .drawBehind {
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