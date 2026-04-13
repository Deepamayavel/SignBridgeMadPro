package com.signbridge.ui.texttosign

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.bumptech.glide.Glide
import com.signbridge.R
import com.signbridge.databinding.ActivityTextToSignBinding

class TextToSignActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTextToSignBinding

    // Map each letter/digit to a description label (GIF/image resource name)
    // Map entries should match your drawable resource names: sign_a, sign_b, etc.
    private val signMap: Map<Char, String> = buildMap {
        ('A'..'Z').forEach { put(it, "sign_${it.lowercaseChar()}") }
        ('0'..'9').forEach { put(it, "sign_$it") }
        put(' ', "sign_space")
    }

    private val handler = Handler(Looper.getMainLooper())
    private var animationRunnable: Runnable? = null
    private var currentIndex = 0
    private var signCards = mutableListOf<CardView>()

    // Speed in ms per sign (maps 0-4 seekbar to ms)
    private val speedValues = listOf(1500L, 1100L, 800L, 500L, 300L)
    private var currentSpeed = 800L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTextToSignBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBack()
        setupSpeedControl()
        setupButtons()
    }

    private fun setupBack() {
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun setupSpeedControl() {
        val labels = listOf("Very Slow", "Slow", "Normal", "Fast", "Instant")
        binding.tvSpeedVal.text = "Normal"

        binding.seekbarSpeed.setOnSeekBarChangeListener(object :
            android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                currentSpeed = speedValues[progress]
                binding.tvSpeedVal.text = labels[progress]
            }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
        })
    }

    private fun setupButtons() {
        binding.btnConvert.setOnClickListener {
            val text = binding.etTextInput.text.toString().uppercase().trim()
            if (text.isEmpty()) {
                binding.tilInput.error = "Please enter some text"
                return@setOnClickListener
            }
            binding.tilInput.error = null
            stopAnimation()
            
            // Show result containers
            binding.cardPreview.visibility = View.VISIBLE
            binding.tvSequenceLabel.visibility = View.VISIBLE
            binding.signDisplayCard.visibility = View.VISIBLE
            binding.cardControls.visibility = View.VISIBLE
            
            renderSigns(text)
        }

        binding.btnPlay.setOnClickListener {
            if (signCards.isEmpty()) {
                Toast.makeText(this, "Translate text first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (animationRunnable != null) {
                stopAnimation()
            } else {
                startAnimation()
            }
        }
    }

    private fun renderSigns(text: String) {
        binding.llSignsContainer.removeAllViews()
        signCards.clear()

        text.forEach { char ->
            val card = buildSignCard(char)
            binding.llSignsContainer.addView(card)
            signCards.add(card)
        }
        
        // Initial state: show first sign in preview
        if (text.isNotEmpty()) {
            updatePreview(text[0])
            highlightCard(0)
        }
    }

    private fun buildSignCard(char: Char): CardView {
        val dp = resources.displayMetrics.density
        val cardSize = (60 * dp).toInt()
        val imgSize = (40 * dp).toInt()

        val card = CardView(this).apply {
            radius = 8 * dp
            cardElevation = 2 * dp
            setCardBackgroundColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(cardSize, cardSize).apply {
                marginEnd = (8 * dp).toInt()
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val img = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(imgSize, imgSize)
            val resId = getSignResource(char)
            if (resId != 0) setImageResource(resId) else setBackgroundColor(0xFFF0F4FF.toInt())
        }

        val label = TextView(this).apply {
            text = char.toString()
            textSize = 10f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }

        layout.addView(img)
        layout.addView(label)
        card.addView(layout)
        
        return card
    }

    private fun getSignResource(char: Char): Int {
        val resName = signMap[char] ?: "sign_unknown"
        return resources.getIdentifier(resName, "drawable", packageName)
    }

    private fun updatePreview(char: Char) {
        binding.tvPreviewChar.text = char.toString()
        val resId = getSignResource(char)
        
        // Use Glide for smooth loading and potential GIF support
        if (resId != 0) {
            Glide.with(this)
                .load(resId)
                .placeholder(R.drawable.ic_hand_logo)
                .into(binding.ivMainSign)
        } else {
            binding.ivMainSign.setImageResource(R.drawable.ic_hand_logo)
        }

        // Pulse animation for the preview
        val scaleX = ObjectAnimator.ofFloat(binding.cardPreview, View.SCALE_X, 1f, 1.05f, 1f)
        val scaleY = ObjectAnimator.ofFloat(binding.cardPreview, View.SCALE_Y, 1f, 1.05f, 1f)
        AnimatorSet().apply {
            playTogether(scaleX, scaleY)
            duration = 300
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun startAnimation() {
        currentIndex = 0
        binding.btnPlay.text = "⏹  Stop Animation"
        runAnimationCycle()
    }

    private fun runAnimationCycle() {
        if (currentIndex >= signCards.size) {
            stopAnimation()
            return
        }

        val text = binding.etTextInput.text.toString().uppercase()
        updatePreview(text[currentIndex])
        highlightCard(currentIndex)
        
        // Scroll to keep active sign visible
        // Use the id from XML via ViewBinding
        binding.hsvSigns.smoothScrollTo(signCards[currentIndex].left - 50, 0)

        animationRunnable = Runnable {
            currentIndex++
            runAnimationCycle()
        }
        handler.postDelayed(animationRunnable!!, currentSpeed)
    }

    private fun highlightCard(index: Int) {
        signCards.forEachIndexed { i, card ->
            if (i == index) {
                card.setCardBackgroundColor(0xFFD0DFFE.toInt())
                card.scaleX = 1.1f
                card.scaleY = 1.1f
            } else {
                card.setCardBackgroundColor(Color.WHITE)
                card.scaleX = 1.0f
                card.scaleY = 1.0f
            }
        }
    }

    private fun stopAnimation() {
        animationRunnable?.let { handler.removeCallbacks(it) }
        animationRunnable = null
        currentIndex = 0
        binding.btnPlay.text = "▶  Play Animation"
        // Reset all cards
        signCards.forEach { 
            it.setCardBackgroundColor(Color.WHITE)
            it.scaleX = 1.0f
            it.scaleY = 1.0f
        }
    }

    override fun onDestroy() {
        stopAnimation()
        super.onDestroy()
    }
}
