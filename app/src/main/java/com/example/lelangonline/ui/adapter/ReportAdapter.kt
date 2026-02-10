package com.example.lelangonline.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.databinding.ItemReportBinding

class ReportAdapter(private var reports: List<Lelang>) :
    RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

    inner class ReportViewHolder(private val binding: ItemReportBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(lelang: Lelang) {
            binding.tvReportId.text = "ID Lelang: #${lelang.idLelang}"
            binding.tvReportNama.text = lelang.namaBarang ?: "Barang #${lelang.idBarang}"
            binding.tvReportHarga.text = "Rp ${lelang.hargaAkhir ?: 0}"
            binding.tvReportPemenang.text = lelang.namaPemenang ?: "-"
            binding.tvReportTelp.text = lelang.telpPemenang ?: "-"
            binding.tvReportStatus.text = lelang.status.uppercase()
            
            if (lelang.status == "dibuka") {
                binding.tvReportStatus.setBackgroundColor(Color.parseColor("#4CAF50"))
            } else {
                binding.tvReportStatus.setBackgroundColor(Color.parseColor("#F44336"))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemReportBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        holder.bind(reports[position])
    }

    override fun getItemCount(): Int = reports.size

    fun updateData(newReports: List<Lelang>) {
        reports = newReports
        notifyDataSetChanged()
    }
}
