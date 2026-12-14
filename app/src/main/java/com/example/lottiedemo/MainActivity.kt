package com.example.lottiedemo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.lottiedemo.screens.BasicsScreen
import com.example.lottiedemo.screens.DynamicPropertiesScreen
import com.example.lottiedemo.screens.ErrorsScreen
import com.example.lottiedemo.screens.MarkersScreen
import com.example.lottiedemo.ui.theme.LottieDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LottieDemoTheme {
                LottieDemoApp()
            }
        }
    }
}

private val tabs = listOf("Osnove", "Markerji", "Barve", "Napake")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LottieDemoApp() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Lottie Android demo") },
                actions = {
                    // Odpre isti primer, narejen s klasičnim XML layoutom.
                    TextButton(onClick = { context.startActivity(Intent(context, XmlDemoActivity::class.java)) }) {
                        Text("XML različica")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                    )
                }
            }
            when (selectedTab) {
                0 -> BasicsScreen()
                1 -> MarkersScreen()
                2 -> DynamicPropertiesScreen()
                3 -> ErrorsScreen()
            }
        }
    }
}
