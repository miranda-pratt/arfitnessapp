package com.example.activesphere

import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.activesphere.ui.theme.ActiveSphereTheme
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Session
import com.google.ar.core.exceptions.CameraNotAvailableException
import com.google.ar.core.exceptions.UnavailableApkTooOldException
import com.google.ar.core.exceptions.UnavailableDeviceNotCompatibleException
import com.google.ar.core.exceptions.UnavailableSdkTooOldException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import kotlinx.coroutines.launch

class BalloonPoppingGameActivity : ComponentActivity() {

    private var isARAvailable by mutableStateOf(false)
    var mUserRequestedInstall = true
    lateinit var arCoreSessionHelper: ARHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arCoreSessionHelper = ARHelper(this)

        arCoreSessionHelper.exceptionCallback =
            { exception ->
                val message =
                    when (exception) {
                        is UnavailableUserDeclinedInstallationException ->
                            "Please install Google Play Services for AR"
                        is UnavailableApkTooOldException -> "Please update ARCore"
                        is UnavailableSdkTooOldException -> "Please update this app"
                        is UnavailableDeviceNotCompatibleException -> "This device does not support AR"
                        is CameraNotAvailableException -> "Camera not available. Try restarting the app."
                        else -> "Failed to create AR session: $exception"
                    }
                Log.e(TAG, "ARCore threw an exception", exception)
                //view.snackbarHelper.showError(this, message)
            }

        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                Scaffold(
                    content = { padding ->
                        Column(
                            modifier = Modifier
                                .padding(padding)
                                .verticalScroll(rememberScrollState())
                        )
                        {
                            Text(
                                text = "Balloon Popping Game",
                                textAlign = TextAlign.Center,
                                color = Color.Red,
                                fontSize = 40.sp,
                                lineHeight = 40.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 50.dp, horizontal = 20.dp)
                            )

                            isARAvailable()
                            val isARAvailableText: String = if (isARAvailable) {
                                "AR is available"
                            } else {
                                "AR is not available"
                            }

                            Text (
                                text = isARAvailableText
                            )

                            if (isARAvailable)
                            {
                               arCoreSessionHelper.tryCreateSession()
                            }

                        }
                    }
                )
            }
        }
    }

    private fun isARAvailable(){
        ArCoreApk.getInstance().checkAvailabilityAsync(this) { availability ->
            if (availability.isSupported) {
                isARAvailable = true
                println("True")
            }
            else {
                isARAvailable = false
                println("False")
            }
        }
    }
}
