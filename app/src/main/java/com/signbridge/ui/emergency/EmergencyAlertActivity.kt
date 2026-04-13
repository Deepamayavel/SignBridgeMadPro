package com.signbridge.ui.emergency

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.signbridge.databinding.ActivityEmergencyAlertBinding
import java.util.Locale

class EmergencyAlertActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityEmergencyAlertBinding
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmergencyAlertBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize TTS
        tts = TextToSpeech(this, this)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSpeak.setOnClickListener {
            val message = binding.etMessage.text.toString()
            if (message.isNotEmpty()) {
                speak(message)
            } else {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnStop.setOnClickListener {
            tts?.stop()
        }

        // Quick Alert Cards
        binding.cardHelp.setOnClickListener {
            speak("I need help!")
        }

        binding.cardMedical.setOnClickListener {
            speak("Medical Emergency")
        }

        binding.cardFire.setOnClickListener {
            speak("Fire!")
        }

        binding.cardPolice.setOnClickListener {
            speak("Police")
        }
    }

    private fun speak(text: String) {
        val pitch = binding.seekbarPitch.progress / 5.0f
        val speed = binding.seekbarSpeed.progress / 5.0f

        tts?.setPitch(if (pitch < 0.1f) 0.1f else pitch)
        tts?.setSpeechRate(if (speed < 0.1f) 0.1f else speed)
        
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Language not supported", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "TTS Initialization failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        if (tts != null) {
            tts?.stop()
            tts?.shutdown()
        }
        super.onDestroy()
    }
}
