package com.example.activesphere

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.FloorsClimbedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.permission.HealthPermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HealthConnect (private val context: Context) {

    // Create a set of permissions for required data types
    private val permissions =
        setOf(
            HealthPermission.getReadPermission(StepsRecord::class),
            HealthPermission.getReadPermission(DistanceRecord::class),
            HealthPermission.getReadPermission(ExerciseSessionRecord::class),
            HealthPermission.getReadPermission(FloorsClimbedRecord::class)
        )

    suspend fun hasAllPermissions(permissions: Set<String>, healthConnectClient: HealthConnectClient): Boolean {
        return withContext(Dispatchers.IO) {
            healthConnectClient.permissionController.getGrantedPermissions()
                .containsAll(permissions)
        }
    }

    fun isHealthConnectAvailable(): Boolean {
        val availabilityStatus = HealthConnectClient.sdkStatus(context)
        val packageManager = this.context.packageManager
        val intent = packageManager.getLaunchIntentForPackage("com.google.android.apps.healthdata")
        if (availabilityStatus == HealthConnectClient.SDK_UNAVAILABLE || intent == null) {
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
}