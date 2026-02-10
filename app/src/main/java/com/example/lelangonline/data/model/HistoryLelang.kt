package com.example.lelangonline.data.model

import com.google.gson.annotations.SerializedName

data class HistoryLelang(
    @SerializedName("id_history") val idHistory: Int,
    @SerializedName("id_lelang") val idLelang: Int,
    @SerializedName("id_barang") val idBarang: Int,
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("penawaran_harga") val penawaranHarga: Int
)
