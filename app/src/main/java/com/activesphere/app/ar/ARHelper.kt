package com.activesphere.app.ar

import android.app.Activity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Session
import com.google.ar.core.exceptions.CameraNotAvailableException

/**
 * ARHelper class contains helper methods for AR balloon popping game
 * @param activity
 */
class ARHelper (
    val activity: Activity
) : DefaultLifecycleObserver {

    private var installRequested = false
    var session: Session? = null
    var exceptionCallback: ((Exception) -> Unit)? = null
    private var beforeSessionResume: ((Session) -> Unit)? = null
    private val cameraPermissionHelper = CameraPermissionHelper()

    /**
     * Method to see if AR is available by trying to create a session
     * Inspired by [87]
     * @returns session? : null if session cannot be created, or a session is returned
     */
    fun tryCreateSession(): Session? {

        // If camera permission not granted, call method to request camera permission
        if (!cameraPermissionHelper.hasCameraPermission(activity)) {
            cameraPermissionHelper.requestCameraPermission(activity)
            return null
        }

        return try {
            // Request installation of ARCore if necessary.
            when (ArCoreApk.getInstance().requestInstall(activity, !installRequested)) {
                ArCoreApk.InstallStatus.INSTALL_REQUESTED -> {
                    installRequested = true
                    // tryCreateSession will be called again, so we return null for now.
                    return null
                }
                ArCoreApk.InstallStatus.INSTALLED -> {
                    // If ARCore is installed, nothing needs to be done
                }
            }
            // Create a session if Google Play Services for AR is installed and up to date.
            return Session(activity)
        } catch (e: Exception) {
            exceptionCallback?.invoke(e)
            return null
        }
    }

    /**
     * Override onResume method for AR session lifecycle
     * Resume the AR Session
     * @param owner
     */
    override fun onResume(owner: LifecycleOwner) {
        val session = this.session ?: tryCreateSession() ?:return
        try {
            beforeSessionResume?.invoke(session)
            session.resume()
            this.session = session
        } catch (e: CameraNotAvailableException) {
            exceptionCallback?.invoke(e)
            session.close()
        }
    }

    /**
     * Override onDestroy method for AR session lifecycle
     * Close AR Session
     * @param owner
     */
    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        session?.close()
        session = null
    }
}