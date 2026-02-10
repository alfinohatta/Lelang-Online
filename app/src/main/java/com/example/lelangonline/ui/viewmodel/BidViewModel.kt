package com.example.lelangonline.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lelangonline.data.api.ApiResponse
import com.example.lelangonline.data.model.HistoryLelang
import com.example.lelangonline.data.model.BidHistoryItem
import com.example.lelangonline.data.model.ActivityLog
import com.example.lelangonline.data.repository.BidRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class BidViewModel(private val repository: BidRepository) : ViewModel() {

    private val _bidResult = MutableLiveData<Response<ApiResponse<HistoryLelang>>>()
    val bidResult: LiveData<Response<ApiResponse<HistoryLelang>>> = _bidResult

    private val _myBids = MutableLiveData<Response<ApiResponse<List<BidHistoryItem>>>>()
    val myBids: LiveData<Response<ApiResponse<List<BidHistoryItem>>>> = _myBids

    private val _auctionBids = MutableLiveData<Response<ApiResponse<List<BidHistoryItem>>>>()
    val auctionBids: LiveData<Response<ApiResponse<List<BidHistoryItem>>>> = _auctionBids

    private val _notifications = MutableLiveData<Response<ApiResponse<List<ActivityLog>>>>()
    val notifications: LiveData<Response<ApiResponse<List<ActivityLog>>>> = _notifications

    fun placeBid(request: Map<String, Int>) {
        viewModelScope.launch {
            try {
                val response = repository.placeBid(request)
                _bidResult.value = response
            } catch (e: Exception) {
                _bidResult.value = null
            }
        }
    }

    fun getMyBids(idUser: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getMyBids(idUser)
                _myBids.value = response
            } catch (e: Exception) {
                _myBids.value = null
            }
        }
    }

    fun getAuctionBids(idLelang: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getAuctionBids(idLelang)
                _auctionBids.value = response
            } catch (e: Exception) {
                _auctionBids.value = null
            }
        }
    }

    fun getNotifications(idUser: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getNotifications(idUser)
                _notifications.value = response
            } catch (e: Exception) {
                _notifications.value = null
            }
        }
    }
}
