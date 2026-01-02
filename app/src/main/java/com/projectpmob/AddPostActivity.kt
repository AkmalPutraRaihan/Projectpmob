package com.projectpmob

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.projectpmob.databinding.ActivityAddPostBinding
import com.projectpmob.model.Post

class AddPostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPostBinding
    private lateinit var database: DatabaseReference
    private var selectedImageUri: Uri? = null

    // Launcher untuk pilih gambar dari galeri
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.ivPreview.setImageURI(it)
            
            // Memberikan izin akses permanen ke URI tersebut agar tidak crash saat load ulang
            try {
                contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // Abaikan jika tidak didukung oleh provider
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("posts")

        val latitude = intent.getDoubleExtra("latitude", 0.0)
        val longitude = intent.getDoubleExtra("longitude", 0.0)

        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSubmit.setOnClickListener {
            val namaMasjid = binding.etNamaMasjid.text.toString().trim()
            val caption = binding.etCaption.text.toString().trim()
            val fasilitas = binding.etFasilitas.text.toString().trim()

            if (namaMasjid.isEmpty() || caption.isEmpty() || fasilitas.isEmpty() || selectedImageUri == null) {
                Toast.makeText(this, "Isi semua kolom dan pilih gambar!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val postId = database.push().key

            val post = Post(
                id = postId,
                name = namaMasjid,
                description = caption,
                facilities = fasilitas,
                imageUri = selectedImageUri.toString(),
                imageRes = R.drawable.profile_circle_bg,
                latitude = latitude,
                longitude = longitude
            )

            if (postId != null) {
                database.child(postId).setValue(post)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Data berhasil disimpan ke Firebase!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal menyimpan data: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}
