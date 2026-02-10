package com.example.lelangonline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.repository.AuthRepository
import com.example.lelangonline.databinding.ActivityLoginBinding
import com.example.lelangonline.ui.viewmodel.AuthViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: AuthViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        
        // Redirect if already logged in
        if (sessionManager.isLoggedIn()) {
            navigateToDashboard(sessionManager.getUserRole())
            return
        }

        val repository = AuthRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.loginResult.observe(this) { response ->
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                val user = response.body()?.data
                user?.let {
                    sessionManager.saveUserSession(it.idUser, it.username, it.namaLengkap, SessionManager.ROLE_MASYARAKAT)
                    navigateToDashboard(SessionManager.ROLE_MASYARAKAT)
                }
            } else {
                Toast.makeText(this, response?.body()?.message ?: "Login gagal. Periksa koneksi Anda.", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.adminLoginResult.observe(this) { response ->
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                val petugas = response.body()?.data
                petugas?.let {
                    val role = if (it.idLevel == 1) SessionManager.ROLE_ADMIN else SessionManager.ROLE_PETUGAS
                    sessionManager.saveUserSession(it.idPetugas, it.username, it.namaPetugas, role)
                    navigateToDashboard(role)
                }
            } else {
                Toast.makeText(this, response?.body()?.message ?: "Login petugas gagal. Akun tidak ditemukan.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                viewModel.login(mapOf("username" to username, "password" to password))
            } else {
                Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnAdminLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                viewModel.adminLogin(mapOf("username" to username, "password" to password))
            } else {
                Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun navigateToDashboard(role: String?) {
        val intent = if (role == SessionManager.ROLE_ADMIN || role == SessionManager.ROLE_PETUGAS) {
            Intent(this, AdminDashboardActivity::class.java)
        } else {
            Intent(this, AuctionListActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
