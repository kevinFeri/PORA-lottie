package com.example.lottiedemo

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.model.KeyPath
import com.airbnb.lottie.value.LottieValueCallback
import com.example.lottiedemo.databinding.ActivityXmlDemoBinding
import java.util.Locale

private const val VALID_URL =
    "https://raw.githubusercontent.com/airbnb/lottie-android/master/sample-compose/src/main/res/raw/heart.json"
private const val MISSING_URL =
    "https://raw.githubusercontent.com/airbnb/lottie-android/master/ne_obstaja.json"

/**
 * Lottie s klasičnim View sistemom: LottieAnimationView v XML layoutu,
 * upravljanje pa iz kode prek view bindinga.
 */
class XmlDemoActivity : ComponentActivity() {

    private lateinit var binding: ActivityXmlDemoBinding
    private val ringColors = listOf(Color.parseColor("#3D5AF1"), Color.parseColor("#E63946"), Color.parseColor("#2EB86B"))
    private var colorIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityXmlDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Vsebina naj ne gre pod statusno in navigacijsko vrstico.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setupBasics()
        setupMarkers()
        setupRemote()
    }

    private fun setupBasics() = with(binding) {
        loader.addAnimatorUpdateListener {
            progressText.text = String.format(Locale.ROOT, "Napredek: %.2f", loader.progress)
        }

        playPause.setOnClickListener {
            if (loader.isAnimating) {
                loader.pauseAnimation()
                playPause.text = "Predvajaj"
            } else {
                loader.resumeAnimation() // nadaljuje, kjer se je ustavila
                playPause.text = "Pavza"
            }
        }

        speed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, value: Int, fromUser: Boolean) {
                loader.speed = value / 100f + 0.25f
                speedText.text = String.format(Locale.ROOT, "Hitrost: %.2fx", loader.speed)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })

        // Dinamična lastnost: barvo obroča spremenimo brez urejanja JSON-a.
        changeColor.setOnClickListener {
            colorIndex = (colorIndex + 1) % ringColors.size
            loader.addValueCallback(
                KeyPath("Obroc", "**"),
                LottieProperty.STROKE_COLOR,
                LottieValueCallback(ringColors[colorIndex]),
            )
        }
    }

    private fun setupMarkers() = with(binding) {
        playAll.setOnClickListener {
            success.setMinAndMaxProgress(0f, 1f)
            success.playAnimation()
        }
        // Imeni markerjev sta definirani v success.json.
        playAppear.setOnClickListener {
            success.setMinAndMaxFrame("pojav")
            success.playAnimation()
        }
        playCheck.setOnClickListener {
            success.setMinAndMaxFrame("kljukica")
            success.playAnimation()
        }
    }

    private fun setupRemote() = with(binding) {
        // Brez lastnega failure listenerja LottieAnimationView ob pokvarjeni datoteki
        // vrže IllegalStateException in aplikacija se sesuje. Zato napako ujamemo sami.
        remote.setFailureListener { error ->
            errorText.visibility = View.VISIBLE
            errorText.text = "${error::class.java.simpleName}: ${error.message}"
        }
        remote.addLottieOnCompositionLoadedListener {
            errorText.visibility = View.GONE
        }

        loadValid.setOnClickListener { load { remote.setAnimationFromUrl(VALID_URL) } }
        loadInvalid.setOnClickListener { load { remote.setAnimationFromUrl(MISSING_URL) } }
        loadBroken.setOnClickListener { load { remote.setAnimation(R.raw.broken) } }

        load { remote.setAnimationFromUrl(VALID_URL) }
    }

    private fun load(block: () -> Unit) {
        binding.errorText.visibility = View.GONE
        block()
        binding.remote.playAnimation()
    }
}
