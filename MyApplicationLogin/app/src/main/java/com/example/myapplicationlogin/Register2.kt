//package com.example.myapplicationlogin
//
//import android.content.ContentValues.TAG
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import android.text.TextUtils
//import android.util.Log
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import com.google.firebase.auth.FirebaseAuth
//import android.widget.ProgressBar
//import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
//import com.google.firebase.auth.FirebaseAuthUserCollisionException
//import com.google.firebase.auth.FirebaseAuthWeakPasswordException
//
//class Register2 : AppCompatActivity() {
//
//    lateinit var emailInput: EditText
//    lateinit var passwordInput: EditText
//    lateinit var regBtn: Button
//    private lateinit var textView: TextView
//    private lateinit var auth: FirebaseAuth
//    private lateinit var authStateListener: FirebaseAuth.AuthStateListener
//    private lateinit var progressBar: ProgressBar
//    private lateinit var loginNow: TextView
//
//    public override fun onStart() {
//        super.onStart()
//        // Check if user is signed in (non-null) and update UI accordingly.
//        val currentUser = auth.currentUser
//        if (currentUser != null) {
//            intent = Intent(this, MainActivity::class.java)
//            startActivity(intent)
//            finish();
//        }
//    }
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_register2)
//        auth=FirebaseAuth.getInstance()
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//        emailInput = findViewById(R.id.email_input)
//        passwordInput = findViewById(R.id.password_input)
//        regBtn = findViewById(R.id.register_button)
//        progressBar = findViewById(R.id.progressBar)
//        loginNow = findViewById(R.id.loginNow)
//
//        loginNow.setOnClickListener {
//            val intent = Intent(this, MainActivity::class.java)
//            startActivity(intent)
//            finish()
//        }
//
//        regBtn.setOnClickListener {
//            progressBar.visibility = View.VISIBLE
//            val email = emailInput.text.toString()
//            val password = passwordInput.text.toString()
//
//            if (TextUtils.isEmpty(emailInput.toString())){
//                Toast.makeText(this@Register2, "Please enter email", Toast.LENGTH_LONG).show();
//                return@setOnClickListener;
//            }
//
//            if (TextUtils.isEmpty(passwordInput.toString())){
//                Toast.makeText(this@Register2, "Please enter password", Toast.LENGTH_LONG).show()
//                return@setOnClickListener;
//            }
//
//            auth.createUserWithEmailAndPassword(email, password)
//                .addOnCompleteListener(this) { task ->
//                    progressBar.visibility = View.GONE
//                    if (task.isSuccessful) {
//                        progressBar.visibility = View.GONE
//                        // Sign in success, update UI with the signed-in user's information
//                        Log.d(TAG, "createUserWithEmail:success")
//                        val user = auth.currentUser
//                        val sharedPrefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
//                        sharedPrefs.edit().putBoolean("isFirstTimeLogin", true).apply()
//                        Toast.makeText(this@Register2, "Register Successful", Toast.LENGTH_LONG).show()
//                        intent = Intent(this, MainActivity::class.java)
//                        startActivity(intent)
//                        finish();
//
//                    } else {
//                        // If sign in fails, display a message to the user.
//                        Log.w(TAG, "createUserWithEmail:failure", task.exception)
//                        val exception = task.exception
//                        if (exception is FirebaseAuthWeakPasswordException) {
//                            Toast.makeText(this, "Password too weak.", Toast.LENGTH_SHORT).show()
//                        } else if (exception is FirebaseAuthInvalidCredentialsException) {
//                            Toast.makeText(this, "Invalid email format.", Toast.LENGTH_SHORT).show()
//                        } else if (exception is FirebaseAuthUserCollisionException) {
//                            Toast.makeText(this, "Email already in use.", Toast.LENGTH_SHORT).show()
//                        } else {
//                            Toast.makeText(this, "Authentication failed: ${exception?.message}", Toast.LENGTH_SHORT).show()
//
//                    }
//                }
//
//
//            }
//        }
//    }
//}

package com.example.myapplicationlogin

import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore // Import Firestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import androidx.core.content.edit

class Register2 : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var ageInput: EditText
    private lateinit var genderRadioGroup: RadioGroup
    private lateinit var regBtn: Button
    private lateinit var auth: FirebaseAuth
    private lateinit var progressBar: ProgressBar
    private lateinit var loginNow: TextView
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register2)

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        firestore = Firebase.firestore

        // Set up window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize UI elements
        emailInput = findViewById(R.id.email_input)
        passwordInput = findViewById(R.id.password_input)
        ageInput = findViewById(R.id.age_input)
        genderRadioGroup = findViewById(R.id.gender_radio_group)
        regBtn = findViewById(R.id.register_button)
        progressBar = findViewById(R.id.progressBar)
        loginNow = findViewById(R.id.loginNow)

        // Set click listener for the "Login Now" text
        loginNow.setOnClickListener {
            navigateToLogin()
        }

        // Set click listener for the registration button
        regBtn.setOnClickListener {
            attemptRegistration()
        }
    }

    // Check if user is already signed in
    override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        if (currentUser != null) {
            navigateToMain()
        }
    }

    // Navigate to Main Activity
    private fun navigateToMain() {
        val intent = Intent(this, ActivityGemini::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // Navigate to Login Activity
    private fun navigateToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // Attempt to register user
    private fun attemptRegistration() {
        progressBar.visibility = View.VISIBLE
        try {
            val email = emailInput.text.toString()
            val password = passwordInput.text.toString()
            val age = ageInput.text.toString()
            val selectedGenderId = genderRadioGroup.checkedRadioButtonId
            var gender = ""
            if (selectedGenderId != -1) {
                val selectedRadioButton = findViewById<RadioButton>(selectedGenderId)
                gender = selectedRadioButton.text.toString()
            }

            if (!validateInputs(email, password, age, selectedGenderId)) {
                return
            }

            registerUser(email, password, age, gender)
        } finally {
            progressBar.visibility = View.GONE
        }
    }

    // Validate inputs
    private fun validateInputs(email: String, password: String, age: String, selectedGenderId: Int): Boolean {
        var isValid = true
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this@Register2, "Please enter email", Toast.LENGTH_LONG).show()
            isValid = false
        }

        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this@Register2, "Please enter password", Toast.LENGTH_LONG).show()
            isValid = false
        }

        if (TextUtils.isEmpty(age)) {
            Toast.makeText(this@Register2, "Please enter your age", Toast.LENGTH_LONG).show()
            isValid = false
        }

        if (selectedGenderId == -1) {
            Toast.makeText(this@Register2, "Please select your gender", Toast.LENGTH_LONG).show()
            isValid = false
        }
        if (!isValid){
            progressBar.visibility = View.GONE
        }

        return isValid
    }

    // Register user using email and password
    private fun registerUser(email: String, password: String, age: String, gender: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Registration success
                    Log.d(TAG, "createUserWithEmail:success")
                    val user = auth.currentUser
                    val userId = user?.uid
                    val sharedPrefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                    sharedPrefs.edit() { putBoolean("isFirstTimeLogin", true) }
                    Toast.makeText(this@Register2, "Register Successful", Toast.LENGTH_LONG).show()
                    navigateToLogin()

                    if (userId != null) {
                        saveUserDataToFirestore(userId, email, age, gender, user)
                    } else {
                        Log.e(TAG, "User UID is null")
                        Toast.makeText(this, "User creation failed.", Toast.LENGTH_SHORT).show()
                        auth.currentUser?.delete()?.addOnCompleteListener { }
                    }
                } else {
                    // Registration failure
                    Log.w(TAG, "createUserWithEmail:failure", task.exception)
                    handleRegistrationFailure(task.exception)
                }
            }
    }

    // Save user data to Firestore
    private fun saveUserDataToFirestore(userId: String, email: String, age: String, gender: String, user: com.google.firebase.auth.FirebaseUser?) {
        val userDocument = hashMapOf(
            "email" to email,
            "age" to age,
            "gender" to gender
        )
        firestore.collection("users").document(userId)
            .set(userDocument)
            .addOnSuccessListener {
                Log.d(TAG, "DocumentSnapshot added with ID: $userId")
                Toast.makeText(this@Register2, "Register Successful", Toast.LENGTH_LONG).show()
                navigateToLogin()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error adding document", e)
                Toast.makeText(this@Register2, "Failed to save user data: ${e.message}", Toast.LENGTH_LONG).show()
                user?.delete()?.addOnCompleteListener { deleteTask ->
                    if (deleteTask.isSuccessful) {
                        Log.d(TAG, "User deleted from Authentication")
                    } else {
                        Log.e(TAG, "Failed to delete user from Authentication", deleteTask.exception)
                    }
                }
            }
    }

    // Handle registration failure
    private fun handleRegistrationFailure(exception: Exception?) {
        when (exception) {
            is FirebaseAuthWeakPasswordException -> {
                Toast.makeText(this, "Password too weak.", Toast.LENGTH_SHORT).show()
            }
            is FirebaseAuthInvalidCredentialsException -> {
                Toast.makeText(this, "Invalid email format.", Toast.LENGTH_SHORT).show()
            }
            is FirebaseAuthUserCollisionException -> {
                Toast.makeText(this, "Email already in use.", Toast.LENGTH_SHORT).show()
            }
            else -> {
                Toast.makeText(this, "Authentication failed: ${exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}









