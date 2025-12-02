package com.example.myapplicationlogin

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var profileImageView: ImageView
    private lateinit var nameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var ageTextView: TextView
    private lateinit var genderTextView: TextView
    private lateinit var logoutButton: Button
    private lateinit var backButton: Button
    private lateinit var editButton: Button
    private lateinit var saveNameButton: Button
    private lateinit var nameEditText: EditText
    private lateinit var ageEditText: EditText
    private lateinit var firestore: FirebaseFirestore
    private var isEditing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        firestore = Firebase.firestore
        profileImageView = findViewById(R.id.profileImageView)
        nameTextView = findViewById(R.id.nameTextView)
        emailTextView = findViewById(R.id.emailTextView)
        ageTextView = findViewById(R.id.ageTextView)
        genderTextView = findViewById(R.id.genderTextView)
        logoutButton = findViewById(R.id.logoutButton)
        backButton = findViewById(R.id.backButton)
        editButton = findViewById(R.id.editButton)
        saveNameButton = findViewById(R.id.saveNameButton)
        nameEditText = findViewById(R.id.nameEditText)
        ageEditText = findViewById(R.id.ageEditText)



        setViewMode()


        val user = auth.currentUser
        if (user != null) {
            emailTextView.text = user.email ?: "No Email"

            // Get the user's UID to fetch data from Firestore
            val uid = user.uid
            val userRef = firestore.collection("users").document(uid)

            userRef.get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val age = document.getString("age") ?: "No Age"
                        val gender = document.getString("gender") ?: "No Gender"
                        val profileImageUrl = document.getString("profileImageUrl")
                        val name = document.getString("name") ?: "No Name"

                        ageTextView.text = "Age: $age"
                        genderTextView.text = "Gender: $gender"
                        nameTextView.text = name // Set the name to the TextView
                        ageEditText.setText(age) // Set the name to the EditText
                        nameEditText.setText(name) // Set the name to the EditText


                        if (profileImageUrl != null) {
                            Glide.with(this)
                                .load(profileImageUrl)
                                .into(profileImageView)
                        } else {
                            profileImageView.setImageResource(R.drawable.icon_account)
                        }
                    } else {
                        Log.d("ProfileActivity", "No such document")
                        ageTextView.text = "Age: N/A"
                        genderTextView.text = "Gender: N/A"
                        nameTextView.text = "N/A"

                    }
                }
                .addOnFailureListener { exception ->
                    Log.d("ProfileActivity", "get failed with ", exception)
                    Toast.makeText(
                        this@ProfileActivity,
                        "Failed to load profile data: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    ageTextView.text = "Age: Error"
                    genderTextView.text = "Gender: Error"
                    nameTextView.text = "Error"
                }
        }


        logoutButton.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        backButton.setOnClickListener {
            finish() // Go back to the previous activity.  Adjust as needed.
        }
        editButton.setOnClickListener {
            if (!isEditing) {
                setEditMode()
            } else {
                setViewMode()
            }
        }
        saveNameButton.setOnClickListener {
            val newName = nameEditText.text.toString()
            val newAge = ageEditText.text.toString()
            if (newName.isNotBlank()) {
                user?.uid?.let { uid ->
                    val userRef = firestore.collection("users").document(uid)
                    userRef.update("name", newName, "age", newAge)
                        .addOnSuccessListener {
                            nameTextView.text = newName
                            ageTextView.text = "Age: $newAge"
                            Toast.makeText(
                                this@ProfileActivity,
                                "Data updated successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                            setViewMode()
                        }
                        .addOnFailureListener { exception ->
                            Toast.makeText(
                                this@ProfileActivity,
                                "Failed to update data: ${exception.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
                recreate()
            } else {
                Toast.makeText(
                    this@ProfileActivity,
                    "Name cannot be empty",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setEditMode() {
        isEditing = true
        editButton.text = "Cancel"
        saveNameButton.visibility = View.VISIBLE
        nameEditText.visibility = View.VISIBLE
        ageEditText.visibility = View.VISIBLE
        nameTextView.visibility = View.INVISIBLE
        ageTextView.visibility = View.INVISIBLE
    }

    private fun setViewMode() {
        isEditing = false
        editButton.text = "Edit"
        saveNameButton.visibility = View.GONE
        nameEditText.visibility = View.GONE
        ageEditText.visibility = View.GONE
        nameTextView.visibility = View.VISIBLE
        ageTextView.visibility = View.VISIBLE
    }

}

