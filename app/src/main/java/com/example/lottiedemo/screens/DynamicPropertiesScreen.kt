package com.example.lottiedemo.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.example.lottiedemo.R

private val palette = listOf(
    Color(0xFF3D5AF1),
    Color(0xFFFF6B35),
    Color(0xFF2EB86B),
    Color(0xFFE63946),
    Color(0xFF9B5DE5),
    Color(0xFF222222),
)

/**
 * Dinamične lastnosti: spreminjanje barv in prosojnosti slojev med izvajanjem,
 * brez urejanja JSON datoteke. Sloje naslovimo s KeyPath (ime sloja + "**").
 */
@Composable
fun DynamicPropertiesScreen() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loader))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

    var enabled by remember { mutableStateOf(true) }
    var ringColor by remember { mutableStateOf(palette[3]) }
    var dotColor by remember { mutableStateOf(palette[4]) }
    var dotOpacity by remember { mutableFloatStateOf(100f) }

    val dynamicProperties = rememberLottieDynamicProperties(
        // "Obroc" in "Pika" sta imeni slojev v loader.json; "**" pomeni vse pod tem slojem.
        rememberLottieDynamicProperty(LottieProperty.STROKE_COLOR, ringColor.toArgb(), "Obroc", "**"),
        rememberLottieDynamicProperty(LottieProperty.COLOR, dotColor.toArgb(), "Pika", "**"),
        rememberLottieDynamicProperty(LottieProperty.TRANSFORM_OPACITY, dotOpacity.toInt(), "Pika"),
    )

    ScreenColumn {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            dynamicProperties = if (enabled) dynamicProperties else null,
            modifier = Modifier.size(220.dp),
        )

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Dinamične lastnosti vklopljene", Modifier.weight(1f))
            Switch(checked = enabled, onCheckedChange = { enabled = it })
        }

        SectionTitle("Barva obroča (STROKE_COLOR)")
        ColorPicker(selected = ringColor, onSelect = { ringColor = it })

        SectionTitle("Barva pike (COLOR)")
        ColorPicker(selected = dotColor, onSelect = { dotColor = it })

        SectionTitle("Prosojnost pike (TRANSFORM_OPACITY): ${dotOpacity.toInt()} %")
        Slider(value = dotOpacity, onValueChange = { dotOpacity = it }, valueRange = 0f..100f)

        Hint("Uporabno za prilagajanje animacij temi aplikacije (svetla/temna) ali barvam blagovne znamke.")
    }
}

@Composable
private fun ColorPicker(selected: Color, onSelect: (Color) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        palette.forEach { color ->
            val borderColor = if (color == selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
            androidx.compose.foundation.layout.Box(
                Modifier
                    .size(40.dp)
                    .border(3.dp, borderColor, CircleShape)
                    .background(color, CircleShape)
                    .clickable { onSelect(color) },
            )
        }
    }
}
