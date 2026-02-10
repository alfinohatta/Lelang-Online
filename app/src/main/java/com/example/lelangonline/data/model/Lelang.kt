package com.example.lelangonline.data.model

import com.google.gson.annotations.SerializedName

data class Lelang(
    @SerializedName("id_lelang") val idLelang: Int,
    @SerializedName("id_barang") val idBarang: Int,
    @SerializedName("tgl_lelang") val tglLelang: String,
    @SerializedName("tgl_akhir") val tglAkhir: String? = null, // Produksi: Waktu berakhir lelang
    @SerializedName("harga_akhir") val hargaAkhir: Int?,
    @SerializedName("id_user") val idUser: Int?,
    @SerializedName("id_petugas") val idPetugas: Int,
    @SerializedName("status") val status: String,
    
    // Field tambahan untuk Join (Sesuai kreativitas pengembangan UKK)
    @SerializedName("nama_barang") val namaBarang: String? = null,
    @SerializedName("harga_awal") val hargaAwal: Int? = null,
    @SerializedName("nama_lengkap") val namaPemenang: String? = null,
    @SerializedName("telp") val telpPemenang: String? = null
)
