package com.signspeak.app.ml

/** One camera frame: the left and right hand landmarks (63 floats each) or null if not visible. */
class RawFrame(
    val left: FloatArray?,
    val right: FloatArray?,
    val timestampMs: Long
)
