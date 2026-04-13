package com.signbridge.ui.learning

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.signbridge.databinding.ActivityQuizResultsBinding

class QuizResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizResultsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val correct = intent.getIntExtra("CORRECT_ANSWERS", 0)
        val total = intent.getIntExtra("TOTAL_QUESTIONS", 6)
        val levelName = intent.getStringExtra("EXTRA_LEVEL_NAME") ?: "Starter"
        val accuracy = (correct.toFloat() / total * 100).toInt()

        binding.tvScorePct.text = "$accuracy%"
        binding.pbScore.progress = accuracy
        binding.tvCorrectAnswers.text = correct.toString()
        binding.tvTotalQuestions.text = "$correct / $total"
        binding.tvWrongAnswers.text = (total - correct).toString()
        binding.tvAccuracy.text = "$accuracy%"

        // Save progress if passed
        if (accuracy >= 80) {
            val sharedPref = getSharedPreferences("SignBridgeProgress", Context.MODE_PRIVATE)
            val wasAlreadyCompleted = sharedPref.getBoolean("COMPLETED_$levelName", false)
            
            if (!wasAlreadyCompleted) {
                with(sharedPref.edit()) {
                    putBoolean("COMPLETED_$levelName", true)
                    apply()
                }
                updateFirestoreStats(levelName)
            }
            
            if (levelName == "Intermediate") {
                Toast.makeText(this, "Completed all the levels wow!", Toast.LENGTH_LONG).show()
                binding.tvResultMsg.text = "All Levels Complete!"
            }
        }

        setupListeners()
    }

    private fun updateFirestoreStats(levelName: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(user.uid)

        val signsToAdd = when (levelName) {
            "Starter" -> 6L
            "Basic" -> 6L
            "Intermediate" -> 8L
            else -> 0L
        }

        val updates = hashMapOf<String, Any>(
            "signsLearned" to FieldValue.increment(signsToAdd),
            "lastCompletedLevel" to levelName,
            "streak" to FieldValue.increment(1) // Simple increment for now
        )

        userRef.update(updates)
            .addOnFailureListener {
                // If document doesn't exist, create it (though it should exist after registration)
                userRef.set(updates) 
            }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        
        binding.btnRetry.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnAchievement.setOnClickListener {
            val intent = Intent(this, CertificateActivity::class.java)
            startActivity(intent)
        }
    }
}
