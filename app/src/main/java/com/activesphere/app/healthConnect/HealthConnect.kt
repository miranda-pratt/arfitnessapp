package com.activesphere.app.healthConnect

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

    // Create healthConnectClient object
    private val healthConnectClient by lazy { HealthConnectClient.Companion.getOrCreate(context) }

    // Create a set of permissions for required data types
    private val permissions =
        setOf(
            HealthPermission.Companion.getReadPermission(StepsRecord::class),
            HealthPermission.Companion.getReadPermission(DistanceRecord::class),
            HealthPermission.Companion.getReadPermission(ExerciseSessionRecord::class),
            HealthPermission.Companion.getReadPermission(FloorsClimbedRecord::class)
        )

    /**
     * Method to determine if user has all permissions for all Health Connect data types used in the app
     * Inspired by [103]
     * @param permissions : permissions to check
     * @param healthConnectClient
     * @return boolean : true if user has all permissions, false if user has one or more permissions not granted
     */
    private suspend fun hasAllPermissions(permissions: Set<String>, healthConnectClient: HealthConnectClient): Boolean {
        return withContext(Dispatchers.IO) {
            healthConnectClient.permissionController.getGrantedPermissions()
                .containsAll(permissions)
        }
    }

    /**
     * Method to determine if Health Connect is available on the user's device
     * Inspired by [77]
     * @return boolean : true if Health Connect available, false if Health Connect is not available
     */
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

    /**
     * Method that calls hasAllPermissions to determine if the user has permissions to read Health Connect data
     * @param healthConnectClient
     * @returns Boolean : true if can read Health Connect data, false if cannot read Health Connect data
     */
    suspend fun canReadHealthConnectData(healthConnectClient: HealthConnectClient): Boolean {
        return withContext(Dispatchers.IO) {
            hasAllPermissions(permissions, healthConnectClient)
        }
    }

    /**
     * Method to read steps data from Health Connect
     * Aggregates data to return total steps over time period
     * Inspired by [77]
     * @param start : start of time period to read steps data
     * @param end : end of time period to read steps data
     * @return long : aggregated total of type long of steps over time period
     */
    suspend fun readStepsInputs(start: Instant, end: Instant): Long? {
        // Form Health Connect request
        val aggregateRequest = AggregateRequest(
            metrics = setOf(StepsRecord.Companion.COUNT_TOTAL),
            timeRangeFilter = TimeRangeFilter.Companion.between(start, end)
        )

        // Call Health Connect
        val aggregateResponse = healthConnectClient.aggregate(aggregateRequest)

        // Return response
        return aggregateResponse[StepsRecord.Companion.COUNT_TOTAL]
    }

    /**
     * Method to read distance data from Health Connect
     * Aggregates data to return total distance over time period
     * Inspired by [77]
     * @param start : start of time period to read distance data
     * @param end : end of time period to read distance data
     * @return length : aggregated total of type length of distance over time period
     */
    suspend fun readDistanceInputs(start: Instant, end: Instant): Length? {
        // Form Health Connect request
        val aggregateRequest = AggregateRequest(
            metrics = setOf(DistanceRecord.Companion.DISTANCE_TOTAL),
            timeRangeFilter = TimeRangeFilter.Companion.between(start, end)
        )

        // Call Health Connect
        val aggregateResponse = healthConnectClient.aggregate(aggregateRequest)

        // Return response
        return aggregateResponse[DistanceRecord.Companion.DISTANCE_TOTAL]
    }

    /**
     * Method to read floors climbed data from Health Connect
     * Aggregates data to return total floors climbed over time period
     * Inspired by [77]
     * @param start : start of time period to read floors climbed data
     * @param end : end of time period to read floors climbed data
     * @return double : aggregated total of type double of floors climbed over time period
     */
    suspend fun readFloorsClimbedInputs(start: Instant, end: Instant): Double? {
        // Form Health Connect request
        val aggregateRequest = AggregateRequest(
            metrics = setOf(FloorsClimbedRecord.Companion.FLOORS_CLIMBED_TOTAL),
            timeRangeFilter = TimeRangeFilter.Companion.between(start, end)
        )

        // Call Health Connect
        val aggregateResponse = healthConnectClient.aggregate(aggregateRequest)

        // Return response
        return aggregateResponse[FloorsClimbedRecord.Companion.FLOORS_CLIMBED_TOTAL]
    }

    /**
     * Method to read exercise data from Health Connect
     * Aggregates data to return all exercise data over time period
     * Inspired by [77]
     * @param start : start of time period to read exercise data
     * @param end : end of time period to read exercise data
     * @return List<ExerciseSessionRecord> : list of all exercise data over time period
     */
    suspend fun readExerciseInputs(start: Instant, end: Instant): List<ExerciseSessionRecord>? {
        // Form Health Connect request
        val request = ReadRecordsRequest(
            recordType = ExerciseSessionRecord::class,
            timeRangeFilter = TimeRangeFilter.Companion.between(start, end)
        )

        // Call Health Connect
        val response = healthConnectClient.readRecords(request)

        // Return response
        return response.records
    }

    /**
     * Method to read aggregated steps over days from Health Connect
     * Aggregates data to return total distance over time period
     * Inspired by [107]
     * @param start : start of time period to read steps data
     * @param end : end of time period to read steps data
     * @return List<AggregationResultGroupedByPeriod> : represents aggregated steps data
     */
    suspend fun aggregateStepsIntoDays(
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ) : List<AggregationResultGroupedByPeriod>? {
        try {
            // Form aggregate request for steps over the last week and send to Health Connect
            val response =
                healthConnectClient.aggregateGroupByPeriod(
                    AggregateGroupByPeriodRequest(
                        metrics = setOf(StepsRecord.Companion.COUNT_TOTAL),
                        timeRangeFilter = TimeRangeFilter.Companion.between(startTime, endTime),
                        timeRangeSlicer = Period.ofDays(1)
                    )
                )
            // Return response
            return response
        } catch (e: Exception) {
            // Run error handling here
            Log.e("Error", "${e.message}. Error getting Health Connect data.")
        }
        return null
    }
}