package com.example.lelangonline.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lelangonline.data.model.BidHistoryItem
import com.example.lelangonline.databinding.ItemHistoryBinding

class BidHistoryAdapter(private var historyList: List<BidHistoryItem>) :
    RecyclerView.Adapter<BidHistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(private val binding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(history: BidHistoryItem) {
            binding.tvHistoryItemName.text = history.namaBarang
            binding.tvHistoryBidAmount.text = "Tawaran Anda: Rp ${history.penawaranHarga}"
            
            // Logika Penentuan Status Pemenang (Inovasi/Kreativitas)
            if (history.hargaAkhir != null && history.penawaranHarga >= history.hargaAkhir) {
                if (history.status == "ditutup") {
                    binding.tvWinnerStatus.text = "MENANG"
                    binding.tvWinnerStatus.setTextColor(Color.parseColor("#4CAF50")) // Green
                } else {
                    binding.tvWinnerStatus.text = "Tertinggi (Calon Pemenang)"
                    binding.tvWinnerStatus.setTextColor(Color.parseColor("#2196F3")) // Blue
                }
            } else {
                binding.tvWinnerStatus.text = "Tawaran Terlampaui"
                binding.tvWinnerStatus.setTextColor(Color.RED)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(historyList[position])
    }

    override fun getItemCount(): Int = historyList.size

    fun updateData(newHistory: List<BidHistoryItem>) {
        historyList = newHistory
        notifyDataSetChanged()
    }
}
