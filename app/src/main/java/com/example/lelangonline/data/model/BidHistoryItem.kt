package com.example.lelangonline.data.model

import com.google.gson.annotations.SerializedName

data class BidHistoryItem(
    @SerializedName("nama_barang") val namaBarang: String? = null,
    @SerializedName("penawaran_harga") val penawaranHarga: Int,
    @SerializedName("harga_akhir") val hargaAkhir: Int? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("nama_lengkap") val namaUser: String? = null, // Penawar
    @SerializedName("tgl_bid") val tglBid: String? = null
)
