package com.example.lelangonline.data.model

import com.google.gson.annotations.SerializedName

data class Masyarakat(
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("telp") val telp: String
)
