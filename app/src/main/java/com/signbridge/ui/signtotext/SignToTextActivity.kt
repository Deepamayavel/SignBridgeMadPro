package com.signbridge.ui.signtotext

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult
import com.signbridge.databinding.ActivitySignToTextBinding
import java.util.Locale

class SignToTextActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivitySignToTextBinding
    private val viewModel: SignToTextViewModel by viewModels()

    private lateinit var cameraHelper: CameraHelper
    private lateinit var gestureProcessor: GestureProcessor
    private var tts: TextToSpeech? = null

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
        private const val TAG = "SignToTextActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignToTextBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)

        setupGestureProcessor()
        setupCamera()
        setupUI()
        observeViewModel()

        if (hasCameraPermission()) {
            cameraHelper.startCamera()
        } else {
            requestCameraPermission()
        }
    }

    private fun setupGestureProcessor() {
        gestureProcessor = GestureProcessor(
            context = this,
            listener = object : GestureProcessor.GestureListener {
                override fun onResults(result: GestureRecognizerResult) {
                    val gesture = result.gestures().firstOrNull()?.firstOrNull()
                    if (gesture != null) {
                        // MediaPipe default gestures: Thumb_Up, Thumb_Down, Victory, etc.
                        // If using a custom ASL model, these would be 'No', 'Yes', etc.
                        viewModel.onSignDetected(gesture.categoryName(), gesture.score())
                    } else {
                        runOnUiThread {
                            binding.tvTrackingStatus.text = "Searching for Hand..."
                            binding.tvTrackingStatus.setTextColor(Color.parseColor("#FFA500"))
                            binding.tvDetectedSign.text = "—"
                        }
                    }
                }

                override fun onError(error: String) {
                    Log.e(TAG, "MediaPipe Error: $error")
                }
            }
        )
    }

    private fun setupCamera() {
        cameraHelper = CameraHelper(
            context = this,
            previewView = binding.cameraPreview,
            lifecycleOwner = this,
            onFrameAnalyzed = { bitmap -> gestureProcessor.detectLiveStream(bitmap) }
        )
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnSwitchCamera.setOnClickListener { cameraHelper.switchCamera() }
        binding.btnClear.setOnClickListener {
            viewModel.clearTranscript()
            binding.llTranscript.removeAllViews()
            binding.llTranscript.addView(TextView(this).apply {
                text = "..."
                setTextColor(Color.parseColor("#666666"))
                textSize = 16f
            })
        }
        binding.btnSpeak.setOnClickListener {
            val text = viewModel.transcript.value
            if (!text.isNullOrEmpty()) {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "SignToText_TTS")
            }
        }
    }

    private fun observeViewModel() {
        viewModel.detectedSign.observe(this) { sign ->
            binding.tvDetectedSign.text = sign
            binding.tvTrackingStatus.text = "Tracking Active"
            binding.tvTrackingStatus.setTextColor(Color.GREEN)
        }

        viewModel.confidence.observe(this) { confidence ->
            binding.tvConfidence.text = "$confidence%"
            binding.confidenceBar.progress = confidence
            binding.tvConfidence.setTextColor(if (confidence >= 70) Color.GREEN else Color.RED)
        }

        viewModel.transcript.observe(this) { text ->
            val transcriptTv = binding.llTranscript.getChildAt(0) as? TextView
            if (transcriptTv != null) {
                transcriptTv.text = text?.replace(" ", " · ") ?: "..."
                transcriptTv.setTextColor(Color.WHITE)
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts?.language = Locale.US
    }

    private fun hasCameraPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    private fun requestCameraPermission() =
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_CODE)

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            cameraHelper.startCamera()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraHelper.stop()
        gestureProcessor.close()
        tts?.shutdown()
    }
}
