package com.signbridge.ui.learning

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.signbridge.R
import com.signbridge.databinding.ActivityQuizBinding

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private var currentQuestionIndex = 0
    private var totalQuestions = 6
    private var correctAnswers = 0
    private var currentSigns = listOf<QuizData>()
    private var levelName = "Starter"

    private val starterSigns = listOf(
        QuizData("Father", R.drawable.sign_father),
        QuizData("Mother", R.drawable.sign_mother),
        QuizData("Brother", R.drawable.sign_brother),
        QuizData("Sister", R.drawable.sign_sister),
        QuizData("Grandfather", R.drawable.sign_grandfather),
        QuizData("Grandmother", R.drawable.sign_grandmother)
    )

    private val basicSigns = listOf(
        QuizData("Hello", R.drawable.sign_hello),
        QuizData("Goodbye", R.drawable.sign_goodbye),
        QuizData("Thank You", R.drawable.sign_thankyou),
        QuizData("Please", R.drawable.sign_please),
        QuizData("Yes", R.drawable.sign_yes),
        QuizData("No", R.drawable.sign_no)
    )

    private val intermediateSigns = listOf(
        QuizData("Eat", R.drawable.sign_eat),
        QuizData("Milk", R.drawable.sign_milk),
        QuizData("Drink", R.drawable.sign_drink),
        QuizData("More", R.drawable.sign_more),
        QuizData("All Done", R.drawable.sign_alldone),
        QuizData("Water", R.drawable.sign_water),
        QuizData("Bath", R.drawable.sign_bath),
        QuizData("Sleep", R.drawable.sign_sleep)
    )

    private var currentCorrectOption = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        levelName = intent.getStringExtra("EXTRA_LEVEL_NAME") ?: "Starter"
        currentSigns = when (levelName) {
            "Basic" -> basicSigns
            "Intermediate" -> intermediateSigns
            else -> starterSigns
        }
        totalQuestions = currentSigns.size

        setupListeners()
        updateQuestion()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnNextQuestion.setOnClickListener {
            if (currentQuestionIndex < totalQuestions - 1) {
                currentQuestionIndex++
                updateQuestion()
            } else {
                val intent = Intent(this, QuizResultsActivity::class.java).apply {
                    putExtra("CORRECT_ANSWERS", correctAnswers)
                    putExtra("TOTAL_QUESTIONS", totalQuestions)
                    putExtra("EXTRA_LEVEL_NAME", levelName)
                }
                startActivity(intent)
                finish()
            }
        }

        binding.optionA.setOnClickListener { checkAnswer("A") }
        binding.optionB.setOnClickListener { checkAnswer("B") }
        binding.optionC.setOnClickListener { checkAnswer("C") }
        binding.optionD.setOnClickListener { checkAnswer("D") }
    }

    private fun checkAnswer(selected: String) {
        if (selected == currentCorrectOption) {
            correctAnswers++
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Incorrect", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateQuestion() {
        binding.tvQuizProgress.text = "Q ${currentQuestionIndex + 1}/$totalQuestions"
        
        val correctData = currentSigns[currentQuestionIndex]
        binding.tvQuestionText.text = "Which sign represents ${correctData.name}?"
        
        binding.ivQuestionSign.setImageResource(R.drawable.ic_hand_logo)

        // Shuffle options
        val otherOptions = currentSigns.filter { it.name != correctData.name }.shuffled().take(3)
        val options = (otherOptions + correctData).shuffled()
        
        val optionViews = listOf(
            Pair(binding.ivOptionA, "A"),
            Pair(binding.ivOptionB, "B"),
            Pair(binding.ivOptionC, "C"),
            Pair(binding.ivOptionD, "D")
        )

        options.forEachIndexed { index, data ->
            if (index < optionViews.size) {
                optionViews[index].first.setImageResource(data.imageResId)
                if (data.name == correctData.name) {
                    currentCorrectOption = optionViews[index].second
                }
            }
        }
    }

    data class QuizData(val name: String, val imageResId: Int)
}
