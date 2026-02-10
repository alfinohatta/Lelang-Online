package com.example.lelangonline.ui.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.databinding.ItemManageLelangBinding
import com.example.lelangonline.ui.activity.AuctionAnalyticsActivity

class ManageLelangAdapter(
    private var auctions: List<Lelang>,
    private val onOpenClick: ((Lelang) -> Unit)? = null,
    private val onCloseClick: ((Lelang) -> Unit)? = null
) : RecyclerView.Adapter<ManageLelangAdapter.ManageViewHolder>() {

    inner class ManageViewHolder(private val binding: ItemManageLelangBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(lelang: Lelang) {
            binding.tvManageItemName.text = lelang.namaBarang ?: "Barang #${lelang.idBarang}"
            
            val currentPrice = lelang.hargaAkhir ?: lelang.hargaAwal ?: 0
            binding.tvManageHarga.text = "Harga Saat Ini: Rp $currentPrice"
            
            val winnerInfo = lelang.namaPemenang ?: "Belum ada penawar"
            binding.tvManageWinner.text = "Pemenang: $winnerInfo"
            
            binding.tvManageStatus.text = "Status: ${lelang.status.uppercase()}"

            // Post-Auction Analytics Trigger
            if (lelang.status == "ditutup") {
                binding.btnViewAnalytics.visibility = View.VISIBLE
                binding.btnViewAnalytics.setOnClickListener {
                    val intent = Intent(it.context, AuctionAnalyticsActivity::class.java)
                    intent.putExtra("ID_LELANG", lelang.idLelang)
                    intent.putExtra("NAMA_BARANG", lelang.namaBarang)
                    it.context.startActivity(intent)
                }
            } else {
                binding.btnViewAnalytics.visibility = View.GONE
            }

            if (onOpenClick == null && onCloseClick == null) {
                binding.layoutActions.visibility = View.GONE
            } else {
                binding.layoutActions.visibility = View.VISIBLE
                binding.btnOpenLelang.isEnabled = lelang.status != "dibuka"
                binding.btnCloseLelang.isEnabled = lelang.status == "dibuka"

                binding.btnOpenLelang.setOnClickListener { onOpenClick?.invoke(lelang) }
                binding.btnCloseLelang.setOnClickListener { onCloseClick?.invoke(lelang) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManageViewHolder {
        val binding = ItemManageLelangBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ManageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ManageViewHolder, position: Int) {
        holder.bind(auctions[position])
    }

    override fun getItemCount(): Int = auctions.size

    fun updateData(newAuctions: List<Lelang>) {
        auctions = newAuctions
        notifyDataSetChanged()
    }
}
