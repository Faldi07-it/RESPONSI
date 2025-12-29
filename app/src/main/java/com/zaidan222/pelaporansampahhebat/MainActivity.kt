package com.zaidan222.pelaporansampahhebat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.zaidan222.pelaporansampahhebat.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val firestore = FirebaseFirestore.getInstance()
    private val listLaporan = mutableListOf<Laporan>()
    private lateinit var adapter: LaporanAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Setup RecyclerView
        adapter = LaporanAdapter(listLaporan)
        binding.rvLaporan.layoutManager = LinearLayoutManager(this)
        binding.rvLaporan.adapter = adapter

        // 2. Tombol pindah ke halaman Buat Laporan
        binding.btnBuatLaporan.setOnClickListener {
            startActivity(Intent(this, BuatLaporanActivity::class.java))
        }

        // 3. Ambil data dari Firebase Firestore
        ambilDataLaporan()
    }

    private fun ambilDataLaporan() {
        firestore.collection("laporan")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("FIRESTORE_ERROR", "Gagal ambil data: ${e.message}")
                    return@addSnapshotListener
                }

                if (snapshots != null && !snapshots.isEmpty) {
                    listLaporan.clear()
                    for (doc in snapshots) {
                        val laporan = doc.toObject(Laporan::class.java)
                        listLaporan.add(laporan)
                    }
                    // WAJIB: Kasih tahu adapter kalau data sudah berubah
                    adapter.notifyDataSetChanged()
                    Log.d("FIRESTORE_SUCCESS", "Jumlah data masuk: ${listLaporan.size}")
                } else {
                    Log.d("FIRESTORE_EMPTY", "Database kosong atau snapshots null")
                }
            }
    }
}