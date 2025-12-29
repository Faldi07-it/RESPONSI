package com.zaidan222.pelaporansampahhebat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.zaidan222.pelaporansampahhebat.databinding.ItemLaporanBinding

class LaporanAdapter(private val listLaporan: List<Laporan>) : RecyclerView.Adapter<LaporanAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemLaporanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLaporanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val laporan = listLaporan[position]

        holder.binding.tvItemNama.text = laporan.nama
        holder.binding.tvItemAlamat.text = laporan.alamat

        // Di dalam onBindViewHolder LaporanAdapter.kt
        holder.binding.tvItemStatus.text = laporan.status

        when (laporan.status) {
            "Diproses" -> {
                holder.binding.tvItemStatus.setTextColor(android.graphics.Color.BLUE)
                // Menambahkan ikon jam di sebelah kiri teks
                holder.binding.tvItemStatus.setCompoundDrawablesWithIntrinsicBounds(
                    android.R.drawable.ic_menu_recent_history, 0, 0, 0
                )
            }
            "Selesai" -> {
                holder.binding.tvItemStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"))
                holder.binding.tvItemStatus.setCompoundDrawablesWithIntrinsicBounds(
                    android.R.drawable.checkbox_on_background, 0, 0, 0
                )
            }
            "Ditolak" -> {
                holder.binding.tvItemStatus.setTextColor(android.graphics.Color.RED)
                holder.binding.tvItemStatus.setCompoundDrawablesWithIntrinsicBounds(
                    android.R.drawable.ic_delete, 0, 0, 0
                )
            }
            else -> {
                holder.binding.tvItemStatus.setTextColor(android.graphics.Color.GRAY)
                holder.binding.tvItemStatus.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            }
        }

// Memberikan jarak antara ikon dan teks
        holder.binding.tvItemStatus.compoundDrawablePadding = 8
        // Decode teks Base64 balik menjadi gambar
        try {
            val imageBytes = android.util.Base64.decode(laporan.fotoUrl, android.util.Base64.DEFAULT)
            Glide.with(holder.itemView.context)
                .asBitmap()
                .load(imageBytes)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(holder.binding.imgItemLaporan)
        } catch (e: Exception) {
            // Jika data lama masih berupa link internet (dummy), Glide akan tetap mencoba meload-nya
            Glide.with(holder.itemView.context)
                .load(laporan.fotoUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.binding.imgItemLaporan)
        }

        // Tambahkan ini di bagian paling bawah onBindViewHolder
        holder.itemView.setOnClickListener {
            val intent = android.content.Intent(holder.itemView.context, DetailLaporanActivity::class.java)
            intent.putExtra("ID_LAPORAN", laporan.id)
            intent.putExtra("NAMA", laporan.nama)
            intent.putExtra("ALAMAT", laporan.alamat)
            intent.putExtra("DESKRIPSI", laporan.deskripsi)
            intent.putExtra("FOTO", laporan.fotoUrl)
            intent.putExtra("STATUS", laporan.status)
            holder.itemView.context.startActivity(intent)
        }

    }

    override fun getItemCount(): Int = listLaporan.size
}