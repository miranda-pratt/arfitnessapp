package com.example.activesphere

import android.Manifest
import android.content.ContentValues.TAG
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.activesphere.ui.theme.ActiveSphereTheme
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Session
import com.google.ar.core.exceptions.CameraNotAvailableException
import com.google.ar.core.exceptions.UnavailableApkTooOldException
import com.google.ar.core.exceptions.UnavailableDeviceNotCompatibleException
import com.google.ar.core.exceptions.UnavailableSdkTooOldException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import io.github.sceneview.Scene
import io.github.sceneview.SceneView
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.collision.HitResult
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.CylinderNode
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberEnvironment
import io.github.sceneview.rememberEnvironmentLoader
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberOnGestureListener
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
            requestCameraPermission()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.releaseCamera()
        setContentView(R.layout.activity_balloon_popping_game)
        arCoreSessionHelper = ARHelper(this)
        checkARAvailability()
        session = arCoreSessionHelper.tryCreateSession()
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

            findViewById<ComposeView>(R.id.my_composable).setContent {
            MaterialTheme {
                Surface {
                    Text(
                        text = ARStatus,
                        color = if (isARAvailable) Color.Green else Color.Red,
                        modifier = Modifier
                            .zIndex(-1f)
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
        releaseCamera()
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

    private fun releaseCamera() {
        val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        try {
            for (cameraId in cameraManager.cameraIdList) {
                val cameraDevice = if (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.CAMERA
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return
                } else {
                    cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                        override fun onOpened(camera: CameraDevice) {
                            camera.close()
                        }
                        override fun onError(camera: CameraDevice, error: Int) {}
                        override fun onDisconnected(camera: CameraDevice) {}
                    }, null)
                }
            }
        } catch (e: Exception) {
            Log.e("Camera", "Failed to release camera: ${e.message}")
        }
    }
}






//
////        val sceneView = findViewById<ARSceneView>(R.id.sceneView)
////        sceneView.bringToFront()
////        sceneView.visibility = View.VISIBLE
////        sceneView.invalidate()
//
//        requestCameraPermission()
//        releaseCamera()
//
//        arCoreSessionHelper = ARHelper(this)
//        checkARAvailability()
//        session = arCoreSessionHelper.tryCreateSession()
//            arCoreSessionHelper.exceptionCallback =
//            { exception ->
//                ARStatus = when (exception) {
//                        is UnavailableUserDeclinedInstallationException ->
//                            "Please install Google Play Services for AR"
//                        is UnavailableApkTooOldException -> "Please update ARCore"
//                        is UnavailableSdkTooOldException -> "Please update this app"
//                        is UnavailableDeviceNotCompatibleException -> "This device does not support AR"
//                        is CameraNotAvailableException -> "Camera not available. Try restarting the app."
//                        else -> "Failed to create AR session: $exception"
//                    }
//                Log.e(TAG, "ARCore threw an exception", exception)
//            }
//
//
//        enableEdgeToEdge()
//        setContent {
//            ActiveSphereTheme {
//                Scaffold(
//                    content = { padding ->
//                        Column(
//                            modifier = Modifier
//                                .padding(padding)
//                                .verticalScroll(rememberScrollState())
//                        )
//                        {
//                            Text(
//                                text = "Balloon Popping Game",
//                                textAlign = TextAlign.Center,
//                                color = Color.Red,
//                                fontSize = 40.sp,
//                                lineHeight = 40.sp,
//                                fontWeight = FontWeight.Bold,
//                                modifier = Modifier
//                                    .padding(vertical = 50.dp, horizontal = 20.dp)
//                            )
//
//                            Text(
//                                text = ARStatus,
//                                color = if (isARAvailable) Color.Green else Color.Red,
//                            )
//
//                            if (isARAvailable)
//                            {
//                                val engine = rememberEngine()
//                                val view = rememberView(engine)
//                                val renderer = rememberRenderer(engine)
//                                val scene = rememberScene(engine)
//                                val modelLoader = rememberModelLoader(engine)
//                                val materialLoader = rememberMaterialLoader(engine)
//                                val environmentLoader = rememberEnvironmentLoader(engine)
//                                val collisionSystem = rememberCollisionSystem(view)
//
//                                ARScene(
//                                    // The modifier to be applied to the layout.
//                                    modifier = Modifier
//                                        .fillMaxSize(),
//                                    engine = engine,
//                                    view = view,
//                                    renderer = renderer,
//                                    scene = scene,
//                                    modelLoader = modelLoader,
//                                    materialLoader = materialLoader,
//                                    environmentLoader = environmentLoader,
//                                    collisionSystem = collisionSystem,
//                                    // Controls whether the render target (SurfaceView) is opaque or not.
//                                    isOpaque = true,
//                                    // Always add a direct light source since it is required for shadowing.
//                                    // We highly recommend adding an [IndirectLight] as well.
//                                    mainLightNode = rememberMainLightNode(engine) {
//                                        intensity = 100_000.0f
//                                    },
////                                    // Load the environement lighting and skybox from an .hdr asset file
//                                    environment = rememberEnvironment(environmentLoader) {
//                                        environmentLoader.createHDREnvironment(
//                                            assetFileLocation = "environments/autumn_field_puresky_4k.hdr"
//                                        )!!
//                                    },
//
//                                    cameraNode = rememberARCameraNode(engine),
//                                    // Scene nodes
//                                    childNodes = rememberNodes {
//                                        // Add a glTF model
//                                        add(
//                                            ModelNode(
//                                                // Load it from a binary .glb in the asset files
//                                                modelInstance = modelLoader.createModelInstance(
//                                                    assetFileLocation = "models/cc0_balloon.glb"
//                                                ),
//                                                scaleToUnits = 1.0f
//                                            )
//                                        )
//                                        // Add a Cylinder geometry
//                                        add(
//                                            CylinderNode(
//                                            engine = engine,
//                                            radius = 0.2f,
//                                            height = 2.0f,
//                                            // Choose the basic material appearance
//                                            materialInstance = materialLoader.createColorInstance(
//                                                color = Color.Blue,
//                                                metallic = 0.5f,
//                                                roughness = 0.2f,
//                                                reflectance = 0.4f
//                                            )
//                                        ).apply {
//                                            // Position it on top of the model and rotate it
//                                            transform(
//                                                position = Position(y = 1.0f),
//                                                rotation = Rotation(x = 90.0f)
//                                            )
//                                        })
//                                        // ...See all available nodes in the nodes package
//                                    },
//                                    // The listener invoked for all the gesture detector callbacks.
//                                    // Detects various gestures and events.
//                                    // The gesture listener callback will notify users when a particular motion event has occurred.
//                                    // Responds to Android touch events with listeners.
//                                    onGestureListener = rememberOnGestureListener(
//                                        onDoubleTapEvent = { event, tapedNode ->
//                                            // Scale up the tap node (if any) on double tap
//                                            tapedNode?.let { it.scale *= 2.0f }
//                                        }),
//                                    // Receive basics on touch event on the view
//                                    onTouchEvent = { event: MotionEvent, hitResult: HitResult? ->
//                                        hitResult?.let { println("World tapped : ${it.worldPosition}") }
//                                        // The touch event is not consumed
//                                        false
//                                    },
//                                    // Invoked when an frame is processed.
//                                    // Registers a callback to be invoked when a valid Frame is processing.
//                                    // The callback to be invoked once per frame **immediately before the scene is updated.
//                                    // The callback will only be invoked if the Frame is considered as valid.
////                                    onFrame = { frameTimeNanos ->
////                                    }
//                                )
//
//                                session?.update()
//                            }
//                        }
//                    }
//                )
//            }
//        }
//    }
//
