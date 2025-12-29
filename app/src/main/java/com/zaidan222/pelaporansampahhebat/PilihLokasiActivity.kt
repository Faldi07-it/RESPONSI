package com.zaidan222.pelaporansampahhebat

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import kotlin.random.Random
import android.webkit.WebView
import android.webkit.WebViewClient
import com.zaidan222.pelaporansampahhebat.databinding.ActivityPilihLokasiBinding

class PilihLokasiActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var binding: ActivityPilihLokasiBinding
    private var selectedLatLng: LatLng? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPilihLokasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Peta WebView biar tetep tampil keren tapi gratis
        binding.webViewMaps.settings.javaScriptEnabled = true
        binding.webViewMaps.webViewClient = WebViewClient()
        binding.webViewMaps.loadUrl("https://www.openstreetmap.org/#map=12/-6.2000/106.8166")

        binding.btnKonfirmasiLokasi.setOnClickListener {
            // ACAK KHUSUS AREA PULAU JAWA:
            // Lat: Sekitar -6.0 (Utara Jawa) s/d -8.5 (Selatan Jawa)
            // Lon: Sekitar 105.0 (Banten/Barat) s/d 114.5 (Banyuwangi/Timur)
            val randomLat = Random.nextDouble(-8.5, -6.0)
            val randomLon = Random.nextDouble(105.0, 114.5)

            val resultIntent = Intent()
            resultIntent.putExtra("latitude", randomLat)
            resultIntent.putExtra("longitude", randomLon)

            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        // Set ke lokasi default (Jakarta)
        val defaultLoc = LatLng(-6.2000, 106.8166)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 15f))
    }
}