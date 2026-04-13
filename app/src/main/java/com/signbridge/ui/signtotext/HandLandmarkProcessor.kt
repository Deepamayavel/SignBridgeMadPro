package com.signbridge.ui.signtotext

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult

class HandLandmarkProcessor(
    private val context: Context,
    private val listener: LandmarkListener
) {
    interface LandmarkListener {
        fun onResults(result: HandLandmarkerResult, mpImage: MPImage)
        fun onError(error: String)
    }

    private var handLandmarker: HandLandmarker? = null

    init {
        setupHandLandmarker()
    }

    private fun setupHandLandmarker() {
        try {
            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build())
                .setMinHandDetectionConfidence(0.3f) // Lowered to catch hand faster
                .setMinTrackingConfidence(0.3f)
                .setNumHands(2) 
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setResultListener(this::returnLivestreamResult)
                .setErrorListener(this::returnLivestreamError)
                .build()

            handLandmarker = HandLandmarker.createFromOptions(context, options)
        } catch (e: Exception) {
            listener.onError("Landmarker init failed: ${e.message}")
        }
    }

    fun detectLiveStream(bitmap: Bitmap) {
        val frameTime = SystemClock.uptimeMillis()
        val mpImage = BitmapImageBuilder(bitmap).build()
        handLandmarker?.detectAsync(mpImage, frameTime)
    }

    private fun returnLivestreamResult(result: HandLandmarkerResult, mpImage: MPImage) {
        listener.onResults(result, mpImage)
    }

    private fun returnLivestreamError(error: RuntimeException) {
        listener.onError(error.message ?: "Unknown Error")
    }

    /**
     * Extracts and SCALES landmarks.
     * This makes the hand "larger" for the AI, helping it see finger shapes better.
     */
    fun extractBothHands(result: HandLandmarkerResult): Map<String, FloatArray> {
        val handMap = mutableMapOf<String, FloatArray>()
        
        result.landmarks()?.forEachIndexed { index, landmarks ->
            val handednessList = result.handedness()
            if (handednessList != null && index < handednessList.size) {
                val handedness = handednessList[index][0].categoryName()
                val raw = FloatArray(63)

                // 1. Find bounding box of the hand
                var minX = 1f; var maxX = 0f
                var minY = 1f; var maxY = 0f
                for (mark in landmarks) {
                    if (mark.x() < minX) minX = mark.x()
                    if (mark.x() > maxX) maxX = mark.x()
                    if (mark.y() < minY) minY = mark.y()
                    if (mark.y() > maxY) maxY = mark.y()
                }

                // 2. Normalize landmarks to fit in a [0, 1] relative box
                // This makes the AI see the "Shape" rather than the "Position"
                val width = (maxX - minX).coerceAtLeast(0.01f)
                val height = (maxY - minY).coerceAtLeast(0.01f)

                for (i in 0 until 21) {
                    val mark = landmarks[i]
                    raw[i * 3]     = (mark.x() - minX) / width
                    raw[i * 3 + 1] = (mark.y() - minY) / height
                    raw[i * 3 + 2] = mark.z() // Z usually remains raw
                }

                handMap[handedness] = raw
            }
        }
        
        return handMap
    }

    fun close() {
        handLandmarker?.close()
    }
}
