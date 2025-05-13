package com.activesphere.app.ar

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * CameraPermissionHelper class contains helper methods around the camera permission
 */
class CameraPermissionHelper {
    private val cameraPermissionCode: Int = 0
    private val cameraPermission: String = Manifest.permission.CAMERA

    /**
     * Check to see we have the necessary permissions for this app.
     * @param activity : to see if activity has camera permission
     * @returns boolean : false if activity does not have camera permission, true if activity does have camera permission
     * */
    fun hasCameraPermission(activity: Activity?): Boolean {
        return (ContextCompat.checkSelfPermission(activity!!, cameraPermission)
                == PackageManager.PERMISSION_GRANTED) // [90]
    }

    /**
     *  Method to request camera Permission
     *  @param activity : for requesting camera permission
     * */
    fun requestCameraPermission(activity: Activity?) {
        ActivityCompat.requestPermissions(
            activity!!, arrayOf(cameraPermission), cameraPermissionCode
        ) // [91]
    }
}