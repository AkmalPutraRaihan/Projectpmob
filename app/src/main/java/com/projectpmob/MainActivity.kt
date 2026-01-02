package com.projectpmob

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.database.*
import com.projectpmob.databinding.ActivityMainBinding
import com.projectpmob.model.Post

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val posts = mutableListOf<Post>()
    private lateinit var adapter: PostAdapter
    private lateinit var database: DatabaseReference
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            getNearestMasjid()
        } else {
            Toast.makeText(this, "Izin lokasi ditolak, tidak bisa mencari masjid terdekat", Toast.LENGTH_SHORT).show()
        }
    }

    private val addPostLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Data otomatis terupdate via Firebase listener
        }
    }

    private val editPostLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("posts")
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        adapter = PostAdapter(posts)
        binding.rvPosts.layoutManager = LinearLayoutManager(this)
        binding.rvPosts.adapter = adapter

        fetchPostsFromFirebase()

        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, AddPostActivity::class.java)
            addPostLauncher.launch(intent)
        }

        adapter.onEditClick = { post, _ ->
            val intent = Intent(this, EditPostActivity::class.java)
            intent.putExtra("post", post)
            editPostLauncher.launch(intent)
        }

        adapter.onDeleteClick = { position ->
            val post = posts[position]
            post.id?.let { id ->
                database.child(id).removeValue().addOnSuccessListener {
                    Toast.makeText(this, "Postingan dihapus!", Toast.LENGTH_SHORT).show()
                }
            } ?: run {
                posts.removeAt(position)
                adapter.notifyItemRemoved(position)
            }
        }

        binding.mapIcon.setOnClickListener {
            checkLocationPermission()
        }


        binding.buttonPanel.setOnClickListener {
            checkLocationPermission()
        }

        adapter.onPostClick = { post ->
            val uri = "geo:${post.latitude},${post.longitude}?q=${post.latitude},${post.longitude}(${post.name})"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
            intent.setPackage("com.google.android.apps.maps")
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(this, "Google Maps tidak terpasang!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        } else {
            getNearestMasjid()
        }
    }

    private fun getNearestMasjid() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                // Mencari masjid terdekat berdasarkan lokasi user saat ini
                val uri = "geo:${location.latitude},${location.longitude}?q=masjid+terdekat"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                intent.setPackage("com.google.android.apps.maps")
                startActivity(intent)
            } else {
                Toast.makeText(this, "Gagal mendapatkan lokasi. Pastikan GPS aktif.", Toast.LENGTH_SHORT).show()
                // Fallback ke pencarian umum jika lokasi null
                openGoogleMaps("masjid+terdekat")
            }
        }
    }

    private fun fetchPostsFromFirebase() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                posts.clear()
                addManualPosts()
                for (postSnapshot in snapshot.children) {
                    val post = postSnapshot.getValue(Post::class.java)
                    post?.let { posts.add(0, it) }
                }
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Gagal memuat data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun addManualPosts() {


        posts.add(Post(null, "Masjid Kauman", "Masjid Bersejarah di Yogyakarta", "Tempat wudhu, toilet, parkir luas",
            getDrawableUri(R.drawable.masjidkauman), R.drawable.masjidkauman, -7.803889, 110.363056))
        
        posts.add(Post(null, "Masjid UGM", "Masjid Kampus dengan lingkungan asri", "Parkir kendaraan luas, penitipan barang gratis.",
            getDrawableUri(R.drawable.masjid_ugm), R.drawable.masjid_ugm, -7.774630, 110.374480))
        
        posts.add(Post(null, "Masjid Agung Sleman", "Masjid kebanggaan masyarakat Sleman", "Area luas, taman, tempat wudhu bersih",
            getDrawableUri(R.drawable.masjid_agung), R.drawable.masjid_agung, -7.722285, 110.356485))
        
        posts.add(Post(null, "Masjid Kotagede", "Masjid dengan arsitektur tradisional Jawa-Islam", "Situs bersejarah, parkir luas, toilet",
            getDrawableUri(R.drawable.masjid_kotagede), R.drawable.masjid_kotagede, -7.828815, 110.399815))
    }

    private fun openGoogleMaps(query: String) {
        val uri = "geo:0,0?q=$query"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        intent.setPackage("com.google.android.apps.maps")
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        }
    }

    private fun getDrawableUri(resourceId: Int): String {
        return "android.resource://$packageName/$resourceId"
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_post, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_maps -> {
                checkLocationPermission()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
