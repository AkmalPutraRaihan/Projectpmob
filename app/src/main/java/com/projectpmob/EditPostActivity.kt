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
import com.projectpmob.databinding.ActivityEditPostBinding
import com.projectpmob.model.Post

class EditPostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditPostBinding
    private lateinit var database: DatabaseReference
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                binding.ivPreview.setImageURI(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditPostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi Firebase
        database = FirebaseDatabase.getInstance().getReference("posts")

        // Ambil objek Post dari intent
        @Suppress("DEPRECATION")
        val post = intent.getParcelableExtra<Post>("post")

        if (post == null || post.id == null) {
            Toast.makeText(this, "Gagal memuat data postingan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Set data yang ada di post ke dalam form
        binding.etNamaMasjid.setText(post.name)
        binding.etCaption.setText(post.description)
        binding.etFasilitas.setText(post.facilities)

        // Menampilkan gambar yang dipilih sebelumnya
        if (post.imageUri.isNotEmpty()) {
            val imageUri = Uri.parse(post.imageUri)
            selectedImageUri = imageUri
            binding.ivPreview.setImageURI(imageUri)
        } else {
            binding.ivPreview.setImageResource(android.R.drawable.ic_menu_report_image)
        }

        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            val namaMasjid = binding.etNamaMasjid.text.toString().trim()
            val caption = binding.etCaption.text.toString().trim()
            val fasilitas = binding.etFasilitas.text.toString().trim()

            if (namaMasjid.isEmpty() || caption.isEmpty()) {
                Toast.makeText(this, "Nama dan Caption tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updatedImageUri = selectedImageUri?.toString() ?: post.imageUri

            // Membuat objek Post yang diperbarui
            val updatedPost = Post(
                id = post.id,
                name = namaMasjid,
                description = caption,
                facilities = fasilitas,
                imageUri = updatedImageUri,
                imageRes = post.imageRes,
                latitude = post.latitude,
                longitude = post.longitude
            )

            // Update ke Firebase
            database.child(post.id).setValue(updatedPost)
                .addOnSuccessListener {
                    Toast.makeText(this, "Postingan diperbarui di Firebase", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal memperbarui: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
