package com.example.activesphere

import android.Manifest
import android.content.ContentValues.TAG
import android.content.pm.PackageManager
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.ar.core.ArCoreApk
import com.google.ar.core.CameraConfigFilter
import com.google.ar.core.Config
import com.google.ar.core.Session
import com.google.ar.core.exceptions.CameraNotAvailableException
import com.google.ar.core.exceptions.UnavailableApkTooOldException
import com.google.ar.core.exceptions.UnavailableDeviceNotCompatibleException
import com.google.ar.core.exceptions.UnavailableSdkTooOldException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import io.github.sceneview.SceneView
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.managers.color
import io.github.sceneview.math.Position
import io.github.sceneview.node.LightNode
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

        if (session != null) {
            session?.pause()
        }
        session?.close()
        session = null

        this.session = arCoreSessionHelper.tryCreateSession()
        session?.apply {
            val version = GLES20.glGetString(GLES20.GL_VERSION)
            Log.d("OpenGL", "GL Version: $version")

            val textureId = IntArray(1)
            GLES20.glGenTextures(1, textureId, 0)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId[0])
            setCameraTextureName(textureId[0])
            Log.d("OpenGL", "Generated Texture ID: ${textureId[0]}")
            if (textureId[0] == 0) {
                Log.e("OpenGL", "Texture ID generation failed!")
            }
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
                        Toast.makeText(this, "AR is available!", Toast.LENGTH_SHORT).show()

                        val firebase = Firebase()
                        firebase.unlockAchievement("achievement4")

                        val engine = rememberEngine()
                        val view = rememberView(engine)
                        val renderer = rememberRenderer(engine)
                        val scene = rememberScene(engine)
                        val modelLoader = rememberModelLoader(engine)
                        val materialLoader = rememberMaterialLoader(engine)
                        val environmentLoader = rememberEnvironmentLoader(engine)
                        val collisionSystem = rememberCollisionSystem(view)

                        LaunchedEffect(session) {
                            session?.resume()
                        }

                        ARScene(
                            // Ensure only one camera is in use
                            sessionCameraConfig = { arSession: Session ->
                                arSession.getSupportedCameraConfigs(CameraConfigFilter(arSession))
                                    .firstOrNull() ?: throw CameraNotAvailableException()
                            },

                            sessionConfiguration = { arSession : Session, config : Config ->
                                config.depthMode = Config.DepthMode.DISABLED // Disable depth for front camera
                                config.lightEstimationMode = Config.LightEstimationMode.DISABLED
                            },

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
                                LightNode(
                                    engine = engine,
                                    type = LightManager.Type.SPOT,
                                    apply = {
                                        color(SceneView.DEFAULT_MAIN_LIGHT_COLOR)
                                        falloff(1000f)
                                        intensity(48_000_0.0f)
                                        direction(0f, 0f, -3f)
                                        position(0f, 0f, -3f)
                                    })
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
                            environment = environmentLoader.createEnvironment(
                                indirectLight = IndirectLight.Builder()
                                    .intensity(100000f)
                                    .build(engine)
                            ),
                        ) {
                            // Base pose detector with streaming frames, when depending on the pose-detection sdk
                            val options = PoseDetectorOptions.Builder()
                                .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                                .setPreferredHardwareConfigs(AccuratePoseDetectorOptions.CPU_GPU)
                                .build()

                            val poseDetector = PoseDetection.getClient(options)
                        }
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
        session?.pause()
        session?.close()
        session = null
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseCamera()
        session?.close()
        session = null
    }

    fun releaseCamera() {
        session?.pause()
        session?.close()
        session = null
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