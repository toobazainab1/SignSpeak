package com.signspeak.app.ml

data class SignPrediction(
    val label: String,      // one of the 15 words in labels.txt, e.g. "hello"
    val confidence: Float   // 0.0 to 1.0
)

/**
 * Contract between the Translate screen (Tayyaba) and the ML model (Tooba).
 *
 * Usage, for every camera frame after MediaPipe Hand Landmarker has run:
 *   classifier.addFrame(left, right, System.currentTimeMillis())
 * and every ~200 ms:
 *   val prediction = classifier.predict()
 *
 * left / right = 21 landmarks x (x, y, z) = 63 floats, exactly as MediaPipe returns
 * them (normalized coordinates, no pixel conversion, no flipping).
 * Pass null for a hand that is not visible in this frame.
 */
interface SignClassifier {
    fun addFrame(left: FloatArray?, right: FloatArray?, timestampMs: Long)
    fun predict(): SignPrediction?
    fun reset()
    fun close() {}
}
