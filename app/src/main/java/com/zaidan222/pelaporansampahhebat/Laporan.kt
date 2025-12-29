package com.zaidan222.pelaporansampahhebat

data class Laporan(
    val id: String = "",
    val nama: String = "",
    val noHp: String = "",
    val alamat: String = "",
    val deskripsi: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val fotoUrl: String = "",
    val status: String = "Dikirim",
    val createdAt: Long = System.currentTimeMillis()
)