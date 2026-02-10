package com.example.lelangonline.data.repository

import com.example.lelangonline.data.api.ApiService
import com.example.lelangonline.data.api.ApiResponse
import com.example.lelangonline.data.model.HistoryLelang
import com.example.lelangonline.data.model.BidHistoryItem
import com.example.lelangonline.data.model.ActivityLog
import retrofit2.Response

class BidRepository(private val apiService: ApiService) {

    suspend fun placeBid(request: Map<String, Int>): Response<ApiResponse<HistoryLelang>> {
        return apiService.placeBid(request)
    }

    suspend fun getMyBids(idUser: Int): Response<ApiResponse<List<BidHistoryItem>>> {
        return apiService.getMyBids(idUser)
    }

    suspend fun getAuctionBids(idLelang: Int): Response<ApiResponse<List<BidHistoryItem>>> {
        return apiService.getAuctionBids(idLelang)
    }

    suspend fun getNotifications(idUser: Int): Response<ApiResponse<List<ActivityLog>>> {
        return apiService.getNotifications(idUser)
    }
}
