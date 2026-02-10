package com.example.lelangonline.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lelangonline.data.repository.AuthRepository
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.data.repository.BidRepository

class ViewModelFactory(private val repository: Any) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository as AuthRepository) as T
        }
        if (modelClass.isAssignableFrom(AuctionViewModel::class.java)) {
            return AuctionViewModel(repository as AuctionRepository) as T
        }
        if (modelClass.isAssignableFrom(BidViewModel::class.java)) {
            return BidViewModel(repository as BidRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
