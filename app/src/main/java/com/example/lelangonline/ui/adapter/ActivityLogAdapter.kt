package com.example.lelangonline.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lelangonline.data.model.ActivityLog
import com.example.lelangonline.databinding.ItemActivityLogBinding

class ActivityLogAdapter(private var logList: List<ActivityLog>) :
    RecyclerView.Adapter<ActivityLogAdapter.LogViewHolder>() {

    inner class LogViewHolder(private val binding: ItemActivityLogBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(log: ActivityLog) {
            binding.tvLogMessage.text = log.message
            binding.tvLogTime.text = log.tgl
            binding.tvLogType.text = log.type.uppercase()
            
            // Set badge color based on type
            val context = binding.root.context
            when (log.type.lowercase()) {
                "bid" -> binding.tvLogType.setBackgroundResource(com.example.lelangonline.R.drawable.bg_status_badge)
                "win" -> binding.tvLogType.setBackgroundResource(com.example.lelangonline.R.drawable.bg_status_badge)
                "status_change" -> binding.tvLogType.setBackgroundResource(com.example.lelangonline.R.drawable.bg_status_badge_red)
                else -> binding.tvLogType.setBackgroundResource(com.example.lelangonline.R.drawable.bg_status_badge)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemActivityLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(logList[position])
    }

    override fun getItemCount(): Int = logList.size

    fun updateData(newList: List<ActivityLog>) {
        logList = newList
        notifyDataSetChanged()
    }
}
