package com.example.lelangonline.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lelangonline.data.api.ApiResponse
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.data.model.Barang
import com.example.lelangonline.data.repository.AuctionRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class AuctionViewModel(private val repository: AuctionRepository) : ViewModel() {

    private val _auctions = MutableLiveData<Response<ApiResponse<List<Lelang>>>>()
    val auctions: LiveData<Response<ApiResponse<List<Lelang>>>> = _auctions

    private val _auctionDetail = MutableLiveData<Response<ApiResponse<Barang>>>()
    val auctionDetail: LiveData<Response<ApiResponse<Barang>>> = _auctionDetail

    private val _barangList = MutableLiveData<Response<ApiResponse<List<Barang>>>>()
    val barangList: LiveData<Response<ApiResponse<List<Barang>>>> = _barangList

    private val _createItemResult = MutableLiveData<Response<ApiResponse<Barang>>>()
    val createItemResult: LiveData<Response<ApiResponse<Barang>>> = _createItemResult

    private val _updateItemResult = MutableLiveData<Response<ApiResponse<Barang>>>()
    val updateItemResult: LiveData<Response<ApiResponse<Barang>>> = _updateItemResult

    private val _deleteItemResult = MutableLiveData<Response<ApiResponse<Void>>>()
    val deleteItemResult: LiveData<Response<ApiResponse<Void>>> = _deleteItemResult

    private val _auctionActionResults = MutableLiveData<Response<ApiResponse<Lelang>>>()
    val auctionActionResults: LiveData<Response<ApiResponse<Lelang>>> = _auctionActionResults

    fun getAuctions() {
        viewModelScope.launch {
            try {
                val response = repository.getAuctions()
                _auctions.postValue(response)
            } catch (e: Exception) {
                // Set empty/error response to stop progress bar
                _auctions.postValue(null)
            }
        }
    }

    fun getAuctionDetail(id: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getAuctionDetail(id)
                _auctionDetail.postValue(response)
            } catch (e: Exception) {
                _auctionDetail.postValue(null)
            }
        }
    }

    fun getBarang() {
        viewModelScope.launch {
            try {
                val response = repository.getBarang()
                _barangList.postValue(response)
            } catch (e: Exception) {
                _barangList.postValue(null)
            }
        }
    }

    fun createItem(request: Map<String, String>) {
        viewModelScope.launch {
            try {
                val response = repository.createItem(request)
                _createItemResult.postValue(response)
            } catch (e: Exception) {
                _createItemResult.postValue(null)
            }
        }
    }

    fun updateItem(id: Int, request: Map<String, String>) {
        viewModelScope.launch {
            try {
                val response = repository.updateItem(id, request)
                _updateItemResult.postValue(response)
            } catch (e: Exception) {
                _updateItemResult.postValue(null)
            }
        }
    }

    fun deleteItem(id: Int) {
        viewModelScope.launch {
            try {
                val response = repository.deleteItem(id)
                _deleteItemResult.postValue(response)
            } catch (e: Exception) {
                _deleteItemResult.postValue(null)
            }
        }
    }

    fun openAuction(idBarang: Int, idPetugas: Int) {
        viewModelScope.launch {
            try {
                val response = repository.openAuction(mapOf(
                    "id_barang" to idBarang, 
                    "id_petugas" to idPetugas
                ))
                _auctionActionResults.postValue(response)
            } catch (e: Exception) {
                _auctionActionResults.postValue(null)
            }
        }
    }

    fun closeAuction(idLelang: Int) {
        viewModelScope.launch {
            try {
                val response = repository.closeAuction(mapOf("id_lelang" to idLelang))
                _auctionActionResults.postValue(response)
            } catch (e: Exception) {
                _auctionActionResults.postValue(null)
            }
        }
    }
}
