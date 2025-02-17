package com.example.activesphere

import android.Manifest
import android.content.ContentValues.TAG
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Session
import com.google.ar.core.exceptions.CameraNotAvailableException
import com.google.ar.core.exceptions.UnavailableApkTooOldException
import com.google.ar.core.exceptions.UnavailableDeviceNotCompatibleException
import com.google.ar.core.exceptions.UnavailableSdkTooOldException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.collision.HitResult
import io.github.sceneview.math.Position
import io.github.sceneview.node.CylinderNode
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberEnvironmentLoader
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberRenderer
import io.github.sceneview.rememberScene
import io.github.sceneview.rememberView

class BalloonPoppingGameActivity : AppCompatActivity() {

    private var isARAvailable by mutableStateOf(false)
    private lateinit var arCoreSessionHelper: ARHelper
    private var ARStatus by mutableStateOf("")
    private var session: Session? = null

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Camera permission denied, please enable camera for AR.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        arCoreSessionHelper = ARHelper(this)
        if (checkARAvailability()) {
            session = arCoreSessionHelper.tryCreateSession()
        }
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

            setContent {
                Surface {
                    if (isARAvailable) {
                        Toast.makeText(this,"AR is available!", Toast.LENGTH_SHORT).show()

                        val engine = rememberEngine()
                        val view = rememberView(engine)
                        val renderer = rememberRenderer(engine)
                        val scene = rememberScene(engine)
                        val modelLoader = rememberModelLoader(engine)
                        val materialLoader = rememberMaterialLoader(engine)
                        val environmentLoader = rememberEnvironmentLoader(engine)
                        val collisionSystem = rememberCollisionSystem(view)

                        ARScene(
                            modifier = Modifier
                                .fillMaxSize(),
                            engine = engine,
                            view = view,
                            renderer = renderer,
                            scene = scene,
                            modelLoader = modelLoader,
                            materialLoader = materialLoader,
                            environmentLoader = environmentLoader,
                            collisionSystem = collisionSystem,
                            isOpaque = true,
                            mainLightNode = rememberMainLightNode(engine) {
                                intensity = 100_000.0f
                            },

                            cameraNode = rememberARCameraNode(engine),

                            childNodes = rememberNodes {
                                add(
                                    ModelNode(
                                        // Load it from a binary .glb in the asset files
                                        modelInstance = modelLoader.createModelInstance(
                                            assetFileLocation = "models/balloon.glb"
                                        ),
                                        scaleToUnits = 0.2f,
                                        centerOrigin = Position(x = 0.0f, y = 0.0f, z = 0.0f)
                                    )
                                )
                            },
                        )
                    }
                    else {
                        Text(
                            text = ARStatus,
                            color = Color.Red,
                            fontSize = 24.sp,
                            modifier = Modifier
                                .zIndex(-1f)
                                .padding(vertical = 50.dp, horizontal = 20.dp)
                                .fillMaxSize()
                        )
                    }
                }
            }
    }

    override fun onResume() {
        super.onResume()
        requestCameraPermission()
        checkARAvailability()
        try {
            session?.resume()
        } catch (e: CameraNotAvailableException) {
            Log.e("AR", "Camera not available. Closing app.")
            finish()
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            session?.pause()  // Pause the AR session
        } catch (e: Exception) {
            Log.e("AR", "Error stopping session: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        session?.close()
    }

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA) // Request permission
        }
    }

    private fun checkARAvailability() : Boolean{
        val hasCameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

        if (!hasCameraPermission) {
            ARStatus = "Camera permission is required for AR.\n \nPlease go to settings -> Apps -> ActiveSphere -> Permissions to enable camera permission."
            return false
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
        return isARAvailable
    }
}