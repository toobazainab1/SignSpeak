package com.signspeak.app.ml

/**
 * Turns the noisy stream of predictions into clean words for the sentence builder.
 * A word is accepted only when:
 *  - its confidence is at least [minConfidence],
 *  - the same word was predicted [votesNeeded] times in a row,
 *  - at least [cooldownMs] passed since the last accepted word, and
 *  - the sign was released first (no prediction, or a different word) if it is the same word again.
 */
class PredictionSmoother(
    private val votesNeeded: Int = 4,
    private val minConfidence: Float = 0.6f,
    private val cooldownMs: Long = 1500L
) {
    private var candidate: String? = null
    private var streak = 0
    private var blocked: String? = null     // word just accepted; ignored until released
    private var lastAcceptedMs = 0L

    /** Returns the word to append to the sentence, or null if not confident yet. */
    fun update(prediction: SignPrediction?, nowMs: Long): String? {
        if (prediction == null || prediction.confidence < minConfidence) {
            candidate = null
            streak = 0
            blocked = null
            return null
        }
        if (prediction.label == blocked) return null
        blocked = null

        if (prediction.label == candidate) streak++ else {
            candidate = prediction.label
            streak = 1
        }
        if (streak >= votesNeeded && nowMs - lastAcceptedMs >= cooldownMs) {
            lastAcceptedMs = nowMs
            blocked = prediction.label
            candidate = null
            streak = 0
            return prediction.label
        }
        return null
    }

    fun reset() {
        candidate = null
        streak = 0
        blocked = null
    }
}
