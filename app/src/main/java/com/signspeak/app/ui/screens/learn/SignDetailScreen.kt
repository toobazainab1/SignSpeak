package com.signspeak.app.ui.screens.learn

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.signspeak.app.data.model.SignCatalog
import com.signspeak.app.ui.components.PrimaryButton
import com.signspeak.app.ui.components.ScreenHeader
import com.signspeak.app.ui.theme.Navy900
import com.signspeak.app.ui.theme.Spacing
import com.signspeak.app.ui.theme.Teal500

@Composable
fun SignDetailScreen(signId: String, onBack: () -> Unit, onPractice: () -> Unit) {
    val sign = SignCatalog.byId(signId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = Spacing.lg)
    ) {
        ScreenHeader(title = sign?.label ?: "Sign", onBack = onBack)

        if (sign == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("This sign could not be found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Column
        }

        // Optional picture: add a drawable named sign_<id> (for example sign_hello.jpg) and it shows up here.
        val context = LocalContext.current
        val imageRes = remember(sign.id) {
            context.resources.getIdentifier("sign_${sign.id}", "drawable", context.packageName)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(Brush.linearGradient(listOf(Navy900, Teal500))),
                contentAlignment = Alignment.Center
            ) {
                if (imageRes != 0) {
                    Image(
                        painter = painterResource(imageRes),
                        contentDescription = sign.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(sign.label, style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Text(sign.category, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.75f))
                    }
                }
            }

            Spacer(Modifier.height(Spacing.lg))
            Text("How to sign it", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(Spacing.sm))

            sign.howTo.forEachIndexed { index, step ->
                Row(modifier = Modifier.padding(vertical = Spacing.xs), verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.width(Spacing.md))
                    Text(step, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                }
            }

            Spacer(Modifier.height(Spacing.md))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(Spacing.md)
            ) {
                Text("Tip", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(sign.tip, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }

            Spacer(Modifier.height(Spacing.md))
            Text(
                "Signs follow common American Sign Language (ASL) usage. Regional variations exist.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.md))
        }

        PrimaryButton(text = "Practise this sign", onClick = onPractice)
        Spacer(Modifier.height(Spacing.md))
    }
}
