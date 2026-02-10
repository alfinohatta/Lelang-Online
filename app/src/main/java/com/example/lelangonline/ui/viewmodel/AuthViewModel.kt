package com.example.lelangonline.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lelangonline.data.api.ApiResponse
import com.example.lelangonline.data.model.Masyarakat
import com.example.lelangonline.data.model.Petugas
import com.example.lelangonline.data.repository.AuthRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginResult = MutableLiveData<Response<ApiResponse<Masyarakat>>>()
    val loginResult: LiveData<Response<ApiResponse<Masyarakat>>> = _loginResult

    private val _registerResult = MutableLiveData<Response<ApiResponse<Masyarakat>>>()
    val registerResult: LiveData<Response<ApiResponse<Masyarakat>>> = _registerResult

    private val _adminLoginResult = MutableLiveData<Response<ApiResponse<Petugas>>>()
    val adminLoginResult: LiveData<Response<ApiResponse<Petugas>>> = _adminLoginResult

    private val _adminRegisterResult = MutableLiveData<Response<ApiResponse<Petugas>>>()
    val adminRegisterResult: LiveData<Response<ApiResponse<Petugas>>> = _adminRegisterResult

    private val _staffList = MutableLiveData<Response<ApiResponse<List<Petugas>>>>()
    val staffList: LiveData<Response<ApiResponse<List<Petugas>>>> = _staffList

    fun login(request: Map<String, String>) {
        viewModelScope.launch {
            try {
                val response = repository.login(request)
                _loginResult.value = response
            } catch (e: Exception) {
                _loginResult.value = null
            }
        }
    }

    fun register(request: Map<String, String>) {
        viewModelScope.launch {
            try {
                val response = repository.register(request)
                _registerResult.value = response
            } catch (e: Exception) {
                _registerResult.value = null
            }
        }
    }

    fun adminLogin(request: Map<String, String>) {
        viewModelScope.launch {
            try {
                val response = repository.adminLogin(request)
                _adminLoginResult.value = response
            } catch (e: Exception) {
                _adminLoginResult.value = null
            }
        }
    }

    fun adminRegister(request: Map<String, String>) {
        viewModelScope.launch {
            try {
                val response = repository.adminRegister(request)
                _adminRegisterResult.value = response
            } catch (e: Exception) {
                _adminRegisterResult.value = null
            }
        }
    }

    fun getStaff() {
        viewModelScope.launch {
            try {
                val response = repository.getStaff()
                _staffList.value = response
            } catch (e: Exception) {
                _staffList.value = null
            }
        }
    }
}
