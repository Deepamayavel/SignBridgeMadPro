package com.signbridge.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.signbridge.R
import com.signbridge.databinding.ActivityProfileBinding
import com.signbridge.ui.auth.LoginActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setupUserData()
        setupListeners()
        setupBottomNav()
    }

    private fun setupUserData() {
        val user = auth.currentUser ?: return
        
        binding.tvName.text = user.displayName ?: "User"
        binding.tvEmail.text = user.email ?: ""

        // Calculate learned signs and streak from SharedPreferences for local consistency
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

        binding.tvSignsLearnedVal.text = totalLearned.toString()
        binding.tvStreakVal.text = streak.toString()

        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val name = doc.getString("name") ?: user.displayName ?: "User"
                    binding.tvName.text = name
                    
                    val photoUrl = doc.getString("photoUrl")
                    if (photoUrl != null) {
                        loadProfileImage(Uri.parse(photoUrl))
                    } else if (user.photoUrl != null) {
                        loadProfileImage(user.photoUrl)
                    }
                    
                    // Optional: sync if Firestore has higher values
                    val fsLearned = doc.getLong("signsLearned") ?: 0L
                    if (fsLearned > totalLearned) {
                        binding.tvSignsLearnedVal.text = fsLearned.toString()
                    }
                }
            }
    }

    private fun loadProfileImage(uri: Uri?) {
        if (uri == null) return
        Glide.with(this)
            .load(uri)
            .placeholder(R.drawable.ic_person)
            .circleCrop()
            .into(binding.ivProfilePic)
        
        binding.ivProfilePic.imageTintList = null
        binding.ivProfilePic.setPadding(0, 0, 0, 0)
    }

    private fun setupListeners() {
        binding.btnEditTop.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }
        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }
        
        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showLogoutDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Log Out")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Log Out") { _, _ ->
                auth.signOut()
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupBottomNav() {
        binding.bottomNav.selectedItemId = R.id.nav_profile
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    finish()
                    true
                }
                R.id.nav_dictionary -> {
                    startActivity(Intent(this, SignDictionaryActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> true
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        setupUserData()
    }
}
