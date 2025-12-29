package com.zaidan222.pelaporansampahhebat

import android.Manifest
import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.zaidan222.pelaporansampahhebat.databinding.ActivityBuatLaporanBinding
import java.io.ByteArrayOutputStream

class BuatLaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBuatLaporanBinding
    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private var fotoBitmap: Bitmap? = null

    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) bukaKamera() else Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
    }

    private val launcherKamera = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as Bitmap
            fotoBitmap = imageBitmap
            binding.ivPreview.setImageBitmap(imageBitmap)
        }
    }

    private val startForResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            latitude = data?.getDoubleExtra("latitude", 0.0) ?: 0.0
            longitude = data?.getDoubleExtra("longitude", 0.0) ?: 0.0

            binding.tvKoordinat.text = "Terpilih: $latitude, $longitude"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBuatLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupAction()
    }

    private fun setupAction() {
        binding.toolbarLaporan.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.cardAmbilFoto.setOnClickListener { cekIzinDanBukaKamera() }
        binding.btnAmbilLokasi.setOnClickListener {
            val intent = Intent(this, PilihLokasiActivity::class.java)
            startForResult.launch(intent)
        }
        binding.btnKirimLaporan.setOnClickListener { validasiDanKirim() }
    }

    private fun validasiDanKirim() {
        val nama = binding.etNama.text.toString()
        val noHp = binding.etNoHp.text.toString()
        val alamat = binding.etAlamat.text.toString()
        val deskripsi = binding.etDeskripsi.text.toString()

        if (nama.isEmpty() || noHp.isEmpty() || alamat.isEmpty() || fotoBitmap == null) {
            Toast.makeText(this, "Mohon lengkapi semua data dan foto!", Toast.LENGTH_SHORT).show()
            return
        }
        uploadKeFirebase(nama, noHp, alamat, deskripsi)
    }

    private fun uploadKeFirebase(nama: String, noHp: String, alamat: String, deskripsi: String) {
        val progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Sedang menyimpan laporan...")
        progressDialog.show()

        val baos = ByteArrayOutputStream()
        fotoBitmap?.compress(Bitmap.CompressFormat.JPEG, 40, baos)
        val bytes = baos.toByteArray()
        val base64Image = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)

        val idLaporan = firestore.collection("laporan").document().id
        val laporan = Laporan(
            id = idLaporan,
            nama = nama,
            noHp = noHp,
            alamat = alamat,
            deskripsi = deskripsi,
            latitude = latitude,
            longitude = longitude,
            fotoUrl = base64Image,
            status = "Menunggu"
        )

        firestore.collection("laporan").document(idLaporan).set(laporan)
            .addOnSuccessListener {
                progressDialog.dismiss()
                Toast.makeText(this, "Berhasil Terkirim!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cekIzinDanBukaKamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) bukaKamera()
        else requestPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun bukaKamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        launcherKamera.launch(intent)
    }
}