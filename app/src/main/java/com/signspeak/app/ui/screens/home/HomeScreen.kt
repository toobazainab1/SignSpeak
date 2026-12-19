package com.signspeak.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.signspeak.app.data.model.SignCatalog
import com.signspeak.app.ui.components.AppLogo
import com.signspeak.app.ui.components.FeatureCard
import com.signspeak.app.ui.theme.Navy900
import com.signspeak.app.ui.theme.Spacing
import com.signspeak.app.ui.theme.Teal500

@Composable
fun HomeScreen(
    onTranslate: () -> Unit,
    onLearn: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onHelp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.lg, vertical = Spacing.md)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppLogo(size = 44.dp)
            Spacer(Modifier.width(Spacing.md))
            Column {
                Text("SignSpeak", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Text(
                    "Sign language, made audible",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(Spacing.lg))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(Brush.linearGradient(listOf(Navy900, Teal500)))
                .padding(Spacing.lg)
        ) {
            Text("Translate signs", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            Spacer(Modifier.height(Spacing.xs))
            Text(
                "Point your camera at a hand sign and see it as text, then hear it spoken.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(Spacing.md))
            Button(
                onClick = onTranslate,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy900),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Start translating", style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(Modifier.height(Spacing.lg))
        Text("Explore", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(Spacing.sm))

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            FeatureCard(
                title = "Learn Signs",
                subtitle = "${SignCatalog.signs.size} signs to practise",
                onClick = onLearn,
                modifier = Modifier.weight(1f)
            )
            FeatureCard(
                title = "History",
                subtitle = "Your past translations",
                onClick = onHistory,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(Spacing.md))

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            FeatureCard(
                title = "Settings",
                subtitle = "Voice and appearance",
                onClick = onSettings,
                modifier = Modifier.weight(1f)
            )
            FeatureCard(
                title = "Help & tips",
                subtitle = "Get better results",
                onClick = onHelp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
