package com.signspeak.app.ml

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Real classifier: keeps the last [windowMs] milliseconds of hand frames and runs
 * asl15_vel.tflite on them. Both numbers below are meant to be tuned on a real phone.
 */
class TfliteSignClassifier(
    context: Context,
    private val windowMs: Long = 2000L,       // how much recent video the model looks at
    private val minHandFrames: Int = 8        // below this many frames with a hand, answer null
) : SignClassifier {

    private val labels: List<String>
    private val interpreter: Interpreter
    private val buffer = ArrayDeque<RawFrame>()
    private val lock = Any()

    init {
        val modelBytes = context.assets.open(MODEL_FILE).use { it.readBytes() }
        val modelBuffer = ByteBuffer.allocateDirect(modelBytes.size).order(ByteOrder.nativeOrder())
        modelBuffer.put(modelBytes)
        modelBuffer.rewind()
        interpreter = Interpreter(modelBuffer)

        labels = context.assets.open(LABELS_FILE).bufferedReader().readLines().filter { it.isNotBlank() }

        val outCount = interpreter.getOutputTensor(0).shape().last()
        check(outCount == labels.size) { "Model has $outCount outputs but labels.txt has ${labels.size} words" }
    }

    override fun addFrame(left: FloatArray?, right: FloatArray?, timestampMs: Long) {
        synchronized(lock) {
            buffer.addLast(RawFrame(left, right, timestampMs))
            while (buffer.isNotEmpty() && timestampMs - buffer.first().timestampMs > windowMs) {
                buffer.removeFirst()
            }
        }
    }

    override fun predict(): SignPrediction? {
        val frames: List<RawFrame>
        synchronized(lock) { frames = buffer.toList() }
        if (frames.count { it.left != null || it.right != null } < minHandFrames) return null

        val flat = SignFeatureBuilder.build(frames)
        val input = arrayOf(Array(SignFeatureBuilder.N_FRAMES) { t ->
            flat.copyOfRange(t * SignFeatureBuilder.FEATURES, (t + 1) * SignFeatureBuilder.FEATURES)
        })
        val output = Array(1) { FloatArray(labels.size) }
        synchronized(interpreter) { interpreter.run(input, output) }

        val probs = output[0]
        var best = 0
        for (i in probs.indices) if (probs[i] > probs[best]) best = i
        return SignPrediction(labels[best], probs[best])
    }

    override fun reset() {
        synchronized(lock) { buffer.clear() }
    }

    override fun close() {
        interpreter.close()
    }

    companion object {
        private const val MODEL_FILE = "asl15_vel.tflite"
        private const val LABELS_FILE = "labels.txt"
    }
}
