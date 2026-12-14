package com.example.lottiedemo.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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

private const val VALID_URL =
    "https://raw.githubusercontent.com/airbnb/lottie-android/master/sample-compose/src/main/res/raw/heart.json"

/** Primeri virov, ki prikažejo uspešno nalaganje in različne izjeme. */
private enum class Source(val label: String, val spec: () -> LottieCompositionSpec) {
    Url("URL (spodaj)", { LottieCompositionSpec.Url("") }), // dejanski URL se vstavi ob izbiri
    MissingUrl("404", { LottieCompositionSpec.Url("https://raw.githubusercontent.com/airbnb/lottie-android/master/ne_obstaja.json") }),
    NotJson("HTML namesto JSON", { LottieCompositionSpec.Url("https://example.com/") }),
    BrokenRaw("Pokvarjen JSON", { LottieCompositionSpec.RawRes(R.raw.broken) }),
    MissingAsset("Manjka asset", { LottieCompositionSpec.Asset("ne_obstaja.json") }),
}

/**
 * Nalaganje z omrežja in obravnava izjem: med nalaganjem prikažemo indikator,
 * ob napaki pa rezervno vsebino z opisom izjeme (namesto sesutja aplikacije).
 */
@Composable
fun ErrorsScreen() {
    var url by remember { mutableStateOf(VALID_URL) }
    var loadedUrl by remember { mutableStateOf(VALID_URL) }
    var source by remember { mutableStateOf(Source.Url) }
    var attempt by remember { mutableIntStateOf(0) }

    val spec = if (source == Source.Url) LottieCompositionSpec.Url(loadedUrl) else source.spec()

    ScreenColumn {
        SectionTitle("Vir animacije")
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Source.entries.chunked(3).forEach { row ->
                androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { s ->
                        FilterChip(
                            selected = source == s,
                            onClick = { source = s; attempt++ },
                            label = { Text(s.label) },
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("URL do Lottie JSON") },
            singleLine = true,
            enabled = source == Source.Url,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { loadedUrl = url; attempt++ }) { Text("Naloži") }
        Hint("Poskusi tudi z izklopljenim internetom (letalski način) ali z neveljavnim URL-jem, npr. \"abc\".")

        // key() ob vsakem novem poskusu na novo sproži nalaganje.
        key(spec, attempt) {
            AnimationWithStates(spec)
        }
    }
}

@Composable
private fun AnimationWithStates(spec: LottieCompositionSpec) {
    var retries by remember { mutableIntStateOf(0) }
    val result = rememberLottieComposition(
        spec = spec,
        // Ob napaki poskusi še največ dvakrat (npr. pri slabi povezavi).
        onRetry = { failCount, _ ->
            retries = failCount
            failCount <= 2
        },
    )
    val progress by animateLottieCompositionAsState(result.value, iterations = LottieConstants.IterateForever)

    Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
        when {
            result.isLoading -> CircularProgressIndicator()
            result.isSuccess -> LottieAnimation(result.value, { progress }, Modifier.size(220.dp))
            result.isFailure -> Text("⚠ Animacije ni bilo mogoče naložiti")
        }
    }
    if (retries > 0) Text("Ponovni poskusi: $retries")
    result.error?.let { ErrorCard(it) }
    if (result.isSuccess) CompositionInfo(result.value)
}
