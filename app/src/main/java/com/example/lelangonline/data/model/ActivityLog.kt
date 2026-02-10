package com.example.lelangonline.data.model

import com.google.gson.annotations.SerializedName

data class ActivityLog(
    @SerializedName("id_log") val idLog: Int,
    @SerializedName("message") val message: String,
    @SerializedName("tgl") val tgl: String,
    @SerializedName("type") val type: String // e.g., "bid", "status_change", "win"
)
