package com.example.lelangonline.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lelangonline.data.model.Petugas
import com.example.lelangonline.databinding.ItemStaffBinding

class StaffAdapter(private var staffList: List<Petugas>) :
    RecyclerView.Adapter<StaffAdapter.StaffViewHolder>() {

    inner class StaffViewHolder(private val binding: ItemStaffBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(staff: Petugas) {
            binding.tvStaffName.text = staff.namaPetugas
            binding.tvStaffUsername.text = "@${staff.username}"
            val role = if (staff.idLevel == 1) "ADMINISTRATOR" else "PETUGAS"
            binding.tvStaffRole.text = role
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StaffViewHolder {
        val binding = ItemStaffBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StaffViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StaffViewHolder, position: Int) {
        holder.bind(staffList[position])
    }

    override fun getItemCount(): Int = staffList.size

    fun updateData(newList: List<Petugas>) {
        staffList = newList
        notifyDataSetChanged()
    }
}
