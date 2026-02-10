package com.example.lelangonline.data.model

import com.google.gson.annotations.SerializedName

data class Petugas(
    @SerializedName("id_petugas") val idPetugas: Int,
    @SerializedName("nama_petugas") val namaPetugas: String,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("id_level") val idLevel: Int
)
