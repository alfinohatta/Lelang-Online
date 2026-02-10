package com.example.lelangonline.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lelangonline.data.model.Barang
import com.example.lelangonline.databinding.ItemBarangBinding

class BarangAdapter(
    private var items: List<Barang>,
    private val onEditClick: (Barang) -> Unit,
    private val onDeleteClick: (Barang) -> Unit,
    private val onPublishClick: (Barang) -> Unit
) : RecyclerView.Adapter<BarangAdapter.BarangViewHolder>() {

    inner class BarangViewHolder(private val binding: ItemBarangBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(barang: Barang) {
            binding.tvBarangNama.text = barang.namaBarang
            binding.tvBarangHargaAwal.text = "Harga Awal: Rp ${barang.hargaAwal}"
            binding.tvBarangDeskripsi.text = barang.deskripsiBarang
            
            binding.btnEditBarang.setOnClickListener { onEditClick(barang) }
            binding.btnDeleteBarang.setOnClickListener { onDeleteClick(barang) }
            binding.btnPublish.setOnClickListener { onPublishClick(barang) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val binding = ItemBarangBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BarangViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Barang>) {
        items = newItems
        notifyDataSetChanged()
    }
}
