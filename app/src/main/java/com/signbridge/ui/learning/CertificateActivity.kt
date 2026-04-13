package com.signbridge.ui.learning

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.signbridge.databinding.ActivityCertificateBinding

class CertificateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCertificateBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCertificateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupData()
        setupListeners()
    }

    private fun setupData() {
        val user = FirebaseAuth.getInstance().currentUser
        binding.tvUserName.text = user?.displayName ?: "User"
        
        // In a real app, these values would come from the previous result
        binding.tvLevelName.text = "Basic Level • 6 Signs"
        binding.tvSignsCount.text = "6"
        binding.tvAccuracyVal.text = "89%"
        binding.tvDate.text = "Completed on March 15, 2024"
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        
        binding.btnShare.setOnClickListener {
            Toast.makeText(this, "Sharing certificate...", Toast.LENGTH_SHORT).show()
        }
    }
}
