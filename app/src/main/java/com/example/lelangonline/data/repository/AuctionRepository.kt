package com.example.lelangonline.data.repository

import com.example.lelangonline.data.api.ApiService
import com.example.lelangonline.data.api.ApiResponse
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.data.model.Barang
import retrofit2.Response

class AuctionRepository(private val apiService: ApiService) {

    suspend fun getAuctions(): Response<ApiResponse<List<Lelang>>> {
        return apiService.getAuctions()
    }

    suspend fun getAuctionDetail(id: Int): Response<ApiResponse<Barang>> {
        return apiService.getAuctionDetail(id)
    }

    suspend fun getBarang(): Response<ApiResponse<List<Barang>>> {
        return apiService.getBarang()
    }

    suspend fun createItem(request: Map<String, String>): Response<ApiResponse<Barang>> {
        return apiService.createItem(request)
    }

    suspend fun updateItem(id: Int, request: Map<String, String>): Response<ApiResponse<Barang>> {
        return apiService.updateItem(id, request)
    }

    suspend fun deleteItem(id: Int): Response<ApiResponse<Void>> {
        return apiService.deleteItem(id)
    }

    suspend fun openAuction(request: Map<String, Int>): Response<ApiResponse<Lelang>> {
        return apiService.openAuction(request)
    }

    suspend fun closeAuction(request: Map<String, Int>): Response<ApiResponse<Lelang>> {
        return apiService.closeAuction(request)
    }
}
