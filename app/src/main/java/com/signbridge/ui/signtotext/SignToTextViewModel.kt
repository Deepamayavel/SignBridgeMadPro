package com.signbridge.ui.signtotext

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SignToTextViewModel : ViewModel() {

    private val _detectedSign = MutableLiveData<String>()
    val detectedSign: LiveData<String> = _detectedSign

    private val _confidence = MutableLiveData<Int>()
    val confidence: LiveData<Int> = _confidence

    private val _transcript = MutableLiveData<String>()
    val transcript: LiveData<String> = _transcript

    private val fullTranscript = StringBuilder()
    private var lastSign       = ""
    private var lastUpdate     = 0L

    // Translation Map for MediaPipe gestures
    private val gestureMap = mapOf(
        "Thumb_Up"    to "YES",
        "Thumb_Down"  to "NO",
        "Open_Palm"   to "HELLO",
        "Victory"     to "PEACE",
        "ILoveYou"    to "I LOVE YOU",
        "Pointing_Up" to "LOOK",
        "Closed_Fist" to "MAKE"
    )

    fun onSignDetected(gestureName: String, score: Float) {
        val confidenceInt = (score * 100).toInt()
        _confidence.postValue(confidenceInt)
        
        // Translate the technical name to a friendly word
        val friendlySign = gestureMap[gestureName] ?: gestureName
        
        if (score > 0.60f) {
            _detectedSign.postValue(friendlySign)
            
            // Add to transcript if it's a new sign and stable
            val now = System.currentTimeMillis()
            if (friendlySign != lastSign && (now - lastUpdate > 1500)) {
                if (fullTranscript.isNotEmpty()) fullTranscript.append(" ")
                fullTranscript.append(friendlySign)
                _transcript.postValue(fullTranscript.toString())
                lastSign = friendlySign
                lastUpdate = now
            }
        } else {
            _detectedSign.postValue("—")
        }
    }

    fun clearTranscript() {
        fullTranscript.setLength(0)
        _transcript.value = ""
        lastSign = ""
        lastUpdate = 0L
    }
}
