package com.example.lelangonline.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lelangonline.data.model.Barang
import com.example.lelangonline.databinding.ItemBarangBinding
import android.graphics.Color

class BulkBarangAdapter(
    private var items: List<Barang>,
    private val onItemSelected: (Barang, Boolean) -> Unit
) : RecyclerView.Adapter<BulkBarangAdapter.BulkViewHolder>() {

    private val selectedItems = mutableSetOf<Int>()

    inner class BulkViewHolder(private val binding: ItemBarangBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(barang: Barang) {
            binding.tvBarangNama.text = barang.namaBarang
            binding.tvBarangHargaAwal.text = "Harga Awal: Rp ${barang.hargaAwal}"
            binding.tvBarangDeskripsi.text = barang.deskripsiBarang
            
            // UI feedback for selection
            if (selectedItems.contains(barang.idBarang)) {
                binding.root.setCardBackgroundColor(Color.parseColor("#E3F2FD"))
                binding.root.strokeWidth = 4
            } else {
                binding.root.setCardBackgroundColor(Color.WHITE)
                binding.root.strokeWidth = 0
            }

            binding.root.setOnClickListener {
                val isSelected = selectedItems.contains(barang.idBarang)
                if (isSelected) {
                    selectedItems.remove(barang.idBarang)
                } else {
                    selectedItems.add(barang.idBarang)
                }
                onItemSelected(barang, !isSelected)
                notifyItemChanged(adapterPosition)
            }

            // Hide action buttons for bulk selection mode
            binding.btnEditBarang.visibility = android.view.View.GONE
            binding.btnDeleteBarang.visibility = android.view.View.GONE
            binding.btnPublish.visibility = android.view.View.GONE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BulkViewHolder {
        val binding = ItemBarangBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BulkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BulkViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Barang>) {
        items = newItems
        notifyDataSetChanged()
    }
    
    fun getSelectedIds(): List<Int> = selectedItems.toList()
}
