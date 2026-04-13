package com.signbridge.ui.signtotext

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizer
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizerResult

class GestureProcessor(
    private val context: Context,
    private val listener: GestureListener
) {
    interface GestureListener {
        fun onResults(result: GestureRecognizerResult)
        fun onError(error: String)
    }

    private var gestureRecognizer: GestureRecognizer? = null

    init {
        setupGestureRecognizer()
    }

    private fun setupGestureRecognizer() {
        try {
            // Note: You need gesture_recognizer.task in your assets folder
            // You can download it from MediaPipe documentation
            val baseOptionsBuilder = BaseOptions.builder()
                .setModelAssetPath("gesture_recognizer.task")

            val optionsBuilder = GestureRecognizer.GestureRecognizerOptions.builder()
                .setBaseOptions(baseOptionsBuilder.build())
                .setMinHandDetectionConfidence(0.5f)
                .setMinTrackingConfidence(0.5f)
                .setMinHandPresenceConfidence(0.5f)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setResultListener(this::returnLivestreamResult)
                .setErrorListener(this::returnLivestreamError)

            gestureRecognizer = GestureRecognizer.createFromOptions(context, optionsBuilder.build())
        } catch (e: Exception) {
            listener.onError("Gesture Recognizer init failed: ${e.message}")
        }
    }

    fun detectLiveStream(bitmap: Bitmap) {
        val frameTime = SystemClock.uptimeMillis()
        val mpImage = BitmapImageBuilder(bitmap).build()
        gestureRecognizer?.recognizeAsync(mpImage, frameTime)
    }

    private fun returnLivestreamResult(result: GestureRecognizerResult, mpImage: MPImage) {
        listener.onResults(result)
    }

    private fun returnLivestreamError(error: RuntimeException) {
        listener.onError(error.message ?: "Unknown Error")
    }

    fun close() {
        gestureRecognizer?.close()
    }
}
