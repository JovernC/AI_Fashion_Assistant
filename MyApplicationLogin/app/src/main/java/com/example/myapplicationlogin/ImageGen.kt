package com.example.myapplicationlogin

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.myapplicationlogin.databinding.ActivityImageGenBinding
import com.google.firebase.Firebase
import com.google.firebase.vertexai.type.ImagenGenerationConfig
import com.google.firebase.vertexai.type.PublicPreviewAPI
import com.google.firebase.vertexai.vertexAI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

//class ImageGen : AppCompatActivity() {
//    private lateinit var binding: ActivityImageGenBinding
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        binding = ActivityImageGenBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//
//        binding.button2.setOnClickListener {
//            val userPrompt = binding.promptEditText.text.toString()
//            lifecycleScope.launch {
//                generateAndDisplayImage(binding.generatedImageView, userPrompt)
//            }
//        }
//    }
//
//    @OptIn(PublicPreviewAPI::class)
//    suspend fun generateAndDisplayImage(imageView: ImageView, prompt: String) {
//        // Initialize the Vertex AI service and create an `ImagenModel` instance
//        val imagenModel = Firebase.vertexAI.imagenModel("imagen-3.0-generate-002", generationConfig = ImagenGenerationConfig(numberOfImages = 4))
//
//        // Use the user-provided prompt
//        // val prompt = "An astronaut riding a horse" // Removed hardcoded prompt
//
//        try {
//            // To generate an image, call `generateImages` with the text prompt
//            val imageResponse = imagenModel.generateImages(prompt)
//
//            // Handle the generated image
//            val image = imageResponse.images.firstOrNull()
//
//            if (image != null) {
//                val bitmapImage = image.asBitmap()
//                // Set the generated Bitmap to the ImageView
//                imageView.setImageBitmap(bitmapImage)
//            } else {
//                // Handle the case where no image was generated
//                Log.e("ImageGeneration", "No image was generated.")
//            }
//        } catch (e: Exception) {
//            // Handle potential API errors
//            Log.e("ImageGeneration", "Error generating image: ${e.localizedMessage}")
//        }
//    }
//}

class ImageGen : AppCompatActivity() {
    private lateinit var binding: ActivityImageGenBinding
    private lateinit var imageViews: List<ImageView>  // List to hold references to ImageViews

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityImageGenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get references to the ImageViews
        imageViews = listOf(
            binding.imageView1,
            binding.imageView2,
            binding.imageView3,
            binding.imageView4
        )

        binding.button2.setOnClickListener {
            val userPrompt = binding.promptEditText.text.toString()
            lifecycleScope.launch {
                generateAndDisplayImages(userPrompt)
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun generateAndDisplayImages(prompt: String) {
        val imagenModel = Firebase.vertexAI.imagenModel(
            modelName = "imagen-3.0-generate-002",
            generationConfig = ImagenGenerationConfig(numberOfImages = 4)
        )

        try {
            val imageResponse = imagenModel.generateImages(prompt)

            if (imageResponse.filteredReason != null) {
                Log.d("ImageGeneration", "FilteredReason: ${imageResponse.filteredReason}")
            }

            imageResponse.images.forEachIndexed { index, image ->
                if (index < imageViews.size) {
                    val bitmap = image.asBitmap()
                    imageViews[index].setImageBitmap(bitmap)
                }
            }
        } catch (e: Exception) {
            Log.e("ImageGeneration", "Error generating images: ${e.localizedMessage}")
            // Handle errors:  Clear images or show a message
            imageViews.forEach { it.setImageDrawable(null) }  // Clear images
            // Or, you could set a placeholder error image:
            // imageViews.forEach { it.setImageResource(R.drawable.error_placeholder) }
        }
    }
}