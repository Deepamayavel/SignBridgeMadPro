package com.signbridge.ui

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.signbridge.R
import com.signbridge.databinding.ActivityEditProfileBinding

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            // Use Glide to load picked image - it's safer than setImageURI
            Glide.with(this)
                .load(it)
                .circleCrop()
                .into(binding.ivEditProfilePic)
            
            binding.ivEditProfilePic.imageTintList = null 
            binding.ivEditProfilePic.setPadding(0, 0, 0, 0)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        loadCurrentData()
        setupListeners()
    }

    private fun loadCurrentData() {
        val user = auth.currentUser ?: return
        binding.etName.setText(user.displayName)
        binding.etEmail.setText(user.email)
        
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    binding.etPhone.setText(doc.getString("phone") ?: "")
                    
                    // Try to load photoUrl from Firestore if it exists
                    val firestorePhotoUrl = doc.getString("photoUrl")
                    if (firestorePhotoUrl != null) {
                        loadProfileImage(Uri.parse(firestorePhotoUrl))
                    } else if (user.photoUrl != null) {
                        loadProfileImage(user.photoUrl)
                    }
                }
            }
    }

    private fun loadProfileImage(uri: Uri?) {
        if (uri == null) return
        
        Glide.with(this)
            .load(uri)
            .placeholder(R.drawable.ic_person)
            .error(R.drawable.ic_person)
            .circleCrop()
            .into(binding.ivEditProfilePic)
            
        binding.ivEditProfilePic.imageTintList = null
        binding.ivEditProfilePic.setPadding(0, 0, 0, 0)
    }

    private fun setupListeners() {
        binding.btnCancel.setOnClickListener { finish() }
        binding.btnSave.setOnClickListener { saveProfile() }
        binding.btnPickImage.setOnClickListener { pickImage() }
        binding.tvChangePhoto.setOnClickListener { pickImage() }
    }

    private fun pickImage() {
        pickImageLauncher.launch("image/*")
    }

    private fun saveProfile() {
        val user = auth.currentUser ?: return
        val newName = binding.etName.text.toString().trim()
        val newPhone = binding.etPhone.text.toString().trim()

        if (newName.isEmpty()) {
            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)

        val profileUpdatesBuilder = UserProfileChangeRequest.Builder()
            .setDisplayName(newName)
            
        selectedImageUri?.let {
            profileUpdatesBuilder.setPhotoUri(it)
        }

        user.updateProfile(profileUpdatesBuilder.build())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val updates = hashMapOf<String, Any>(
                        "name" to newName,
                        "phone" to newPhone
                    )
                    
                    selectedImageUri?.let {
                        updates["photoUrl"] = it.toString()
                    }
                    
                    db.collection("users").document(user.uid).update(updates)
                        .addOnSuccessListener {
                            setLoading(false)
                            Toast.makeText(this, "Profile saved successfully", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        .addOnFailureListener { e ->
                            setLoading(false)
                            Toast.makeText(this, "Firestore save failed: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    setLoading(false)
                    Toast.makeText(this, "Auth update failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnSave.isEnabled = !loading
        binding.btnSave.text = if (loading) "Saving..." else "Save"
    }
}
