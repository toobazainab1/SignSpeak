package com.signspeak.app.ml

import kotlin.math.sqrt

/**
 * Turns a list of raw frames into the 30 x 262 input the model was trained on.
 * This MUST stay identical to the Python preprocessing used for training:
 *  1. sample exactly 30 frames evenly across the window
 *  2. per hand: landmarks relative to the wrist, divided by the wrist->middle-finger-base
 *     distance (landmark 9), plus wrist x,y and a "present" flag  -> 66 numbers
 *  3. the hand visible in more of the 30 frames goes into slot 1 (dominant), the other
 *     into slot 2                                                   -> 132 numbers
 *  4. add frame-to-frame velocity of both slots (x5)               -> 262 numbers
 */
object SignFeatureBuilder {
    const val N_FRAMES = 30
    const val HAND_FEATS = 66          // 63 relative coords + wrist x, y + present flag
    const val FEATURES = 262           // 132 + 65 + 65
    private const val LANDMARKS = 21
    private const val POSE_FEATS = 65  // hand feats without the present flag

    /** Returns a flat array of N_FRAMES * FEATURES floats (frame by frame). */
    fun build(frames: List<RawFrame>): FloatArray {
        require(frames.isNotEmpty()) { "need at least one frame" }
        val n = frames.size

        // 1. evenly sample 30 frames (same as round(linspace(0, n-1, 30)) in Python)
        val picked = Array(N_FRAMES) { i ->
            val idx = if (n == 1) 0 else Math.rint(i * (n - 1) / (N_FRAMES - 1.0)).toInt()
            frames[idx]
        }

        // 3. which hand is dominant? (present in more of the sampled frames; ties -> right)
        var nLeft = 0
        var nRight = 0
        for (f in picked) {
            if (f.left != null) nLeft++
            if (f.right != null) nRight++
        }
        val rightDominant = nRight >= nLeft
        val dom = Array(N_FRAMES) { if (rightDominant) picked[it].right else picked[it].left }
        val other = Array(N_FRAMES) { if (rightDominant) picked[it].left else picked[it].right }

        // 2. per-hand features
        val domF = handFeatures(dom)
        val otherF = handFeatures(other)

        // 4. assemble 262 numbers per frame
        val out = FloatArray(N_FRAMES * FEATURES)
        for (t in 0 until N_FRAMES) {
            val base = t * FEATURES
            for (k in 0 until HAND_FEATS) {
                out[base + k] = domF[t][k]
                out[base + HAND_FEATS + k] = otherF[t][k]
            }
            if (t > 0) {
                val domBoth = domF[t][POSE_FEATS] * domF[t - 1][POSE_FEATS]
                val otherBoth = otherF[t][POSE_FEATS] * otherF[t - 1][POSE_FEATS]
                for (k in 0 until POSE_FEATS) {
                    out[base + 132 + k] = (domF[t][k] - domF[t - 1][k]) * domBoth * 5f
                    out[base + 132 + POSE_FEATS + k] = (otherF[t][k] - otherF[t - 1][k]) * otherBoth * 5f
                }
            }
        }
        return out
    }

    private fun handFeatures(hands: Array<FloatArray?>): Array<FloatArray> =
        Array(N_FRAMES) { t ->
            val f = FloatArray(HAND_FEATS)          // all zeros = hand not visible
            val h = hands[t]
            if (h != null && h.size == LANDMARKS * 3) {
                val wx = h[0]
                val wy = h[1]
                val wz = h[2]
                val dx = h[9 * 3] - wx
                val dy = h[9 * 3 + 1] - wy
                var scale = sqrt(dx * dx + dy * dy)
                if (scale <= 1e-6f) scale = 1f
                for (i in 0 until LANDMARKS) {
                    f[i * 3] = (h[i * 3] - wx) / scale
                    f[i * 3 + 1] = (h[i * 3 + 1] - wy) / scale
                    f[i * 3 + 2] = (h[i * 3 + 2] - wz) / scale
                }
                f[63] = wx
                f[64] = wy
                f[65] = 1f
            }
            f
        }
}
