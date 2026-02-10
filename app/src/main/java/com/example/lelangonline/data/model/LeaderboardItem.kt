package com.example.lelangonline.data.model

import com.google.gson.annotations.SerializedName

data class LeaderboardItem(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("total_menang") val totalMenang: Int,
    @SerializedName("total_bid") val totalBid: Int
)
