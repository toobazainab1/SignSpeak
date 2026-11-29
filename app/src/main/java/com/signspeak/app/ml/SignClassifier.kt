package com.signspeak.app.ml

data class SignPrediction(
    val label: String,      // must match Sign.label in SignCatalog
    val confidence: Float   // 0.0 to 1.0
)

/**
 * Contract between the camera screen (Tayyaba) and the ML model (Tooba).
 * landmarks = 21 hand points x (x, y, z) = 63 floats, normalized (MediaPipe output).
 * Returns null when nothing is recognized.
 */
interface SignClassifier {
    fun classify(landmarks: FloatArray): SignPrediction?
}
