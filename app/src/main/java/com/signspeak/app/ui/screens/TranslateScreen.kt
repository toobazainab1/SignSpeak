package com.signspeak.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TranslateScreen() {

    var translatedText by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "SignSpeak Translator",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Camera preview placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Text("Camera Preview")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Translated Sentence",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = translatedText.ifEmpty {
                "Your signs will appear here..."
            },
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = {
                translatedText = ""
            }) {
                Text("Clear")
            }

            Button(onClick = {
                if (translatedText.isNotEmpty()) {
                    translatedText = translatedText.dropLastWhile {
                        it == ' '
                    }.substringBeforeLast(" ", translatedText)
                }
            }) {
                Text("Delete Last")
            }
        }
    }
}
