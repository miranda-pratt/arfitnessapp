package com.example.activesphere

import android.Manifest
import android.content.ContentValues.TAG
import android.content.pm.PackageManager
import android.media.Image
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.google.ar.core.Frame
import com.google.ar.core.Session
import com.google.ar.core.exceptions.CameraNotAvailableException
import com.google.ar.core.exceptions.NotYetAvailableException
import com.google.ar.core.exceptions.UnavailableApkTooOldException
import com.google.ar.core.exceptions.UnavailableDeviceNotCompatibleException
import com.google.ar.core.exceptions.UnavailableSdkTooOldException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.random.Random

class BalloonPoppingGameActivity : AppCompatActivity() {

    private var isARAvailable by mutableStateOf(false)
    private lateinit var arCoreSessionHelper: ARHelper
    private var ARStatus by mutableStateOf("")
    private var session: Session? = null

    private var frameCount = 0
    private val frameInterval = 30

    private val balloonCoordinates = mutableListOf<BalloonCoordinates>()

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
                    LaunchedEffect(Unit) {
                        if (session != null) {
                            isARAvailable = true
                            ARStatus = "AR is available on this device"

                            session?.apply {
                                val version = GLES20.glGetString(GLES20.GL_VERSION)
                                Log.d("OpenGL", "GL Version: $version")

                                val textureId = IntArray(1)
                                GLES20.glGenTextures(1, textureId, 0)
                                GLES20.glBindTexture(
                                    GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                                    textureId[0]
                                )
                                setCameraTextureName(textureId[0])
                                Log.d("OpenGL", "Generated Texture ID: ${textureId[0]}")
                                if (textureId[0] == 0) {
                                    Log.e("OpenGL", "Texture ID generation failed!")
                                }
                            }
                        } else {
                            ARStatus = "Failed to create AR session"
                        }
                    }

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

                        // Base pose detector with streaming frames, when depending on the pose-detection sdk
                        val options = AccuratePoseDetectorOptions.Builder()
                            .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
                            .build()

                        val poseDetector = PoseDetection.getClient(options)

                        val childNodes = remember { mutableStateListOf<ModelNode>() }

                        LaunchedEffect(Unit) {
                            delay (1000L)
                            repeat(10) {
                                try {
                                    withContext(Dispatchers.Main) {
                                        val modelInstance = modelLoader.createModelInstance("models/balloon.glb")
                                        val x = Random.nextDouble(-0.5, 0.5).toFloat()
                                        val y = Random.nextDouble(0.0, 2.0).toFloat()
                                        val z = -1.0f

                                        val coordinate = BalloonCoordinates(x, y, z)
                                        balloonCoordinates.add(coordinate)

                                        val newNode = ModelNode(
                                            modelInstance = modelInstance,
                                            scaleToUnits = 0.05f,
                                            centerOrigin = Position(x, y, z)
                                        )

                                        Log.d("Balloon", "Balloon node created at x=$x y=$y z=$z")

                                        childNodes.add(newNode)
                                        delay(2000L)
                                    }
                                }
                                catch (e: Exception)
                                {
                                    Log.e("Balloon", "Error creating balloon")
                                }
                            }
                        }

                        ARScene(
                            // Ensure only one camera is in use
                            sessionCameraConfig = { arSession: Session ->
                                arSession.getSupportedCameraConfigs(CameraConfigFilter(arSession))
                                    .firstOrNull() ?: throw CameraNotAvailableException()
                            },

                            sessionConfiguration = { arSession : Session, config : Config ->
                                config.depthMode = Config.DepthMode.DISABLED // Disable depth for front camera
                                config.lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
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

                            childNodes = childNodes,

                            environment = environmentLoader.createEnvironment(
                                indirectLight = IndirectLight.Builder()
                                    .intensity(100000f)
                                    .build(engine)
                            ),

                            onSessionUpdated = { session, frame ->
                                detectPoseOnCameraFrame(frame, poseDetector)
                            }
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

    private var isProcessingFrame = false


    private fun detectPoseOnCameraFrame(frame: Frame, poseDetector: PoseDetector) {
        frameCount++
        if (frameCount % frameInterval != 0 || isProcessingFrame) return

        isProcessingFrame = true
        val cameraImage: Image?

        try {
            cameraImage = frame.acquireCameraImage()
            val image = InputImage.fromMediaImage(cameraImage, 0)

            poseDetector.process(image)
                .addOnSuccessListener { pose ->
                    val nose = pose.getPoseLandmark(PoseLandmark.NOSE)?.position
                    if (nose != null) {
                        Log.d("Pose Landmark", "Nose landmark ${nose.x}, ${nose.y}")
                    }

                    for (landmark in pose.allPoseLandmarks) {
                        val x = landmark.position.x
                        val y = landmark.position.y
                        Log.d("PoseLandmark", "Landmark ${landmark.landmarkType}: ($x, $y)")
                    }
                }
                .addOnFailureListener { error ->
                    Log.e(
                        "PoseDetection",
                        "Failed: ${error.message}"
                    )
                }
                .addOnCompleteListener {
                    cameraImage.close()
                    isProcessingFrame = false
                }

        } catch (e: NotYetAvailableException) {
            Log.w("PoseDetection", "Frame not yet available")
            isProcessingFrame = false
        } catch (e: Exception) {
            Log.e("PoseDetection", "Exception: ${e.message}", e)
            isProcessingFrame = false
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
    }

    override fun onDestroy() {
        super.onDestroy()
        session?.close()
        session = null
    }

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA) // Request permission
        }
    }

    private fun checkARAvailability() {
        val hasCameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

        if (!hasCameraPermission) {
            ARStatus = "Camera permission is required for AR.\n \nPlease go to settings -> Apps -> ActiveSphere -> Permissions to enable camera permission."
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