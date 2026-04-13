package com.signbridge.ui.signtotext

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class TFLiteModelHelper(context: Context) {

    private var interpreter: Interpreter? = null
    private val labels = listOf(
        "after", "airplane", "alligator", "allison", "alphabet", "ambulance", "animal", "ankle", "any", "apple", "arm", "aunt", "awake", "back", "backyard", "bad", "balloon", "bath", "bead", "bean", "bear", "beard", "bed", "bedtime", "bee", "behind", "bell", "beside", "best", "better", "bib", "big", "bird", "birthday", "black", "blow", "blue", "boat", "book", "boots", "borrow", "bottle", "bounce", "bowl", "boy", "brother", "brush", "bunny", "bus", "buy", "bye", "callonphone", "camera", "can", "candy", "car", "carrot", "cat", "cereal", "chair", "cheek", "child", "chin", "chocolate", "clean", "close", "closet", "cloud", "clown", "coat", "cold", "color", "computer", "cookie", "corn", "cow", "crayon", "cry", "cup", "cut", "daddy", "dance", "dark", "day", "deaf", "deer", "dirty", "dog", "doll", "donkey", "door", "down", "draw", "drink", "drop", "dry", "duck", "ear", "eat", "elephant", "empty", "every", "eye", "face", "fall", "family", "fast", "feet", "find", "fine", "finish", "fireman", "first", "fish", "flag", "flower", "food", "for", "frenchfries", "frog", "garbage", "garden", "get", "girl", "give", "glass", "glasses", "go", "grandma", "grandpa", "grass", "green", "gum", "hair", "happy", "hat", "hate", "have", "head", "helicopter", "hello", "help", "hide", "high", "home", "horse", "hot", "hungry", "icecream", "if", "into", "jacket", "jar", "jeans", "juice", "jump", "kiss", "kitty", "knee", "lamp", "later", "laugh", "leaf", "learn", "lemon", "light", "lion", "lip", "listen", "little", "look", "loud", "love", "mad", "make", "man", "maybe", "milk", "mirror", "mom", "moon", "morning", "mouse", "mouth", "nap", "napkin", "night", "no", "nose", "not", "now", "nuts", "old", "on", "open", "orange", "outside", "owie", "owl", "pajamas", "pan", "paper", "parent", "park", "peanut", "pen", "pencil", "penny", "person", "pig", "pillow", "pizza", "please", "police", "pool", "potty", "pretend", "pretty", "puppy", "puzzle", "quiet", "radio", "rain", "read", "red", "refrigerator", "ride", "rock", "room", "sad", "same", "say", "scissors", "see", "shhh", "shirt", "shoe", "shower", "sick", "sleep", "sleepy", "smile", "snack", "snow", "socks", "soft", "soup", "spoon", "stairs", "stay", "sticky", "store", "story", "stroller", "stuck", "sun", "table", "talk", "taste", "thankyou", "that", "there", "think", "thirsty", "tiger", "time", "tomorrow", "tongue", "tooth", "toothbrush", "touch", "toy", "tree", "truck", "tv", "uncle", "under", "up", "vacuum", "wait", "wake", "walk", "wash", "watch", "water", "we", "wet", "where", "white", "who", "why", "will", "window", "wolf", "yellow", "yes", "yesterday", "yourself", "zipper"
    )
    
    private var inputBuffer: ByteBuffer? = null
    private var outputArray: Array<FloatArray>? = null
    private var isProcessing = false

    private val LEFT_HAND_OFFSET  = 468
    private val RIGHT_HAND_OFFSET = 522

    init {
        try {
            val model = loadModelFile(context, "sign_language_model.tflite")
            val options = Interpreter.Options().apply {
                setNumThreads(4)
                setUseXNNPACK(true)
            }
            interpreter = Interpreter(model, options)

            val inShape = interpreter?.getInputTensor(0)?.shape() ?: intArrayOf(1, 543, 3)
            val outputSize = interpreter?.getOutputTensor(0)?.shape()?.lastOrNull() ?: 250
            
            inputBuffer = ByteBuffer.allocateDirect(inShape.fold(1) { a, b -> a * b } * 4).apply {
                order(ByteOrder.nativeOrder())
            }
            outputArray = Array(1) { FloatArray(outputSize) }

        } catch (e: Exception) {
            Log.e("TFLite", "Init error: ${e.message}")
        }
    }

    private fun loadModelFile(context: Context, modelPath: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(modelPath)
        val inputStream    = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel    = inputStream.channel
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)
    }

    fun classify(hands: Map<String, FloatArray>): Pair<String, Float>? {
        if (isProcessing) return null
        
        val interp = interpreter ?: return Pair("Offline", 0f)
        val buffer = inputBuffer ?: return Pair("Error", 0f)
        val out    = outputArray ?: return Pair("Error", 0f)

        return try {
            isProcessing = true
            buffer.rewind()
            
            // 1. Zero-fill
            while (buffer.hasRemaining()) buffer.putFloat(0f)

            // 2. Logic to handle "No" better: 
            // Most models are trained on Right-hand data. If we see a hand (Left or Right),
            // we will feed it into the slot the model expects for that specific gesture.
            
            val rightHand = hands["Right"]
            val leftHand  = hands["Left"]

            if (rightHand != null) {
                buffer.rewind()
                buffer.position(RIGHT_HAND_OFFSET * 3 * 4)
                for (v in rightHand) buffer.putFloat(v)
            } 
            
            if (leftHand != null) {
                // For Left handers, we "flip" the X coordinates to make it look like a Right hand 
                // because most signs like "No" are symmetrical but the model is one-sided.
                val flippedLeft = FloatArray(63)
                for (i in 0 until 21) {
                    flippedLeft[i * 3]     = 1.0f - leftHand[i * 3] // Flip X
                    flippedLeft[i * 3 + 1] = leftHand[i * 3 + 1]
                    flippedLeft[i * 3 + 2] = leftHand[i * 3 + 2]
                }
                
                // Also feed it into the RIGHT hand slot as a "Right Hand" attempt
                buffer.rewind()
                buffer.position(RIGHT_HAND_OFFSET * 3 * 4)
                for (v in flippedLeft) buffer.putFloat(v)
                
                // And put it in its actual Left slot
                buffer.rewind()
                buffer.position(LEFT_HAND_OFFSET * 3 * 4)
                for (v in leftHand) buffer.putFloat(v)
            }
            
            buffer.rewind()
            interp.run(buffer, out)

            var maxIdx = 0
            var maxVal = -1f
            for (i in 0 until out[0].size) {
                if (out[0][i] > maxVal) {
                    maxVal = out[0][i]
                    maxIdx = i
                }
            }

            isProcessing = false
            Pair(labels.getOrElse(maxIdx) { "Unknown" }, maxVal)

        } catch (e: Exception) {
            isProcessing = false
            Log.e("TFLite", "Inference error: ${e.message}")
            Pair("Error", 0f)
        }
    }

    fun close() {
        interpreter?.close()
    }
}
