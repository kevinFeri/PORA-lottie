package com.example.lottiedemo.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.lottiedemo.R
import java.util.Locale

/**
 * Osnovna uporaba: nalaganje iz res/raw, neskončno ponavljanje,
 * predvajanje/pavza, hitrost in ročno nastavljanje napredka.
 */
@Composable
fun BasicsScreen() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loader))

    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1f) }
    var manualMode by remember { mutableStateOf(false) }
    var manualProgress by remember { mutableFloatStateOf(0f) }

    val animatedProgress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = isPlaying && !manualMode,
        speed = speed,
        iterations = LottieConstants.IterateForever,
        restartOnPlay = false, // po pavzi nadaljuj, kjer smo ostali
    )
    val progress = if (manualMode) manualProgress else animatedProgress

    ScreenColumn {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(220.dp),
        )
        Text(String.format(Locale.ROOT, "Napredek: %.2f", progress))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Button(onClick = { isPlaying = !isPlaying }, enabled = !manualMode) {
                Text(if (isPlaying) "Pavza" else "Predvajaj")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ročno ")
                Switch(
                    checked = manualMode,
                    onCheckedChange = {
                        manualMode = it
                        manualProgress = animatedProgress
                    },
                )
            }
        }

        SectionTitle(String.format(Locale.ROOT, "Hitrost: %.2fx", speed))
        Slider(
            value = speed,
            onValueChange = { speed = it },
            valueRange = 0.25f..3f,
            enabled = !manualMode,
        )

        SectionTitle("Ročni napredek")
        Slider(
            value = manualProgress,
            onValueChange = { manualProgress = it },
            enabled = manualMode,
        )
        Hint("V ročnem načinu animacijo poganja drsnik (npr. vezava na scroll ali gesto).")

        SectionTitle("Podatki o kompoziciji")
        CompositionInfo(composition)
    }
}
