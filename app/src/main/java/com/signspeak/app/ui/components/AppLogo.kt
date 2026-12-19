package com.signspeak.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.signspeak.app.ui.theme.Navy700
import com.signspeak.app.ui.theme.Teal500

/** The SignSpeak mark: a dot sending out three signal arcs, on a teal to navy tile. */
@Composable
fun AppLogo(size: Dp = 96.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Brush.linearGradient(listOf(Teal500, Navy700))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val unit = this.size.minDimension
            val center = Offset(unit * 0.34f, unit * 0.66f)
            val stroke = Stroke(width = unit * 0.07f, cap = StrokeCap.Round)
            drawCircle(Color.White, radius = unit * 0.065f, center = center)
            for (i in 1..3) {
                val r = unit * 0.15f * i
                drawArc(
                    color = Color.White.copy(alpha = 1f - 0.22f * (i - 1)),
                    startAngle = -80f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2, r * 2),
                    style = stroke
                )
            }
        }
    }
}
