package com.example.snapitout

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.snapitout.utils.HttpUtils
import okhttp3.*
import java.io.ByteArrayOutputStream
import java.io.IOException

class UploadingActivity : AppCompatActivity() {

    private lateinit var previewImage: ImageView
    private lateinit var etTemplateName: EditText
    private lateinit var btnUpload: Button
    private lateinit var btnSelectImage: Button
    private lateinit var backArrow: ImageView
    private lateinit var homeIcon: ImageView
    private lateinit var albumIcon: ImageView

    private var selectedImageUri: Uri? = null

    companion object {
        private const val REQUEST_CODE_PICK_IMAGE = 101
        // Replace with your actual PHP server URL
        private const val UPLOAD_URL = "http://10.0.2.2/snapitout/upload_template.php"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_uploading)

        previewImage = findViewById(R.id.previewImage)
        etTemplateName = findViewById(R.id.etTemplateName)
        btnUpload = findViewById(R.id.btnUpload)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        backArrow = findViewById(R.id.imageView29)
        homeIcon = findViewById(R.id.imageView20)
        albumIcon = findViewById(R.id.imageView21)

        // Select Image Logic
        btnSelectImage.setOnClickListener {
            openGallery()
        }

        // Upload Logic
        btnUpload.setOnClickListener {
            val name = etTemplateName.text.toString().trim()
            if (selectedImageUri != null && name.isNotEmpty()) {
                uploadImage(name, selectedImageUri!!)
            } else {
                Toast.makeText(this, "Please select an image and enter a name", Toast.LENGTH_SHORT).show()
            }
        }

        backArrow.setOnClickListener { finish() }

        homeIcon.setOnClickListener {
            startActivity(Intent(this, HomePageActivity::class.java))
        }
        albumIcon.setOnClickListener {
            startActivity(Intent(this, AlbumActivity::class.java))
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.data
            previewImage.setImageURI(selectedImageUri)
        }
    }

    private fun uploadImage(name: String, uri: Uri) {
        try {
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
            val base64Image = bitmapToBase64(bitmap)

            val formBody = FormBody.Builder()
                .add("name", name)
                .add("image", base64Image)
                .build()

            HttpUtils.postForm(UPLOAD_URL, formBody, object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this@UploadingActivity, "Upload Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    val responseText = response.body?.string()
                    runOnUiThread {
                        if (response.isSuccessful && responseText != null) {
                            Toast.makeText(this@UploadingActivity, "Response: $responseText", Toast.LENGTH_LONG).show()
                            if (responseText.contains("success", true)) {
                                finish()
                            }
                        } else {
                            Toast.makeText(this@UploadingActivity, "Server Error: ${response.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            })

        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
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
