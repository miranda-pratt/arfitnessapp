package com.example.activesphere.ar

import android.app.Activity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.activesphere.ar.CameraPermissionHelper
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Session
import com.google.ar.core.exceptions.CameraNotAvailableException

class ARHelper (
    val activity: Activity
) : DefaultLifecycleObserver {
    private var installRequested = false
    var session: Session? = null
    var exceptionCallback: ((Exception) -> Unit)? = null
    private var beforeSessionResume: ((Session) -> Unit)? = null
    private val cameraPermissionHelper = CameraPermissionHelper()

    fun tryCreateSession(): Session? {
        // The app must have been given the CAMERA permission. If we don't have it yet, request it.
        if (!cameraPermissionHelper.hasCameraPermission(activity)) {
            cameraPermissionHelper.requestCameraPermission(activity)
            return null
        }

        return try {
            // Request installation if necessary.
            when (ArCoreApk.getInstance().requestInstall(activity, !installRequested)) {
                ArCoreApk.InstallStatus.INSTALL_REQUESTED -> {
                    installRequested = true
                    // tryCreateSession will be called again, so we return null for now.
                    return null
                }
                ArCoreApk.InstallStatus.INSTALLED -> {
                    // Left empty; nothing needs to be done.
                }
            }
            // Create a session if Google Play Services for AR is installed and up to date.
            return Session(activity)
        } catch (e: Exception) {
            exceptionCallback?.invoke(e)
            return null
        }
    }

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

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        session?.close()
        session = null
    }
}