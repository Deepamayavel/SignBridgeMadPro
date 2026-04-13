package com.signbridge.ui.learning

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.signbridge.R
import com.signbridge.databinding.ActivityLearningBinding

class LearningActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLearningBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLearningBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBack()
        setupLevelCards()
        updateLevelStatuses()
    }

    override fun onResume() {
        super.onResume()
        updateLevelStatuses()
    }

    private fun setupBack() {
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun updateLevelStatuses() {
        val sharedPref = getSharedPreferences("SignBridgeProgress", Context.MODE_PRIVATE)
        
        val starterCompleted = sharedPref.getBoolean("COMPLETED_Starter", false)
        val basicCompleted = sharedPref.getBoolean("COMPLETED_Basic", false)

        // Starter status
        if (starterCompleted) {
            binding.tvStatusStarter.text = "Done"
            binding.tvStatusStarter.setTextColor(Color.parseColor("#1B8A4E"))
            binding.tvStatusStarter.setBackgroundResource(R.drawable.bg_chip_info)
            binding.tvStatusStarter.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        } else {
            binding.tvStatusStarter.text = "Active"
            binding.tvStatusStarter.setTextColor(Color.WHITE)
            binding.tvStatusStarter.setBackgroundResource(R.drawable.bg_chip_info)
            binding.tvStatusStarter.backgroundTintList = null
        }

        // Basic status
        if (basicCompleted) {
            binding.tvStatusBasic.text = "Done"
            binding.tvStatusBasic.setTextColor(Color.parseColor("#D4770A"))
            binding.tvStatusBasic.setBackgroundResource(R.drawable.bg_chip_info)
            binding.tvStatusBasic.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        } else if (starterCompleted) {
            binding.tvStatusBasic.text = "Active"
            binding.tvStatusBasic.setTextColor(Color.WHITE)
            binding.tvStatusBasic.setBackgroundResource(R.drawable.bg_chip_info)
            binding.tvStatusBasic.backgroundTintList = null
        } else {
            binding.tvStatusBasic.text = "Locked"
            binding.tvStatusBasic.setTextColor(Color.parseColor("#D4770A"))
            binding.tvStatusBasic.setBackgroundResource(R.drawable.bg_chip_info)
            binding.tvStatusBasic.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        }

        // Intermediate status
        if (basicCompleted) {
            binding.ivStatusIntermediate.setImageResource(R.drawable.ic_arrow_back) // Or any 'open' icon
            binding.ivStatusIntermediate.rotation = 180f
            binding.ivStatusIntermediate.alpha = 1.0f
        } else {
            binding.ivStatusIntermediate.setImageResource(R.drawable.ic_lock)
            binding.ivStatusIntermediate.rotation = 0f
            binding.ivStatusIntermediate.alpha = 0.6f
        }
    }

    private fun setupLevelCards() {
        binding.cardStarter.setOnClickListener {
            openLesson("Starter", "Beginner - Level 1")
        }
        
        binding.cardBasic.setOnClickListener {
            val sharedPref = getSharedPreferences("SignBridgeProgress", Context.MODE_PRIVATE)
            val starterCompleted = sharedPref.getBoolean("COMPLETED_Starter", false)
            
            if (starterCompleted) {
                openLesson("Basic", "Level 2 - in progress")
            } else {
                Toast.makeText(this, "Complete Starter level first!", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.cardIntermediate.setOnClickListener {
            val sharedPref = getSharedPreferences("SignBridgeProgress", Context.MODE_PRIVATE)
            val basicCompleted = sharedPref.getBoolean("COMPLETED_Basic", false)
            
            if (basicCompleted) {
                openLesson("Intermediate", "Level 3 - 24 signs")
            } else {
                Toast.makeText(this, "Level locked. Complete Basic first.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openLesson(levelName: String, levelSubtitle: String) {
        val intent = Intent(this, LessonActivity::class.java).apply {
            putExtra("EXTRA_LEVEL_NAME", levelName)
            putExtra("EXTRA_LEVEL_SUBTITLE", levelSubtitle)
        }
        startActivity(intent)
    }
}
