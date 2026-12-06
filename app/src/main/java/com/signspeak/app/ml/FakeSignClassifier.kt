package com.signspeak.app.ml

/**
 * Temporary classifier for building and testing the Translate screen without the model.
 * It ignores the frames and cycles through the words. Replace it with TfliteSignClassifier.
 */
class FakeSignClassifier(
    private val words: List<String> = listOf("hello", "thankyou", "please", "yes", "no", "bye")
) : SignClassifier {
    private var calls = 0

    override fun addFrame(left: FloatArray?, right: FloatArray?, timestampMs: Long) {}

    override fun predict(): SignPrediction? {
        if (words.isEmpty()) return null
        return SignPrediction(words[(calls++ / 10) % words.size], 0.9f)
    }

    override fun reset() {
        calls = 0
    }
}
