package com.example.lelangonline.ui.activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.repository.AuthRepository
import com.example.lelangonline.databinding.ActivityRegisterBinding
import com.example.lelangonline.ui.viewmodel.AuthViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = AuthRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.registerResult.observe(this) { response ->
            if (response.isSuccessful && response.body()?.success == true) {
                Toast.makeText(this, "Registrasi berhasil, silakan login", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, response.body()?.message ?: "Registrasi gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val nama = binding.etNamaLengkap.text.toString().trim()
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val telp = binding.etTelp.text.toString().trim()

            if (nama.isEmpty() || username.isEmpty() || password.isEmpty() || telp.isEmpty()) {
                Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (telp.length < 10) {
                Toast.makeText(this, "Nomor telepon tidak valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = mapOf(
                "nama_lengkap" to nama,
                "username" to username,
                "password" to password,
                "telp" to telp
            )
            viewModel.register(request)
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }
}
