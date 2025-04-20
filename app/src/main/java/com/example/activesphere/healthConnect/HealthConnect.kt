package com.example.activesphere.healthConnect

import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.aggregate.AggregationResultGroupedByPeriod
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.FloorsClimbedRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Length
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDateTime
import java.time.Period

class HealthConnect (private val context: Context) {

    private val healthConnectClient by lazy { HealthConnectClient.Companion.getOrCreate(context) }

    // Create a set of permissions for required data types
    private val permissions =
        setOf(
            HealthPermission.Companion.getReadPermission(StepsRecord::class),
            HealthPermission.Companion.getReadPermission(DistanceRecord::class),
            HealthPermission.Companion.getReadPermission(ExerciseSessionRecord::class),
            HealthPermission.Companion.getReadPermission(FloorsClimbedRecord::class)
        )

    private suspend fun hasAllPermissions(permissions: Set<String>, healthConnectClient: HealthConnectClient): Boolean {
        return withContext(Dispatchers.IO) {
            healthConnectClient.permissionController.getGrantedPermissions()
                .containsAll(permissions)
        }
    }

    fun isHealthConnectAvailable(): Boolean {
        val availabilityStatus = HealthConnectClient.Companion.getSdkStatus(context)
        val packageManager = this.context.packageManager
        val intent = packageManager.getLaunchIntentForPackage("com.google.android.apps.healthdata")
        if (availabilityStatus == HealthConnectClient.Companion.SDK_UNAVAILABLE || intent == null) {
            println("Health Connect not available")
            return false // early return as there is no viable integration
        }
        println("Health Connect is available")
        return true
    }

    suspend fun canReadHealthConnectData(healthConnectClient: HealthConnectClient): Boolean {
        return withContext(Dispatchers.IO) {
            hasAllPermissions(permissions, healthConnectClient)
        }
    }

    suspend fun readStepsInputs(start: Instant, end: Instant): Long? {
        val aggregateRequest = AggregateRequest(
            metrics = setOf(StepsRecord.Companion.COUNT_TOTAL),
            timeRangeFilter = TimeRangeFilter.Companion.between(start, end)
        )

        val aggregateResponse = healthConnectClient.aggregate(aggregateRequest)
        return aggregateResponse[StepsRecord.Companion.COUNT_TOTAL]
    }

    suspend fun readDistanceInputs(start: Instant, end: Instant): Length? {
        val aggregateRequest = AggregateRequest(
            metrics = setOf(DistanceRecord.Companion.DISTANCE_TOTAL),
            timeRangeFilter = TimeRangeFilter.Companion.between(start, end)
        )

        val aggregateResponse = healthConnectClient.aggregate(aggregateRequest)
        return aggregateResponse[DistanceRecord.Companion.DISTANCE_TOTAL]
    }

    suspend fun readFloorsClimbedInputs(start: Instant, end: Instant): Double? {
        val aggregateRequest = AggregateRequest(
            metrics = setOf(FloorsClimbedRecord.Companion.FLOORS_CLIMBED_TOTAL),
            timeRangeFilter = TimeRangeFilter.Companion.between(start, end)
        )

        val aggregateResponse = healthConnectClient.aggregate(aggregateRequest)
        return aggregateResponse[FloorsClimbedRecord.Companion.FLOORS_CLIMBED_TOTAL]
    }

    suspend fun readExerciseInputs(start: Instant, end: Instant): List<ExerciseSessionRecord>? {
        val request = ReadRecordsRequest(
            recordType = ExerciseSessionRecord::class,
            timeRangeFilter = TimeRangeFilter.Companion.between(start, end)
        )
        val response = healthConnectClient.readRecords(request)
        return response.records
    }

    suspend fun aggregateStepsIntoDays(
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ) : List<AggregationResultGroupedByPeriod>? {
        try {
            val response =
                healthConnectClient.aggregateGroupByPeriod(
                    AggregateGroupByPeriodRequest(
                        metrics = setOf(StepsRecord.Companion.COUNT_TOTAL),
                        timeRangeFilter = TimeRangeFilter.Companion.between(startTime, endTime),
                        timeRangeSlicer = Period.ofDays(1)
                    )
                )
            return response
        } catch (e: Exception) {
            // Run error handling here
            Log.e("Error", "${e.message}. Error getting Health Connect data.")
        }
        return null
    }
}