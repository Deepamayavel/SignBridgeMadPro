package com.signbridge.ui.learning

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.signbridge.R
import com.signbridge.databinding.ActivityLessonBinding

class LessonActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLessonBinding
    private var currentSignIndex = 0
    private var signs = listOf<SignData>()
    private var levelName = "Starter"
    
    private val starterSigns = listOf(
        SignData("Father", "Touch your forehead with your fingers open.", R.drawable.sign_father),
        SignData("Mother", "Touch your chin with your fingers open.", R.drawable.sign_mother),
        SignData("Brother", "Touch your forehead then bring your hands together.", R.drawable.sign_brother),
        SignData("Sister", "Touch your jaw then bring your hands together.", R.drawable.sign_sister),
        SignData("Grandfather", "Double bounce Father sign forward.", R.drawable.sign_grandfather),
        SignData("Grandmother", "Double bounce Mother sign forward.", R.drawable.sign_grandmother)
    )

    private val basicSigns = listOf(
        SignData("Hello", "Move your hand from your forehead out.", R.drawable.sign_hello),
        SignData("Goodbye", "Wave your hand side to side.", R.drawable.sign_goodbye),
        SignData("Thank You", "Move your flat hand from your chin forward.", R.drawable.sign_thankyou),
        SignData("Please", "Rub your chest in a circular motion.", R.drawable.sign_please),
        SignData("Yes", "Make a fist and nod it up and down.", R.drawable.sign_yes),
        SignData("No", "Tap your index and middle finger against your thumb.", R.drawable.sign_no)
    )

    private val intermediateSigns = listOf(
        SignData("Eat", "Bring your fingers together and touch your mouth.", R.drawable.sign_eat),
        SignData("Milk", "Open and close your fist as if milking a cow.", R.drawable.sign_milk),
        SignData("Drink", "C-hand shape brought to the mouth as if drinking from a cup.", R.drawable.sign_drink),
        SignData("More", "Bring your fingertips together and tap them against each other.", R.drawable.sign_more),
        SignData("All Done", "Wave both hands in front of you with palms facing out.", R.drawable.sign_alldone),
        SignData("Water", "Make a 'W' with your fingers and touch your chin.", R.drawable.sign_water),
        SignData("Bath", "Rub your fists against your chest in an upward motion.", R.drawable.sign_bath),
        SignData("Sleep", "Move your open hand down your face while closing your eyes.", R.drawable.sign_sleep)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLessonBinding.inflate(layoutInflater)
        setContentView(binding.root)

        levelName = intent.getStringExtra("EXTRA_LEVEL_NAME") ?: "Starter"
        val levelSubtitle = intent.getStringExtra("EXTRA_LEVEL_SUBTITLE") ?: "Level 1"
        binding.tvLessonTitle.text = "• $levelSubtitle"

        signs = when (levelName) {
            "Basic" -> basicSigns
            "Intermediate" -> intermediateSigns
            else -> starterSigns
        }
        
        setupListeners()
        updateSignContent()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        
        binding.btnNext.setOnClickListener {
            if (currentSignIndex < signs.size - 1) {
                currentSignIndex++
                updateSignContent()
            } else {
                val intent = Intent(this, QuizActivity::class.java).apply {
                    putExtra("EXTRA_LEVEL_NAME", levelName)
                }
                startActivity(intent)
                finish()
            }
        }

        binding.btnPrev.setOnClickListener {
            if (currentSignIndex > 0) {
                currentSignIndex--
                updateSignContent()
            }
        }

        binding.btnDone.setOnClickListener {
            finish()
        }
    }

    private fun updateSignContent() {
        if (signs.isEmpty()) return
        val sign = signs[currentSignIndex]
        binding.tvProgressCount.text = "Sign ${currentSignIndex + 1} / ${signs.size}"
        binding.progressLesson.progress = ((currentSignIndex + 1).toFloat() / signs.size * 100).toInt()
        
        binding.tvSignName.text = sign.name
        binding.tvSignDesc.text = sign.description
        binding.ivSignGif.setImageResource(sign.imageResId)
    }

    data class SignData(val name: String, val description: String, val imageResId: Int)
}
