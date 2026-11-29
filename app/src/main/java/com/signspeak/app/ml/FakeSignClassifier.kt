package com.signspeak.app.ml

import com.signspeak.app.data.model.SignCatalog
import kotlin.text.get

/**
 * Temporary classifier so Tayyaba can build and test the Translate screen
 * before the real model is ready. It cycles through the supported signs.
 * Tooba replaces this with the real TFLite classifier later.
 */
class FakeSignClassifier : SignClassifier {
    private var counter = 0

    override fun classify(landmarks: FloatArray): SignPrediction? {
        val signs = SignCatalog.signs
        if (signs.isEmpty()) return null
        val sign = signs[(counter++ / 30) % signs.size] // changes every ~30 frames
        return SignPrediction(label = sign.label, confidence = 0.9f)
    }
}
