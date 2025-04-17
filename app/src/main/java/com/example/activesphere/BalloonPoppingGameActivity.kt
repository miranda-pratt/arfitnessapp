package com.example.activesphere

import android.Manifest
import android.content.ContentValues.TAG
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PointF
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.ar.core.ArCoreApk
import com.google.ar.core.CameraConfig
import com.google.ar.core.CameraConfigFilter
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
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
import io.github.sceneview.node.Node
import io.github.sceneview.rememberCollisionSystem
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberEnvironmentLoader
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberRenderer
import io.github.sceneview.rememberScene
import io.github.sceneview.rememberView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.sqrt
import kotlin.random.Random

class BalloonPoppingGameActivity : AppCompatActivity() {

    private var isARAvailable by mutableStateOf(false)
    private lateinit var arCoreSessionHelper: ARHelper
    private var ARStatus by mutableStateOf("")
    private var session: Session? = null

    private var frameCount = 0
    private val frameInterval = 30
    private var balloonsAdded = 0

    private val balloonCoordinates = mutableListOf<BalloonCoordinates>()
    private val balloonPoppingCount = mutableIntStateOf(0)
    private val childNodes = mutableStateMapOf<Int, Node>()

    private var isRunning by mutableStateOf(true)

    private lateinit var poseDetector: PoseDetector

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

        this.session = arCoreSessionHelper.tryCreateSession()
        if (session != null) {Toast.makeText(this, "AR is available!", Toast.LENGTH_SHORT).show() }

        val options = AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
            .build()

        poseDetector = PoseDetection.getClient(options)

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
                        Row (
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ){
                            Box (
                                modifier = Modifier
                                    .background(color = colorResource(R.color.Orange))
                                    .padding(horizontal = 25.dp, vertical = 35.dp)
                                    .alpha(1f)
                                    .zIndex(2f)
                            ) {
                                Text (
                                    text = "Balloons Popped: ${balloonPoppingCount.intValue}",
                                    fontSize = 16.sp
                                )
                            }

                            Box (
                                modifier = Modifier
                                    .background(color = colorResource(R.color.Orange))
                                    .padding(25.dp)
                                    .alpha(1f)
                                    .zIndex(2f)
                            ) {
                                CountdownTimer()
                            }
                        }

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

                        LaunchedEffect(Unit) {
                            if (!isRunning) return@LaunchedEffect
                            delay (1000L)
                            repeat(10) {
                                try {
                                    withContext(Dispatchers.Main) {
                                        val modelInstance = modelLoader.createModelInstance("models/balloon.glb")
                                        val x = Random.nextDouble(-3.0, 3.0).toFloat()
                                        val y = Random.nextDouble(-3.0, 3.0).toFloat()
                                        val z = -1.0f

                                        val coordinate = BalloonCoordinates(balloonsAdded, x, y, z)
                                        balloonCoordinates.add(coordinate)

                                        val newNode = ModelNode(
                                            modelInstance = modelInstance,
                                            scaleToUnits = 0.05f,
                                            centerOrigin = Position(x, y, z)
                                        )

                                        Log.d("Balloon", "Balloon node created at x=$x y=$y z=$z")

                                        childNodes[balloonsAdded] = newNode
                                        balloonsAdded++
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
                            sessionCameraConfig = {
                                arSession: Session -> getCameraConfig(arSession)
                                ?: throw CameraNotAvailableException()
                            },

                            sessionConfiguration = { arSession : Session, config : Config ->
                                config.depthMode = Config.DepthMode.DISABLED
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

                            childNodes = childNodes.values.toList(),

                            environment = environmentLoader.createEnvironment(
                                indirectLight = IndirectLight.Builder()
                                    .intensity(100000f)
                                    .build(engine)
                            ),

                            onSessionUpdated = { session, frame ->
                                val viewMatrix = FloatArray(16)
                                val projectionMatrix = FloatArray(16)

                                val screenWidth = resources.displayMetrics.widthPixels
                                val screenHeight = resources.displayMetrics.heightPixels

                                frame.camera.getViewMatrix(viewMatrix, 0)
                                frame.camera.getProjectionMatrix(projectionMatrix, 0, 0.1f, 100.0f)

                                detectPoseOnCameraFrame(frame, poseDetector)

                                childNodes.forEach { (_, node) ->
                                    val worldPos = floatArrayOf(node.worldPosition.x, node.worldPosition.y, node.worldPosition.z, 1f)

                                    val screenPos = worldToScreen(worldPos, viewMatrix, projectionMatrix, screenWidth, screenHeight)
                                    if (screenPos != null) {
                                        Log.d("BalloonScreenPos", "Screen pos: ${screenPos.x}, ${screenPos.y}")
                                    }
                                }

                            }
                        )
                        if (!isRunning) {
                            GameFinish()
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

    private fun getCameraConfig(session : Session) : CameraConfig?
    {
        val supportedConfigs = session.getSupportedCameraConfigs(CameraConfigFilter(session))
        var selectedConfig: CameraConfig? = null

        // Look for a front-facing camera
        for (config in supportedConfigs) {
            if (config.facingDirection === CameraConfig.FacingDirection.FRONT) {
                selectedConfig = config
                break
            }
        }


        // If no front camera is available, use any available camera
        if (selectedConfig == null && !supportedConfigs.isEmpty()) {
            selectedConfig = supportedConfigs[0]
        }


        // Apply the selected camera config
        if (selectedConfig != null) {
            session.setCameraConfig(selectedConfig)
            println("Selected Camera: " + selectedConfig.getFacingDirection())
        } else {
            println("No available camera configurations.")
        }
        return selectedConfig
    }

    private var isProcessingFrame = false

    private fun detectPoseOnCameraFrame(frame: Frame, poseDetector: PoseDetector) {
        frameCount++
        if (frameCount % frameInterval != 0 || isProcessingFrame) return

        if (frame.camera.trackingState != TrackingState.TRACKING) return

        isProcessingFrame = true
        val cameraImage: Image?

        try {
            cameraImage = frame.acquireCameraImage()
            val image = InputImage.fromMediaImage(cameraImage, 0)

            val screenWidth = resources.displayMetrics.widthPixels
            val screenHeight = resources.displayMetrics.heightPixels

            val viewMatrix = FloatArray(16)
            val projectionMatrix = FloatArray(16)
            frame.camera.getViewMatrix(viewMatrix, 0)
            frame.camera.getProjectionMatrix(projectionMatrix, 0, 0.1f, 100.0f)

            poseDetector.process(image)
                .addOnSuccessListener { pose ->
                    val poseList = listOfNotNull(
                        pose.getPoseLandmark(PoseLandmark.LEFT_WRIST)?.position,
                        pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST)?.position,
                        pose.getPoseLandmark(PoseLandmark.LEFT_PINKY)?.position,
                        pose.getPoseLandmark(PoseLandmark.RIGHT_PINKY)?.position,
                        pose.getPoseLandmark(PoseLandmark.LEFT_INDEX)?.position,
                        pose.getPoseLandmark(PoseLandmark.RIGHT_INDEX)?.position,
                        pose.getPoseLandmark(PoseLandmark.LEFT_THUMB)?.position,
                        pose.getPoseLandmark(PoseLandmark.RIGHT_THUMB)?.position
                    )

                    val poppedBalloons = mutableListOf<BalloonCoordinates>()

                    for (balloon in balloonCoordinates) {
                        val worldPos = floatArrayOf(
                            balloon.getXCoordinate(),
                            balloon.getYCoordinate(),
                            balloon.getZCoordinate(),
                            1f
                        )
                        val screenPos = worldToScreen(worldPos, viewMatrix, projectionMatrix, screenWidth, screenHeight)
                        if (screenPos != null) {
                            for (posePoint in poseList) {
                                val dx = screenPos.x - posePoint.x
                                val dy = screenPos.y - posePoint.y
                                val distance = sqrt(dx * dx + dy * dy)

                                if (distance < 100f) { // tweak threshold as needed
                                    Log.d("Balloon", "Balloon popped at distance $distance!")
                                    val balloonNumber = balloon.getBalloonNumber()
                                    poppedBalloons.add(balloon)
                                    childNodes.remove(balloonNumber)
                                    balloonPoppingCount.intValue++
                                    break // Don't check the same balloon with other points
                                }
                            }
                        }
                    }

                    balloonCoordinates.removeAll(poppedBalloons)

                    cameraImage.close()
                    isProcessingFrame = false
                }
                .addOnFailureListener { error ->
                    Log.e("PoseDetection", "Failed: ${error.message}")
                    cameraImage.close()
                    isProcessingFrame = false
                }
                .addOnCompleteListener {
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


    @Composable
    private fun CountdownTimer() {
        var timeLeft by remember { mutableLongStateOf(30000L) }

        LaunchedEffect(key1 = timeLeft) {
            if (timeLeft > 0) {
                delay(1000L)
                timeLeft -= 1000L
            }

            if (timeLeft <= 0) {
                isRunning = false
            }
        }

        Text (
            text = "Time remaining: ${timeLeft / 1000} seconds",
            fontSize = 16.sp
        )
    }

    @Composable
    private fun GameFinish() {
        session?.close()
        session = null
        DisplayGameOverScreen()
    }

    @Composable
    private fun DisplayGameOverScreen() {
        Column (
            modifier = Modifier
                .background(color = Color.Black)
                .fillMaxSize()
                .zIndex(3f)
        ) {
            Text(
                text = "Game Over!",
                textAlign = TextAlign.Center,
                color = Color.Red,
                fontSize = 45.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            )

            Text(
                text = "Balloons popped: ${balloonPoppingCount.intValue}"
            )

            val context = LocalContext.current

            Button(
                onClick = {
                    val intent = Intent(context, BalloonPoppingGameActivity::class.java)
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                modifier = Modifier
                    .padding(vertical = 50.dp)
            ) {
                Text(
                    text = "Play Again",
                    color = Color.Black,
                )
            }

            Button(
                onClick = {
                    val intent = Intent(context, HomeActivity::class.java)
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                modifier = Modifier
                    .padding(vertical = 50.dp)
            ) {
                Text (
                    text = "Return to home",
                    color = Color.Black,
                )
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
    }

    override fun onDestroy() {
        super.onDestroy()
        session?.close()
        session = null
        poseDetector.close()
    }

    private fun worldToScreen(
        worldPos: FloatArray, // [x, y, z, 1]
        viewMatrix: FloatArray,
        projMatrix: FloatArray,
        screenWidth: Int,
        screenHeight: Int
    ): PointF? {
        // Multiply: MVP = Projection * View * Model (Model is identity if worldPos is already world-space)
        val mvpMatrix = FloatArray(16)
        android.opengl.Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        val result = FloatArray(4)
        android.opengl.Matrix.multiplyMV(result, 0, mvpMatrix, 0, worldPos, 0)

        // Perspective divide
        if (result[3] == 0f) return null
        val ndcX = result[0] / result[3]
        val ndcY = result[1] / result[3]

        // Convert to screen coordinates
        val screenX = (ndcX + 1f) / 2f * screenWidth
        val screenY = (1f - ndcY) / 2f * screenHeight // Invert Y

        return PointF(screenX, screenY)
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