package com.example.lottiedemo.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieComposition

/** Skupna postavitev zaslona: drsni stolpec z robovi. */
@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun Hint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Prikaže osnovne podatke o naloženi kompoziciji (animaciji). */
@Composable
fun CompositionInfo(composition: LottieComposition?) {
    if (composition == null) return
    val markers = composition.markers.joinToString { "${it.name} (${it.startFrame.toInt()}+${it.durationFrames.toInt()})" }
    Text(
        text = buildString {
            appendLine("Velikost: ${composition.bounds.width()} × ${composition.bounds.height()} px")
            appendLine("Trajanje: ${composition.duration.toInt()} ms, ${composition.frameRate.toInt()} fps")
            appendLine("Sličice: ${composition.startFrame.toInt()}–${composition.endFrame.toInt()}")
            appendLine("Sloji: ${composition.layers.joinToString { it.name }}")
            append("Markerji: ${markers.ifEmpty { "/" }}")
        },
        style = MaterialTheme.typography.bodySmall,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Kartica, ki prikaže ujeto izjemo. */
@Composable
fun ErrorCard(error: Throwable) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Napaka pri nalaganju animacije", style = MaterialTheme.typography.titleSmall)
            Text(error::class.java.name, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            Text(error.message ?: "(brez sporočila)", style = MaterialTheme.typography.bodySmall)
            error.cause?.let { cause ->
                Text("Vzrok: ${cause::class.java.simpleName}: ${cause.message}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
