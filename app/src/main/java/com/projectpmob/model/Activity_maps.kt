package com.projectpmob.model

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.projectpmob.R

class Activity_maps : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps2)

        // Inisialisasi map fragment
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Contoh: Tambahkan marker di Yogyakarta dan zoom
        val yogyakarta = LatLng(-7.7956, 110.3695)
        mMap.addMarker(MarkerOptions().position(yogyakarta).title("Marker di Yogyakarta"))
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(yogyakarta, 15f))
    }
}
