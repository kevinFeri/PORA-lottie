package com.example.lottiedemo.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.lottiedemo.R
import kotlinx.coroutines.launch

/**
 * Predvajanje delov animacije z markerji in clipSpec, sproženo z uporabnikovo akcijo
 * (npr. potrditev uspešne akcije v aplikaciji).
 */
@Composable
fun MarkersScreen() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.success))
    val animatable = rememberLottieAnimatable()
    val scope = rememberCoroutineScope()
    var lastAction by remember { mutableStateOf("—") }

    fun play(label: String, clipSpec: LottieClipSpec?, speed: Float = 1f) {
        lastAction = label
        scope.launch {
            // animate() prekine morebitno prejšnjo animacijo in začne novo.
            animatable.animate(composition, clipSpec = clipSpec, speed = speed, initialProgress = if (speed < 0) 1f else 0f)
        }
    }

    // Ob prvem nalaganju animacijo predvajamo enkrat v celoti.
    LaunchedEffect(composition) {
        if (composition != null) animatable.animate(composition)
    }

    ScreenColumn {
        LottieAnimation(
            composition = composition,
            progress = { animatable.progress },
            modifier = Modifier
                .size(220.dp)
                .clickable { play("klik na animacijo (cela)", null) },
        )
        Text("Zadnja akcija: $lastAction")
        Hint("Klikni animacijo ali gumb spodaj. Animacija se predvaja enkrat in obstane na zadnji sličici.")

        SectionTitle("Markerji (definirani v JSON)")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { play("marker \"pojav\"", LottieClipSpec.Marker("pojav")) }) {
                Text("pojav")
            }
            OutlinedButton(onClick = { play("marker \"kljukica\"", LottieClipSpec.Marker("kljukica")) }) {
                Text("kljukica")
            }
        }

        SectionTitle("Ostali clipSpec načini")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { play("sličice 0–38", LottieClipSpec.Frame(0, 38)) }) {
                Text("Frame 0–38")
            }
            OutlinedButton(onClick = { play("napredek 0.4–1.0", LottieClipSpec.Progress(0.4f, 1f)) }) {
                Text("Progress 0.4–1")
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { play("vzvratno", null, speed = -1f) }) {
                Text("Vzvratno")
            }
            OutlinedButton(onClick = { play("počasi (0.3x)", null, speed = 0.3f) }) {
                Text("Počasi")
            }
        }

        SectionTitle("Podatki o kompoziciji")
        CompositionInfo(composition)
    }
}
