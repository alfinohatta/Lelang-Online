package com.example.lelangonline.data.repository

import com.example.lelangonline.data.api.ApiService
import com.example.lelangonline.data.api.ApiResponse
import com.example.lelangonline.data.model.Masyarakat
import com.example.lelangonline.data.model.Petugas
import retrofit2.Response

class AuthRepository(private val apiService: ApiService) {

    suspend fun register(request: Map<String, String>): Response<ApiResponse<Masyarakat>> {
        return apiService.register(request)
    }

    suspend fun login(request: Map<String, String>): Response<ApiResponse<Masyarakat>> {
        return apiService.login(request)
    }

    suspend fun adminLogin(request: Map<String, String>): Response<ApiResponse<Petugas>> {
        return apiService.adminLogin(request)
    }

    suspend fun adminRegister(request: Map<String, String>): Response<ApiResponse<Petugas>> {
        return apiService.adminRegister(request)
    }

    suspend fun getStaff(): Response<ApiResponse<List<Petugas>>> {
        return apiService.getStaff()
    }
}
