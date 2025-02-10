package com.example.activesphere

import android.Manifest
import android.content.ContentValues.TAG
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.activesphere.ui.theme.ActiveSphereTheme
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.exceptions.CameraNotAvailableException
import com.google.ar.core.exceptions.UnavailableApkTooOldException
import com.google.ar.core.exceptions.UnavailableDeviceNotCompatibleException
import com.google.ar.core.exceptions.UnavailableSdkTooOldException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import io.github.sceneview.SceneView
import io.github.sceneview.loaders.ModelLoader

class BalloonPoppingGameActivity : AppCompatActivity() {

    private var isARAvailable by mutableStateOf(false)
    private lateinit var arCoreSessionHelper: ARHelper
    private var ARStatus by mutableStateOf("")

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Camera permission denied, please enable camera for AR.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_balloon_popping_game)

        requestCameraPermission()

        arCoreSessionHelper = ARHelper(this)
        checkARAvailability()

        arCoreSessionHelper.exceptionCallback =
            { exception ->
                ARStatus = when (exception) {
                        is UnavailableUserDeclinedInstallationException ->
                            "Please install Google Play Services for AR"
                        is UnavailableApkTooOldException -> "Please update ARCore"
                        is UnavailableSdkTooOldException -> "Please update this app"
                        is UnavailableDeviceNotCompatibleException -> "This device does not support AR"
                        is CameraNotAvailableException -> "Camera not available. Try restarting the app."
                        else -> "Failed to create AR session: $exception"
                    }
                Log.e(TAG, "ARCore threw an exception", exception)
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

                            Text(
                                text = ARStatus,
                                color = if (isARAvailable) Color.Green else Color.Red,
                            )

                            if (isARAvailable)
                            {
                                val sceneView = findViewById<SceneView>(R.id.sceneView)

                            }
                        }
                    }
                )
            }
        }
    }

    override fun onResume() {
      super.onResume()
      requestCameraPermission()
      checkARAvailability()
    }

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA) // Request permission
        }
    }

    private fun checkARAvailability(){
        val hasCameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

        if (!hasCameraPermission) {
            ARStatus = "Camera permission is required for AR"
            return
        }

        ArCoreApk.getInstance().checkAvailabilityAsync(this) { availability ->
            isARAvailable = availability.isSupported
            ARStatus = if (isARAvailable)
            {
                "AR is available on this device"
            }
            else {
                "Sorry, AR is not available on this device"
            }
        }
    }
}
