package com.activesphere.app.ar

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.media.Image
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.activesphere.app.R
import com.activesphere.app.achievements.Firebase
import com.google.android.filament.IndirectLight
import com.google.android.filament.LightManager
import com.google.android.filament.View
import com.google.ar.core.ArCoreApk
import com.google.ar.core.CameraConfig
import com.google.ar.core.CameraConfigFilter
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Pose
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
import dev.romainguy.kotlin.math.Float3
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.loaders.ModelLoader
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
import io.github.sceneview.utils.worldToScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class BalloonPoppingGameActivity : AppCompatActivity() {

    // isARAvailable boolean for ARStatus
    private var isARAvailable by mutableStateOf(false)

    // Initialise ARHelper object
    private lateinit var arCoreSessionHelper: ARHelper

    // arStatus mutable text to give details of an exception
    private var arStatus by mutableStateOf("")

    // Declare a null session
    private var session: Session? = null

    // Set frameCount to carry out pose detection every set frame interval
    private var frameCount = 0

    // Set frameInterval for how often (in terms of frames) pose detection should occur
    private val frameInterval = 60

    // Counter for number of balloons added
    private var balloonsAdded = 0

    // List of balloon coordinates of each balloon
    private val balloonCoordinates = mutableListOf<BalloonCoordinates>()

    // Counter of balloons popped
    private val balloonPoppingCount = mutableIntStateOf(0)

    // Map of child nodes (balloon nodes) with int balloon number and key of the node
    private val childNodes = mutableStateMapOf<Int, Node>()

    // Boolean that indicates if AR Game is running
    private var isRunning by mutableStateOf(true)

    // Declare poseDetector
    private lateinit var poseDetector: PoseDetector

    // Balloon indicated if balloons have been spawned
    private var hasSpawnedBalloons = false

    // Boolean to determine if a camera image frame is being processed for pose detection
    private var isProcessingFrame = false

    // Request camera permission and use Toast [] to give user feedback from this operation
    // Inspired by []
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

        // Set up an exception callback to manage exceptions for tryCreateSession method []
        arCoreSessionHelper.exceptionCallback =
            { exception ->
                arStatus = when (exception) {
                    is UnavailableUserDeclinedInstallationException ->
                        "Please install Google Play Services for AR"
                    is UnavailableApkTooOldException -> "Please update ARCore"
                    is UnavailableSdkTooOldException -> "Please update this app"
                    is UnavailableDeviceNotCompatibleException -> "This device does not support AR"
                    is CameraNotAvailableException -> "Camera not available. Try restarting the app."
                    else -> "Failed to create AR session: $exception"
                }
                Log.e(ContentValues.TAG, "ARCore threw an exception", exception)
            }

        // Call tryCreateSession to see if a method could be made
        this.session = arCoreSessionHelper.tryCreateSession()

        // If session is created use Toast [] to tell the user AR is available
        if (session != null) {
            Toast.makeText(this, "AR is available!", Toast.LENGTH_SHORT).show() }

        // Set options for pose detection - accurate pose detector in stream mode []
        val options = AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
            .build()

        // Create pose detector using options declared previously
        poseDetector = PoseDetection.getClient(options)

        setContent {
            Surface {
                // Set ARStatus depending on if session has been created
                LaunchedEffect(Unit) {
                    if (session != null) {
                        isARAvailable = true
                        arStatus = "AR is available on this device"
                        Log.d("Session", "Session created")
                    } else {
                        arStatus = "Failed to create AR session"
                    }
                }

                // If AR is available continue with the game
                if (isARAvailable) {
                    // Create Firebase to unlock achievement 4 'adventurer' to play 1 AR Game
                    val firebase = Firebase()
                    firebase.unlockAchievement("achievement4")

                    // SceneView code []

                    // Filament 3D engine
                    val engine = rememberEngine()

                    // Core rendering components
                    val view = rememberView(engine)
                    val renderer = rememberRenderer(engine)
                    val scene = rememberScene(engine)

                    // Asset loaders
                    val modelLoader = rememberModelLoader(engine)
                    val materialLoader = rememberMaterialLoader(engine)
                    val environmentLoader = rememberEnvironmentLoader(engine)

                    // Collision system
                    val collisionSystem = rememberCollisionSystem(view)

                    ARScene(

                        // Configure AR session camera
                        sessionCameraConfig = { arSession: Session ->
                            getCameraConfig(arSession)
                                ?: throw CameraNotAvailableException()
                        },

                        // Set options for AR session
                        sessionConfiguration = { session, config: Config ->

                            // If depth mode available use depth mode, else disable depth mode
                            if (session.isDepthModeSupported(Config.DepthMode.AUTOMATIC)) {
                                config.depthMode = Config.DepthMode.AUTOMATIC
                                Log.d("ARSession", "Depth mode AUTOMATIC is supported and enabled")
                            } else {
                                config.depthMode = Config.DepthMode.DISABLED
                                Log.d("ARSession", "Depth mode not supported, disabling depth")
                            }

                            // Disable light estimation
                            config.lightEstimationMode =
                                Config.LightEstimationMode.DISABLED

                            // Use latest camera image for pose detection
                            config.updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
                        },

                        modifier = Modifier.Companion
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

                        // Add a light source - to allow balloon models to be visible
                        mainLightNode = rememberMainLightNode(engine) {
                            LightNode(
                                engine = engine,
                                type = LightManager.Type.DIRECTIONAL,
                                apply = {
                                    intensity(2000f)
                                    direction(0f, -1f, 0f)
                                })
                        },

                        // Configure camera
                        cameraNode = rememberARCameraNode(engine),

                        // Set child nodes (balloon models)
                        childNodes = childNodes.values.toList(),

                        // Set up environment lighting
                        environment = environmentLoader.createEnvironment(
                            indirectLight = IndirectLight.Builder()
                                .intensity(50000f)
                                .build(engine)
                        ),

                        // Frame update callback - call spawnBalloons and poseDetection method
                        onSessionUpdated = { _, frame ->
                            try {
                                // If ready to spawn balloons, call spawnBalloons
                                if (!hasSpawnedBalloons && frame.camera.trackingState == TrackingState.TRACKING) {
                                    hasSpawnedBalloons = true
                                    spawnBalloons(modelLoader, frame.camera.pose)
                                }

                                // Pose detection for balloon popping
                                detectPoseOnCameraFrame(frame, poseDetector, view)
                            } catch (e: Exception) {
                                Log.e("ARCrash", "Safe catch in session update: ${e.message}")
                            }
                        }
                    )

                    // When game has finished running call GameFinish method
                    if (!isRunning) {
                        GameFinish()
                    }

                    // At the top of the screen, display balloon popping count and game timer
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Balloon popping count
                        Box(
                            modifier = Modifier.Companion
                                .background(color = colorResource(R.color.Orange))
                                .padding(horizontal = 25.dp, vertical = 35.dp)
                                .alpha(1f)
                                .zIndex(2f)
                        ) {
                            Text(
                                text = "Balloons Popped: ${balloonPoppingCount.intValue}",
                                fontSize = 16.sp
                            )
                        }

                        // Countdown timer
                        Box(
                            modifier = Modifier.Companion
                                .background(color = colorResource(R.color.Orange))
                                .padding(25.dp)
                                .alpha(1f)
                                .zIndex(2f)
                        ) {
                            CountdownTimer()
                        }
                    }

                // If AR is not available display arStatus containing info why AR is not available
                } else {
                    Text(
                        text = arStatus,
                        color = Color.Companion.Red,
                        fontSize = 24.sp,
                        modifier = Modifier.Companion
                            .zIndex(-1f)
                            .padding(vertical = 50.dp, horizontal = 20.dp)
                            .fillMaxSize()
                    )
                }
            }
        }
    }

    /**
     * Method to get an appropriate cameraConfig
     * Inspired by []
     * Looks to see if front camera AR is available,
     * If front camera config available use front camera
     * Else use any available camera
     * @param session to find supported CameraConfig
     * @returns selectedConfig : CameraConfig? selected (can be null if no config found)
     */
    private fun getCameraConfig(session : Session) : CameraConfig?
    {
        // Find supportedCameraConfigs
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
        if (selectedConfig == null && supportedConfigs.isNotEmpty()) {
            selectedConfig = supportedConfigs[0]
        }

        // Apply and return selected camera config
        if (selectedConfig != null) {
            session.setCameraConfig(selectedConfig)
            println("Selected Camera: " + selectedConfig.getFacingDirection())
        } else {
            println("No available camera configurations.")
        }
        return selectedConfig
    }

    /**
     * Method to spawn balloon models - 10 balloon models in total spaced 2 seconds apart
     * Inspired by []
     * @param modelLoader : configured from sceneView
     * @param framePose : AR pose to attempt to spawn balloon models around the user
     */
    private fun spawnBalloons(modelLoader: ModelLoader, framePose: Pose?) {
        // Load the balloon model
        // Reference for balloon model []
        val modelInstance = modelLoader.createModelInstance("models/balloon.glb")

        // Use a coroutine to take model loading off the main thread to attempt to improve performance and reduce game lag
        CoroutineScope(Dispatchers.Main.immediate).launch {

            // Repeat balloon spawning 10 times to spawn 10 balloons
            repeat(10) {
                framePose?.let { pose ->
                    // Spawn balloons in front of the camera
                    val forward = floatArrayOf(0f, 0f, -1.0f)

                    // Use pose.makeTranslation to attempt to spawn balloon coordinates near the user []
                    val newPose = pose.compose(Pose.makeTranslation(forward))

                    // Generate random x and y coordinates
                    val x = newPose.tx() + Random.Default.nextFloat() * 0.6f - 0.1f
                    val y = newPose.ty() + 0.2f + Random.Default.nextFloat() * 0.4f
                    val z = newPose.tz()

                    // Create balloonCoordinate object and add to list - to be used later for balloon popping
                    val coordinate = BalloonCoordinates(balloonsAdded, x, y)
                    balloonCoordinates.add(coordinate)

                    // Create new balloon model for generated x and y coordiantes
                    val newNode = ModelNode(
                        modelInstance = modelInstance,
                        scaleToUnits = 0.05f,
                        centerOrigin = Float3(x, y, z)
                    )

                    Log.d("Balloon", "Added balloon #$balloonsAdded at x=$x y=$y z=$z | total=${childNodes.size + 1}")

                    // Add node to child nodes to display in ARScene View
                    childNodes[balloonsAdded] = newNode
                    balloonsAdded++

                    // 2 second delay when spawning balloon
                    delay(2000L)
                }
            }
        }
    }

    /**
     * Method that uses MLKit pose detection to pop the balloons
     * Inspired by []
     * @param frame : to run pose detection
     * @param poseDetector : poseDetector object
     * @param view : view to run pose detection on
     */
    private fun detectPoseOnCameraFrame(frame: Frame, poseDetector: PoseDetector, view: View) {
        // Guard to avoid running pose detection on invalid session or poseDetector
        if (!isARAvailable || session == null || !::poseDetector.isInitialized) return

        // Pose detection is run every frameInterval frames instead of every frame to avoid lag
        frameCount++
        if (frameCount % frameInterval != 0 || isProcessingFrame) return

        // If camera is not tracking do not do pose detection
        if (frame.camera.trackingState != TrackingState.TRACKING) return

        // Set isProcessingFrame is true to only process one frame at a time
        isProcessingFrame = true
        var cameraImage: Image? = null

        try {
            // Get camera image from frame []
            cameraImage = frame.acquireCameraImage()
            if (isProcessingFrame || cameraImage != null) return

            // Get image
            val image = InputImage.fromMediaImage(cameraImage, 0)

            // Carry out poseDetection on the image
            poseDetector.process(image)
                .addOnSuccessListener { pose ->
                    // Pose detection on left/right index and pinky
                    var poseList = listOfNotNull(
                        pose.getPoseLandmark(PoseLandmark.LEFT_PINKY)?.position,
                        pose.getPoseLandmark(PoseLandmark.LEFT_INDEX)?.position,
                        pose.getPoseLandmark(PoseLandmark.RIGHT_PINKY)?.position,
                        pose.getPoseLandmark(PoseLandmark.RIGHT_INDEX)?.position)
                    // If pose detection on previous pose points, try left/right wrist
                    if (poseList.isEmpty()) {
                        poseList = listOfNotNull(
                            pose.getPoseLandmark(PoseLandmark.LEFT_WRIST)?.position,
                            pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST)?.position)
                    }
                    // If pose detection on previous pose points, try left/right thumb
                    if (poseList.isEmpty()) {
                        poseList = listOfNotNull(
                            pose.getPoseLandmark(PoseLandmark.LEFT_THUMB)?.position,
                            pose.getPoseLandmark(PoseLandmark.RIGHT_THUMB)?.position)
                    }

                    // Handle empty pose list
                    if (poseList.isEmpty()) {
                        Log.d("Poses", "Empty pose list")
                    }

                    // Balloon popping
                    val poppedBalloons = mutableListOf<BalloonCoordinates>()

                    // Iterate over all balloons to see if any balloons popped from pose points
                    for (balloon in balloonCoordinates) {
                        // Get balloon x and y coordinates
                        val position =
                            Float3(balloon.getXCoordinate(), balloon.getYCoordinate(), -1f)

                        // World to screen method []
                        // Converts balloons coordinates onto same coordinate space as pose detection
                        val screenPos = view.worldToScreen(position)
                        if (screenPos != null) {
                            for (posePoint in poseList) {
                                Log.d("Pose", "Pose: ${posePoint.x}, ${posePoint.y}")
                                Log.d("Balloon", "Balloon: ${screenPos.x}, ${screenPos.y}")

                                // Use Pythagoras theorem to calculate difference between pose point and balloon
                                val dx = screenPos.x - posePoint.x
                                val dy = screenPos.y - posePoint.y
                                val distance = (dx * dx + dy * dy)

                                // If pose point within distance threshold, pop the balloon!
                                // Use square instead of square root as square root computationally expensive
                                if (distance < (100f * 100f)) {
                                    Log.d("Balloon", "Balloon popped at distance $distance!")

                                    // Remove the balloon from the screen
                                    val balloonNumber = balloon.getBalloonNumber()
                                    poppedBalloons.add(balloon)
                                    childNodes.remove(balloonNumber)

                                    // Increment balloon popping count
                                    balloonPoppingCount.intValue++

                                    // Don't check the same balloon with other points
                                    break
                                }
                            }
                        }
                    }

                    // Remove all popped balloons from the screen
                    balloonCoordinates.removeAll(poppedBalloons)

                    // Close the camera image and set boolean to finish frame processing
                    cameraImage.close()
                    isProcessingFrame = false
                }

                // On failure log the error, close the camera image and set boolean to finish frame processing
                .addOnFailureListener { error ->
                    Log.e("PoseDetection", "Failed: ${error.message}")
                    cameraImage.close()
                    isProcessingFrame = false
                }

                // On completion close the camera image and set boolean to finish frame processing
                .addOnCompleteListener {
                    isProcessingFrame = false
                    cameraImage.close()
                }

        // Throw exceptions from pose detection
        } catch (e: NotYetAvailableException) {
            Log.w("PoseDetection", "Warning: ${e.message}. Frame not yet available.")
            isProcessingFrame = false
        } catch (e: Exception) {
            Log.e("PoseDetection", "Exception: ${e.message}", e)
            isProcessingFrame = false

        // Always close the camera image
        } finally {
            cameraImage?.close()
        }
    }

    /**
     * Method for the game countdown timer for 30 seconds
     * Inspired by []
     */
    @Composable
    private fun CountdownTimer() {
        // Set timer length of 30000 milliseconds (30 seconds)
        var timeLeft by remember { mutableLongStateOf(30000L) }

        // Use a launched effect for timer to avoid blocking main thread
        LaunchedEffect(key1 = timeLeft) {
            // Every second remove 1 second from timer
            if (timeLeft > 0) {
                delay(1000L)
                timeLeft -= 1000L
            }

            // When time left reaches 0, end timer
            if (timeLeft <= 0) {
                isRunning = false
            }
        }

        // Display timer text
        Text(
            text = "Time remaining: ${timeLeft / 1000} seconds",
            fontSize = 16.sp
        )
    }

    /**
     * GameFinish method is called at the end of the game
     */
    @Composable
    private fun GameFinish() {
        // Close the session and pose detector
        try {
            session?.close()
            session = null
            poseDetector.close()
            Log.d("ARSession", "Session closed")
        } catch (e: Exception) {
            Log.e("ARSession", "Failed to close session: ${e.message}")
        }

        // Start intent for GameOver screen
        val intent = Intent(LocalContext.current, GameOverActivity::class.java)

        // Use putExtra to send balloonPoppingCount value to GameOverActivity []
        intent.putExtra("balloonPoppingCount", balloonPoppingCount.intValue)
        startActivity(intent)
    }

    /**
     * onResume method to handle session resuming []
     * A common use case is resuming the session to request camera permission
     */
    override fun onResume() {
        super.onResume()

        // Request camera permission
        requestCameraPermission()

        // CheckARAvailability again
        checkARAvailability()

        // Try to resume the session
        try {
            session?.resume()
            Log.d("Session", "Session resumed")
        } catch (e: CameraNotAvailableException) {
            Log.e("AR", "Error ${e.message }. Camera not available, closing app.")
            finish()
        } catch (e: Exception) {
            Log.e("ARSession", "Failed to resume: ${e.message}")
        }
    }

    /**
     * onPause method to handle session pausing []
     */
    override fun onPause() {
        super.onPause()

        // Stop processing frame
        isProcessingFrame = false

        // Try to pause the session
        try {
            session?.pause()
            Log.d("Session", "Session paused")
        } catch (e: Exception) {
            Log.e("ARSession", "Failed to pause: ${e.message}")
        }
    }

    /**
     * onDestroy method to handle session end []
     */
    override fun onDestroy() {
        super.onDestroy()

        // Stop processing frame
        isProcessingFrame = false

        // Close session and pose detector
        try {
            session?.close()
            session = null
            poseDetector.close()
            Log.d("Session", "Session closed")
        } catch (e: Exception) {
            Log.e("ARSession", "Failed to close: ${e.message}")
        }
    }

    /**
     * Request camera permission method []
     */
    private fun requestCameraPermission() {
        // If camera permission not provided, request permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    /**
     * Method to check AR availability
     * Inspired by []
     */
    private fun checkARAvailability() {
        // Check if camera permission has been provided
        val hasCameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

        // If user does not have camera permission, provide message to the user
        if (!hasCameraPermission) {
            arStatus = "Camera permission is required for AR.\n \nPlease go to settings -> Apps -> ActiveSphere -> Permissions to enable camera permission."
        }

        // Check if AR is available and provide message to the user
        ArCoreApk.getInstance().checkAvailabilityAsync(this) { availability ->
            isARAvailable = availability.isSupported
            arStatus = if (isARAvailable)
            {
                "AR is available on this device"
            }
            else {
                "Sorry, AR is not available on this device"
            }
        }
    }
}