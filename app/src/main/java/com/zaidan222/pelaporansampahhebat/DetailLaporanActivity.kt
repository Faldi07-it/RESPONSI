package com.zaidan222.pelaporansampahhebat

import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import com.zaidan222.pelaporansampahhebat.databinding.ActivityDetailLaporanBinding

class DetailLaporanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailLaporanBinding
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ambil data dari Intent
        val id = intent.getStringExtra("ID_LAPORAN")
        val nama = intent.getStringExtra("NAMA")
        val alamat = intent.getStringExtra("ALAMAT")
        val deskripsi = intent.getStringExtra("DESKRIPSI")
        val foto = intent.getStringExtra("FOTO")
        val status = intent.getStringExtra("STATUS")

        // Set Data ke View
        binding.tvDetailNama.text = nama
        binding.tvIsiAlamat.text = alamat
        binding.tvIsiDeskripsi.text = deskripsi
        binding.tvDetailStatus.text = "Status: $status"

        // Tampilkan Foto Base64
        try {
            val imageBytes = Base64.decode(foto, Base64.DEFAULT)
            Glide.with(this).asBitmap().load(imageBytes).into(binding.ivDetailFoto)
        } catch (e: Exception) {
            Glide.with(this).load(foto).into(binding.ivDetailFoto)
        }

        // Fungsi Hapus
        binding.btnHapus.setOnClickListener {
            if (id != null) {
                firestore.collection("laporan").document(id).delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Laporan dihapus!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
            }
        }

        binding.toolbarDetail.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed() // Fungsi untuk kembali ke halaman sebelumnya
        }

    }
}