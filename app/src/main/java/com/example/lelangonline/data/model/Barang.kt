package com.example.lelangonline.data.model

import com.google.gson.annotations.SerializedName

data class Barang(
    @SerializedName("id_barang") val idBarang: Int,
    @SerializedName("nama_barang") val namaBarang: String,
    @SerializedName("tgl") val tgl: String,
    @SerializedName("harga_awal") val hargaAwal: Int,
    @SerializedName("deskripsi_barang") val deskripsiBarang: String
)
