package com.signbridge.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.signbridge.R
import com.signbridge.databinding.ActivityHomeBinding
import com.signbridge.ui.auth.LoginActivity
import com.signbridge.ui.emergency.EmergencyAlertActivity
import com.signbridge.ui.learning.LearningActivity
import com.signbridge.ui.signtotext.SignToTextActivity
import com.signbridge.ui.texttosign.TextToSignActivity

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        loadUserData()
        setupModuleCards()
        setupBottomNav()
        setupAvatar()
    }

    private fun loadUserData() {
        val user = auth.currentUser ?: return
        val uid = user.uid
        
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: user.displayName ?: "User"
                val firstName = name.split(" ").firstOrNull() ?: name
                binding.tvGreeting.text = "Hello, $firstName "

                updateStreakAndProgress()
            }
    }

    private fun updateStreakAndProgress() {
        val sharedPref = getSharedPreferences("SignBridgeProgress", Context.MODE_PRIVATE)
        val starterCompleted = sharedPref.getBoolean("COMPLETED_Starter", false)
        val basicCompleted = sharedPref.getBoolean("COMPLETED_Basic", false)
        val intermediateCompleted = sharedPref.getBoolean("COMPLETED_Intermediate", false)

        var totalLearned = 0
        var streak = 0
        if (starterCompleted) {
            totalLearned += 6
            streak += 2
        }
        if (basicCompleted) {
            totalLearned += 6
            streak += 2
        }
        if (intermediateCompleted) {
            totalLearned += 8
            streak += 3
        }

        val progressPct = (totalLearned.toFloat() / 20 * 100).toInt()
        
        binding.tvStreakVal.text = "$streak Day Streak!"
        binding.tvProgressPct.text = "$progressPct%"
        
        // Also update Firestore to keep them in sync
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).update(
            "signsLearned", totalLearned.toLong(),
            "streak", streak.toLong(),
            "accuracy", 100L // Example
        )
    }

    private fun setupModuleCards() {
        binding.cardTextToSign.setOnClickListener {
            startActivity(Intent(this, TextToSignActivity::class.java))
        }
        binding.cardSignToText.setOnClickListener {
            startActivity(Intent(this, SignToTextActivity::class.java))
        }
        binding.cardEmergency.setOnClickListener {
            startActivity(Intent(this, EmergencyAlertActivity::class.java))
        }
        binding.cardLearn.setOnClickListener {
            startActivity(Intent(this, LearningActivity::class.java))
        }
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_dictionary -> {
                    startActivity(Intent(this, SignDictionaryActivity::class.java))
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun setupAvatar() {
        binding.avatar.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }
}
