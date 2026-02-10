package com.example.lelangonline.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.databinding.ItemAuctionBinding

class AuctionAdapter(
    private var auctions: List<Lelang>,
    private val onItemClick: (Lelang) -> Unit
) : RecyclerView.Adapter<AuctionAdapter.AuctionViewHolder>() {

    inner class AuctionViewHolder(private val binding: ItemAuctionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(lelang: Lelang) {
            // Tampilkan Nama Barang hasil Join (jika ada), jika tidak gunakan ID
            binding.tvNamaBarang.text = lelang.namaBarang ?: "Lelang Barang #${lelang.idBarang}"
            binding.tvHargaAkhir.text = "Harga Tertinggi: Rp ${lelang.hargaAkhir ?: lelang.hargaAwal ?: 0}"
            binding.tvStatus.text = "Status: ${lelang.status.uppercase()}"
            
            binding.btnDetail.setOnClickListener {
                onItemClick(lelang)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AuctionViewHolder {
        val binding = ItemAuctionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AuctionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AuctionViewHolder, position: Int) {
        holder.bind(auctions[position])
    }

    override fun getItemCount(): Int = auctions.size

    fun updateData(newAuctions: List<Lelang>) {
        auctions = newAuctions
        notifyDataSetChanged()
    }
}
