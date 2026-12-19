package com.signspeak.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.signspeak.app.SignSpeakApp
import com.signspeak.app.ml.HandLandmarkHelper
import com.signspeak.app.ml.PredictionSmoother
import com.signspeak.app.ml.TfliteSignClassifier
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import com.signspeak.app.data.model.SignCatalog
@Composable
fun TranslateScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var translatedText by remember { mutableStateOf("") }
    var saveMessage by remember { mutableStateOf("") }
    var ttsReady by remember { mutableStateOf(false) }

    // Hand landmark coordinates received from MediaPipe.
    var handLandmarks by remember {
        mutableStateOf<List<List<Pair<Float, Float>>>>(emptyList())
    }

    val historyRepository = remember {
        (context.applicationContext as SignSpeakApp).historyRepository
    }

    // Initialize Text-to-Speech.
    val textToSpeech = remember {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }

    DisposableEffect(textToSpeech) {
        textToSpeech.language = Locale.US

        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var cameraError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        cameraError = null
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SignSpeak Translator",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when {
                !hasCameraPermission -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Camera permission is required.")

                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    Manifest.permission.CAMERA
                                )
                            }
                        ) {
                            Text("Grant Camera Permission")
                        }
                    }
                }

                cameraError != null -> {
                    Text("Camera error: $cameraError")
                }

                else -> {
                    Box(modifier = Modifier.fillMaxSize()) {

                        CameraPreview(
                            modifier = Modifier.fillMaxSize(),

                            onWordDetected = { id ->
                                // Show the readable label ("Thank you"), not the model id ("thankyou")
                                val word = SignCatalog.byId(id)?.label ?: id
                                translatedText =
                                    if (translatedText.isBlank()) {
                                        word
                                    } else {
                                        "$translatedText $word"
                                    }

                                saveMessage = ""
                            },

                            onError = {
                                cameraError = it
                            },

                            onLandmarksDetected = { landmarks ->
                                handLandmarks = landmarks
                            }
                        )

                        // Draw the hand skeleton over the camera preview.
                        HandSkeletonOverlay(
                            hands = handLandmarks,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Translated Sentence",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = translatedText.ifEmpty {
                "Your signs will appear here..."
            },
            style = MaterialTheme.typography.bodyLarge
        )

        if (saveMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = saveMessage,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    textToSpeech.speak(
                        translatedText,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "SignSpeakTranslation"
                    )
                },
                enabled = translatedText.isNotBlank() && ttsReady
            ) {
                Text("Speak")
            }

            Button(
                onClick = {
                    val sentence = translatedText.trim()

                    if (sentence.isNotEmpty()) {
                        coroutineScope.launch {
                            try {
                                historyRepository.saveTranslation(sentence)
                                saveMessage = "Translation saved successfully!"
                            } catch (exception: Exception) {
                                Log.e(
                                    "SignSpeakHistory",
                                    "Failed to save translation",
                                    exception
                                )

                                saveMessage = "Unable to save translation."
                            }
                        }
                    }
                },
                enabled = translatedText.isNotBlank()
            ) {
                Text("Save Translation")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    translatedText = ""
                    saveMessage = ""
                    textToSpeech.stop()
                }
            ) {
                Text("Clear")
            }

            Button(
                onClick = {
                    translatedText = translatedText.trimEnd()
                        .substringBeforeLast(" ", "")

                    saveMessage = ""
                    textToSpeech.stop()
                }
            ) {
                Text("Delete Last")
            }
        }
    }
}

@Composable
private fun HandSkeletonOverlay(
    hands: List<List<Pair<Float, Float>>>,
    modifier: Modifier = Modifier
) {
    // MediaPipe hand connections.
    val connections = listOf(
        // Thumb
        0 to 1, 1 to 2, 2 to 3, 3 to 4,

        // Index finger
        0 to 5, 5 to 6, 6 to 7, 7 to 8,

        // Middle finger
        5 to 9, 9 to 10, 10 to 11, 11 to 12,

        // Ring finger
        9 to 13, 13 to 14, 14 to 15, 15 to 16,

        // Little finger
        13 to 17, 17 to 18, 18 to 19, 19 to 20,

        // Palm
        0 to 17
    )

    Canvas(modifier = modifier) {
        hands.forEach { points ->

            // Draw connecting lines.
            connections.forEach { (start, end) ->
                if (start < points.size && end < points.size) {
                    val startPoint = points[start]
                    val endPoint = points[end]

                    drawLine(
                        color = Color(0xFF00E5FF),
                        start = Offset(
                            startPoint.first * size.width,
                            startPoint.second * size.height
                        ),
                        end = Offset(
                            endPoint.first * size.width,
                            endPoint.second * size.height
                        ),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Draw landmark circles.
            points.forEach { point ->
                drawCircle(
                    color = Color(0xFFFFC107),
                    radius = 5.dp.toPx(),
                    center = Offset(
                        point.first * size.width,
                        point.second * size.height
                    )
                )
            }
        }
    }
}

@Composable
private fun CameraPreview(
    modifier: Modifier = Modifier,
    onWordDetected: (String) -> Unit,
    onError: (String) -> Unit,
    onLandmarksDetected: (List<List<Pair<Float, Float>>>) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val latestOnWordDetected by rememberUpdatedState(onWordDetected)
    val latestOnError by rememberUpdatedState(onError)
    val latestOnLandmarksDetected by rememberUpdatedState(
        onLandmarksDetected
    )

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner, previewView) {
        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        val cameraExecutor: ExecutorService =
            Executors.newSingleThreadExecutor()

        val mainExecutor = ContextCompat.getMainExecutor(context)

        var cameraProvider: ProcessCameraProvider? = null
        var imageAnalysis: ImageAnalysis? = null
        var handHelper: HandLandmarkHelper? = null
        var classifier: TfliteSignClassifier? = null

        cameraProviderFuture.addListener({
            try {
                val provider = cameraProviderFuture.get()
                cameraProvider = provider

                val cameraSelector = when {
                    provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                        CameraSelector.DEFAULT_FRONT_CAMERA

                    provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                        CameraSelector.DEFAULT_BACK_CAMERA

                    else -> throw IllegalStateException(
                        "No camera is available."
                    )
                }

                val isFrontCamera =
                    cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA

                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                val analysis = ImageAnalysis.Builder()
                    .setOutputImageFormat(
                        ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888
                    )
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .build()

                imageAnalysis = analysis

                val helper = HandLandmarkHelper(
                    context.applicationContext
                )
                handHelper = helper

                val signClassifier = TfliteSignClassifier(
                    context.applicationContext
                )
                classifier = signClassifier

                val smoother = PredictionSmoother()

                val analyzer = CameraAnalyzer(
                    handHelper = helper,
                    classifier = signClassifier,
                    smoother = smoother,

                    onWordDetected = { word ->
                        mainExecutor.execute {
                            latestOnWordDetected(word)
                        }
                    },

                    onError = { message ->
                        mainExecutor.execute {
                            latestOnError(message)
                        }
                    },

                    onLandmarksDetected = { hands ->
                        mainExecutor.execute {
                            // Mirror x-coordinates for front camera.
                            val displayHands = if (isFrontCamera) {
                                hands.map { points ->
                                    points.map { (x, y) ->
                                        (1f - x) to y
                                    }
                                }
                            } else {
                                hands
                            }

                            latestOnLandmarksDetected(displayHands)
                        }
                    }
                )

                analysis.setAnalyzer(cameraExecutor, analyzer)

                provider.unbindAll()

                provider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    analysis
                )

            } catch (exception: Exception) {
                Log.e(
                    "SignSpeakCamera",
                    "Camera or ML initialization failed",
                    exception
                )

                latestOnError(
                    exception.localizedMessage
                        ?: "Unable to initialize camera or sign recognition."
                )
            }
        }, mainExecutor)

        onDispose {
            imageAnalysis?.clearAnalyzer()
            cameraProvider?.unbindAll()

            cameraExecutor.shutdown()

            handHelper?.close()
            classifier?.close()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}