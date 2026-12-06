package com.signspeak.app.ml

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignFeatureBuilderParityTest {

    private fun readLines(): List<String> {
        val stream = javaClass.classLoader!!.getResourceAsStream("parity_samples.txt")
            ?: error("parity_samples.txt not found in app/src/test/resources")
        return stream.bufferedReader().readLines().filter { it.isNotBlank() }
    }

    private fun parse(line: String): FloatArray =
        line.trim().split(" ").map { it.toFloat() }.toFloatArray()

    @Test
    fun kotlinFeaturesMatchPythonFeatures() {
        val lines = readLines()
        assertTrue("expected pairs of lines", lines.size >= 2 && lines.size % 2 == 0)

        var worst = 0f
        for (s in 0 until lines.size / 2) {
            val raw = parse(lines[2 * s])
            val expected = parse(lines[2 * s + 1])
            assertEquals(30 * 2 * 21 * 3, raw.size)
            assertEquals(30 * 262, expected.size)

            val frames = (0 until 30).map { t ->
                fun hand(h: Int): FloatArray? {
                    val start = (t * 2 + h) * 63
                    val slice = raw.copyOfRange(start, start + 63)
                    return if (slice.any { it != 0f }) slice else null
                }
                RawFrame(left = hand(0), right = hand(1), timestampMs = t * 33L)
            }

            val actual = SignFeatureBuilder.build(frames)
            assertEquals(expected.size, actual.size)
            for (k in expected.indices) {
                val diff = kotlin.math.abs(expected[k] - actual[k])
                if (diff > worst) worst = diff
            }
        }
        assertTrue("largest difference between Python and Kotlin features: $worst", worst < 1e-3f)
    }
}
