package com.example.snapitout

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.snapitout.utils.HttpUtils
import okhttp3.*
import org.json.JSONArray
import java.io.IOException

class FramesActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var btnGoToUpload: ImageButton
    private lateinit var framesContainer: LinearLayout

    // Replace with your actual PHP server URL
    private val SEARCH_URL = "http://10.0.2.2/snapitout/search_templates.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_frames)

        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        btnGoToUpload = findViewById(R.id.btnGoToUpload)
        framesContainer = findViewById(R.id.framesContainer)

        // 🏠 Home & Album Navigation
        val homeButton: ImageView = findViewById(R.id.imageView5)
        val albumButton: ImageView = findViewById(R.id.imageView8)

        homeButton.setOnClickListener {
            startActivity(Intent(this, HomePageActivity::class.java))
            finish()
        }

        albumButton.setOnClickListener {
            startActivity(Intent(this, AlbumActivity::class.java))
        }

        // 👤 Navigate to UserActivity from profile icon
        val profileIcon: ImageView = findViewById(R.id.profileIcon)
        profileIcon.setOnClickListener {
            startActivity(Intent(this, UserActivity::class.java))
        }
        
        // Go to Upload Activity
        btnGoToUpload.setOnClickListener {
            startActivity(Intent(this, UploadingActivity::class.java))
        }

        // Search Button Logic
        btnSearch.setOnClickListener {
            val query = etSearch.text.toString().trim()
            searchTemplates(query)
        }

        // Initial Load (Optional: Load all templates initially)
        searchTemplates("")
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh list when coming back from upload
        searchTemplates(etSearch.text.toString().trim())
    }

    private fun searchTemplates(query: String) {
        val formBody = FormBody.Builder()
            .add("query", query)
            .build()

        HttpUtils.postForm(SEARCH_URL, formBody, object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@FramesActivity, "Search Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseText = response.body?.string()
                if (response.isSuccessful && responseText != null) {
                    try {
                        val jsonArray = JSONArray(responseText)
                        runOnUiThread {
                            displayTemplates(jsonArray)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }

    private fun displayTemplates(jsonArray: JSONArray) {
        framesContainer.removeAllViews()

        // We'll create rows with 2 items each
        var currentRow: LinearLayout? = null

        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            val name = item.getString("name")
            val imageBase64 = item.getString("image")

            // Create ImageView for the template
            val imageView = ImageView(this)
            val params = LinearLayout.LayoutParams(400, 1200) // Adjust size as needed
            params.setMargins(10, 10, 10, 10)
            imageView.layoutParams = params
            imageView.scaleType = ImageView.ScaleType.FIT_CENTER

            // Decode Base64 to Bitmap
            try {
                val decodedString = Base64.decode(imageBase64, Base64.DEFAULT)
                val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                imageView.setImageBitmap(decodedByte)
            } catch (e: Exception) {
                // Handle decoding error (e.g., set placeholder)
                imageView.setImageResource(R.drawable.frame1) 
            }

            imageView.setOnClickListener {
                Toast.makeText(this, "Selected: $name", Toast.LENGTH_SHORT).show()
                // Logic to use this template
                // You might want to pass the template ID or URL to the Camera/Editing activity
            }

            // Add to row
            if (i % 2 == 0) {
                currentRow = LinearLayout(this)
                currentRow?.orientation = LinearLayout.HORIZONTAL
                currentRow?.gravity = android.view.Gravity.CENTER_HORIZONTAL
                framesContainer.addView(currentRow)
            }
            currentRow?.addView(imageView)
        }
    }

    private fun hideSystemUI() {
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
}
