package com.signspeak.app.ui.screens.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.signspeak.app.ui.components.PrimaryButton
import com.signspeak.app.ui.theme.Spacing
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private class OnboardingPage(val title: String, val body: String)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val pages = remember {
        listOf(
            OnboardingPage("Sign. We speak.", "Show a sign to your camera and SignSpeak turns it into text and speech."),
            OnboardingPage("Learn the signs", "Browse every sign the app understands and practise each one step by step."),
            OnboardingPage("Get the best results", "Use good light, a plain background, and keep your hand fully in view.")
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDone) { Text("Skip") }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                OnboardingArt(index)
                Spacer(Modifier.height(Spacing.xl))
                Text(
                    text = pages[index].title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = pages[index].body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = Spacing.md)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.lg),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pages.size) { i ->
                val selected = i == pagerState.currentPage
                val width = animateDpAsState(if (selected) 24.dp else 8.dp, label = "dot").value
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(width = width, height = 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }

        PrimaryButton(
            text = if (isLast) "Get started" else "Next",
            onClick = {
                if (isLast) onDone()
                else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }
        )
    }
}

@Composable
private fun OnboardingArt(index: Int) {
    val primary = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.primaryContainer

    Canvas(modifier = Modifier.size(220.dp)) {
        val unit = size.minDimension
        drawCircle(container, radius = unit / 2)
        when (index) {
            0 -> {
                for (i in 1..3) {
                    drawCircle(
                        color = primary.copy(alpha = 0.55f - 0.15f * i),
                        radius = unit * 0.12f * i,
                        style = Stroke(width = 6.dp.toPx())
                    )
                }
                drawCircle(primary, radius = unit * 0.06f)
            }
            1 -> {
                val cell = unit * 0.2f
                val gap = unit * 0.05f
                for (row in 0..1) {
                    for (col in 0..1) {
                        val x = center.x - cell - gap / 2 + col * (cell + gap)
                        val y = center.y - cell - gap / 2 + row * (cell + gap)
                        drawRoundRect(
                            color = primary.copy(alpha = if ((row + col) % 2 == 0) 1f else 0.45f),
                            topLeft = Offset(x, y),
                            size = Size(cell, cell),
                            cornerRadius = CornerRadius(cell * 0.25f)
                        )
                    }
                }
            }
            else -> {
                drawCircle(primary, radius = unit * 0.14f)
                for (k in 0 until 8) {
                    val angle = Math.toRadians(k * 45.0)
                    val inner = unit * 0.22f
                    val outer = unit * 0.32f
                    drawLine(
                        color = primary,
                        start = Offset(center.x + (inner * cos(angle)).toFloat(), center.y + (inner * sin(angle)).toFloat()),
                        end = Offset(center.x + (outer * cos(angle)).toFloat(), center.y + (outer * sin(angle)).toFloat()),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
