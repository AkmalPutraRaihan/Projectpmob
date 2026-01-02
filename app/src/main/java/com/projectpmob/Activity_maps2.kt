package com.projectpmob

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class Maps2Activity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps2)

        // Temukan fragment map dan hubungkan
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Tambahkan marker di lokasi contoh (Yogyakarta) dan geser kamera
        val lokasi = LatLng(-7.7956, 110.3695)
        val marker = mMap.addMarker(MarkerOptions().position(lokasi).title("Lokasi Masjid"))
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lokasi, 15f))

        // Menambahkan Listener untuk marker yang diklik
        mMap.setOnMarkerClickListener { marker ->
            // Menangani klik marker dan membuka Google Maps
            val uri = Uri.parse("geo:${marker.position.latitude},${marker.position.longitude}?q=${marker.position.latitude},${marker.position.longitude}(${marker.title})")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage("com.google.android.apps.maps")
            startActivity(intent)
            true  // Menandakan bahwa klik marker telah ditangani
        }
    }
}
