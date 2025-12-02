package com.example.myapplicationlogin

import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.ImageView
import android.util.Base64 // Not used for receiving generated images
import android.util.Log
import android.view.View.GONE
import android.view.View.VISIBLE
import android.widget.ProgressBar
import android.widget.Toast
import androidx.compose.ui.semantics.text
import com.example.myapplicationlogin.databinding.ActivityGeminiBinding
import com.example.myapplicationlogin.databinding.ActivityImageGenBinding
import com.google.ai.client.generativeai.common.shared.Blob
import com.google.ai.client.generativeai.type.asBlobPartOrNull
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.vertexai.type.ImagenGenerationConfig
import com.google.firebase.vertexai.type.PublicPreviewAPI
import com.google.firebase.vertexai.vertexAI
import kotlinx.coroutines.async
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.FileOutputStream

class ActivityGemini : AppCompatActivity() {

    private lateinit var textView: TextView
    private lateinit var btnlogout: Button
    private lateinit var auth: FirebaseAuth
    private lateinit var imageViews: List<ImageView>
    private val geminiApiKey = "AIzaSyCuicNzvmALegdANYAwKSFbs9nTe1Ujzvw"
    var url = "https://api.openai.com/v1/images/generations"
    val generativeModel = Firebase.vertexAI.generativeModel("imagen-3.0-generate-002")
    private lateinit var binding: ActivityGeminiBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGeminiBinding.inflate(layoutInflater)
        firestore = FirebaseFirestore.getInstance()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val goToMap: Button = binding.gotomap
        goToMap.setOnClickListener {
            val intent = Intent(this, Map::class.java)
            startActivity(intent)
        }


        val goToImageProfileButton: Button = binding.gotoprofile
        goToImageProfileButton.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        textView = binding.textView
        textView.movementMethod = ScrollingMovementMethod()
        btnlogout = binding.btnlogout
        auth = FirebaseAuth.getInstance()

        imageViews = listOf(
            binding.imageView1,
            binding.imageView2,
            binding.imageView3,
            binding.imageView4
        )
        progressBar = binding.progressBar
        progressBar.visibility = GONE

        btnlogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }


        val sharedPrefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val isFirstTimeLogin = sharedPrefs.getBoolean("isFirstTimeLogin", true)

        if (isFirstTimeLogin) {
            showPopup()
            sharedPrefs.edit().putBoolean("isFirstTimeLogin", false).apply()
        }
    }

    fun buttonCallGeminiAPI(view: View) {
        val generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = "AIzaSyBNEtzt26XanPJfsKombKxtjPx_P1eyUI0"
        )
        progressBar.visibility = VISIBLE

        val promptInput: EditText = binding.promptInput
        val promptInput2: EditText = binding.promptInput2
        val promptInput3: EditText = binding.promptInput3
        val promptInput4: EditText = binding.promptInput4

        val prompt1Text = promptInput.text.toString().trim()
        val prompt2Text = promptInput2.text.toString().trim()
        val prompt3Text = promptInput3.text.toString().trim()
        val prompt4Text = promptInput4.text.toString().trim()

        // Validate required inputs
        if (prompt1Text.isEmpty()) {
            Toast.makeText(this, "Please enter a clothing you plan to wear.", Toast.LENGTH_SHORT).show()
            progressBar.visibility = GONE
            return // Stop execution if validation fails
        }
        if (prompt3Text.isEmpty()) {
            Toast.makeText(this, "Please enter a clothing you need suggestions for.", Toast.LENGTH_SHORT).show()
            progressBar.visibility = GONE
            return // Stop execution if validation fails
        }
        if (prompt2Text.isEmpty()) {
            Toast.makeText(this, "Please enter a occasion.", Toast.LENGTH_SHORT).show()
            progressBar.visibility = GONE
            return // Stop execution if validation fails
        }

        val user = auth.currentUser
        val uid = user!!.uid
        val userRef = firestore.collection("users").document(uid)

        val textPrompt = "Give me 3 suggestion for " + promptInput3.text.toString() +
                " that goes well with " + promptInput.text.toString() +
                "For the occasion: " + promptInput2.text.toString() +
                ". Additionally, " + promptInput4.text.toString() +
                ". Give only suggestion without any explanation and give some shop suggestions in Malaysia."

        lifecycleScope.launch {
            try {
                val document = userRef.get().await()
                val gender = document.getString("gender") ?: "a person"
                val age = document.getString("age") ?: "any age"

                val basePrompt = "Give me 3 suggestion for " + promptInput3.text.toString() +
                        " that goes well with " + promptInput.text.toString() +
                        "For the occasion: " + promptInput2.text.toString() +
                        ". Additionally, " + promptInput4.text.toString() +
                        ". Give only suggestion without any explanation and give some shop suggestions in Malaysia where I can get them. " +
                        "Shows suggestions in the format: Suggestion: and Shops:"

                val textPromptWithUserData = "I am a ${age} year old ${gender}, ${basePrompt}"
                val imagePromptWithUserData = "I am a ${age} year old ${gender}, ${basePrompt}"

                // Launch both tasks concurrently
                val textResponseDeferred = lifecycleScope.async(Dispatchers.IO) {
                    generativeModel.generateContent(textPromptWithUserData).text
                }
                val imageResponseDeferred = lifecycleScope.async {
                    generateImages(imagePromptWithUserData)
                }

                // Wait for both tasks to complete
                val textResponse = textResponseDeferred.await()
                val imageBitmaps = imageResponseDeferred.await()

                // Update UI on the main thread
                withContext(Dispatchers.Main) {
                    progressBar.visibility = GONE
                    val cleanedTextResponse = textResponse?.replace("**", "")
                    textView.text = cleanedTextResponse

                    // Display images if available
                    if (imageBitmaps != null && imageBitmaps.isNotEmpty()) {
                        Log.d(TAG, "Received ${imageBitmaps.size} bitmaps. Displaying...")
                        imageBitmaps.forEachIndexed { index, bitmap ->
                            if (index < imageViews.size && bitmap != null) {
                                imageViews[index].setImageBitmap(bitmap)
                            } else {
                                Log.w(TAG, "Skipping image at index $index: bitmap is null or index out of bounds")
                            }
                        }
                    } else {
                        Log.e(TAG, "Image generation failed or returned null/empty list.")
                        // Display a message or placeholder images if needed.
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching user data or generating content: ${e.localizedMessage}")
                withContext(Dispatchers.Main) {
                    progressBar.visibility = GONE
                    textView.text = "Error: Could not get suggestions."
                    // Optionally display an error message to the user
                }
            }
        }
    }


    @OptIn(PublicPreviewAPI::class)
    private suspend fun generateImages(prompt: String): List<Bitmap?>? {
        val imagenModel = Firebase.vertexAI.imagenModel(
            modelName = "imagen-3.0-generate-002",
            generationConfig = ImagenGenerationConfig(numberOfImages = 4)
        )

        return try {
            Log.d(TAG, "Generating images with prompt: $prompt") // Log the prompt
            val imageResponse = imagenModel.generateImages(prompt)

            if (imageResponse.filteredReason != null) {
                Log.d(TAG, "FilteredReason: ${imageResponse.filteredReason}")
                return null
            }

            Log.d(TAG, "Image response received: ${imageResponse.images.size} images") // Log the number of images
            val bitmaps = imageResponse.images.map { it.asBitmap() }
            Log.d(TAG, "Bitmaps created successfully: ${bitmaps.size}") // Log bitmap creation
            return bitmaps
        } catch (e: Exception) {
            Log.e(TAG, "Error generating images: ${e.localizedMessage}")
            return null
        }
    }

    private fun showPopup() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Welcome to Fashion Assistant!")
        builder.setMessage("Thank you for trying out the app! This is an app that gives suggestions for fashion items based on prompts! Why don't you give it a try by entering a prompt below!")
        builder.setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }
}
