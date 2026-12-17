package com.signspeak.app.ui.screens

import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.signspeak.app.ml.HandLandmarkHelper
import com.signspeak.app.ml.PredictionSmoother
import com.signspeak.app.ml.SignClassifier

class CameraAnalyzer(
    private val handHelper: HandLandmarkHelper,
    private val classifier: SignClassifier,
    private val smoother: PredictionSmoother,
    private val onWordDetected: (String) -> Unit,
    private val onError: (String) -> Unit = {},
    private val onLandmarksDetected:
        (List<List<Pair<Float, Float>>>) -> Unit = {}
) : ImageAnalysis.Analyzer {

    private var lastPredictionTime = 0L

    override fun analyze(imageProxy: ImageProxy) {
        var originalBitmap: Bitmap? = null
        var rotatedBitmap: Bitmap? = null

        try {
            originalBitmap = imageProxyToBitmap(imageProxy)

            val rotation = imageProxy.imageInfo.rotationDegrees

            val bitmap = if (rotation != 0) {
                val matrix = Matrix().apply {
                    postRotate(rotation.toFloat())
                }

                Bitmap.createBitmap(
                    originalBitmap,
                    0,
                    0,
                    originalBitmap.width,
                    originalBitmap.height,
                    matrix,
                    true
                ).also {
                    rotatedBitmap = it
                }
            } else {
                originalBitmap
            }

            val timestamp = SystemClock.uptimeMillis()

            // Detect hands using MediaPipe.
            val result = handHelper.detect(bitmap, timestamp)

            var left: FloatArray? = null
            var right: FloatArray? = null

            // Store normalized x and y coordinates for drawing.
            val detectedHands = mutableListOf<List<Pair<Float, Float>>>()

            for (i in result.landmarks().indices) {

                val landmarks = result.landmarks()[i]
                val coordinates = FloatArray(63)

                val drawingPoints = mutableListOf<Pair<Float, Float>>()

                for (j in landmarks.indices) {
                    val x = landmarks[j].x()
                    val y = landmarks[j].y()
                    val z = landmarks[j].z()

                    coordinates[j * 3] = x
                    coordinates[j * 3 + 1] = y
                    coordinates[j * 3 + 2] = z

                    drawingPoints.add(x to y)
                }

                detectedHands.add(drawingPoints)

                val handedness = result.handedness()
                    .getOrNull(i)
                    ?.firstOrNull()
                    ?.categoryName()
                    ?.lowercase()

                if (handedness == "left") {
                    left = coordinates
                } else if (handedness == "right") {
                    right = coordinates
                }
            }

            // Send landmarks to the UI.
            onLandmarksDetected(detectedHands)

            // Send coordinates to the existing classifier.
            classifier.addFrame(left, right, timestamp)

            // Predict approximately every 200 milliseconds.
            if (timestamp - lastPredictionTime >= 200L) {
                lastPredictionTime = timestamp

                val prediction = classifier.predict()

                val acceptedWord = smoother.update(
                    prediction,
                    timestamp
                )

                if (acceptedWord != null) {
                    onWordDetected(acceptedWord)
                }
            }

        } catch (exception: Exception) {
            Log.e(
                "SignSpeakAnalyzer",
                "Frame processing failed",
                exception
            )

            onError(
                exception.localizedMessage
                    ?: "Frame processing failed"
            )

        } finally {
            if (
                rotatedBitmap != null &&
                rotatedBitmap !== originalBitmap
            ) {
                rotatedBitmap?.recycle()
            }

            originalBitmap?.recycle()
            imageProxy.close()
        }
    }

    // Converts CameraX RGBA image data into Bitmap.
    private fun imageProxyToBitmap(
        imageProxy: ImageProxy
    ): Bitmap {

        require(
            imageProxy.format == android.graphics.ImageFormat.YUV_420_888 ||
                    imageProxy.format == android.graphics.PixelFormat.RGBA_8888
        ) {
            "Unsupported camera image format: ${imageProxy.format}"
        }

        require(
            imageProxy.format == android.graphics.PixelFormat.RGBA_8888
        ) {
            "Set ImageAnalysis output format to RGBA_8888."
        }

        val plane = imageProxy.planes[0]
        val buffer = plane.buffer.duplicate()

        val width = imageProxy.width
        val height = imageProxy.height
        val rowStride = plane.rowStride
        val pixelStride = plane.pixelStride

        val pixels = IntArray(width * height)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val index = y * rowStride + x * pixelStride

                val r = buffer.get(index).toInt() and 0xFF
                val g = buffer.get(index + 1).toInt() and 0xFF
                val b = buffer.get(index + 2).toInt() and 0xFF
                val a = buffer.get(index + 3).toInt() and 0xFF

                pixels[y * width + x] =
                    android.graphics.Color.argb(a, r, g, b)
            }
        }

        return Bitmap.createBitmap(
            pixels,
            width,
            height,
            Bitmap.Config.ARGB_8888
        )
    }
}
