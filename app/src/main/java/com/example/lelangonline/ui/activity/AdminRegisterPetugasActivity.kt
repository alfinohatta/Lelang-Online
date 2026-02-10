package com.example.lelangonline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.lelangonline.R
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.repository.AuthRepository
import com.example.lelangonline.databinding.ActivityAdminRegisterPetugasBinding
import com.example.lelangonline.ui.viewmodel.AuthViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class AdminRegisterPetugasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminRegisterPetugasBinding
    private lateinit var viewModel: AuthViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminRegisterPetugasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarRegister)
        binding.toolbarRegister.setNavigationOnClickListener { finish() }

        sessionManager = SessionManager(this)
        val repository = AuthRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        setupBottomNav()
        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.adminRegisterResult.observe(this) { response ->
            binding.pbRegisterPetugas.visibility = View.GONE
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                Toast.makeText(this, "Petugas berhasil didaftarkan", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, AdminStaffListActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, response?.body()?.message ?: "Gagal mendaftarkan petugas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnDoRegisterPetugas.setOnClickListener {
            val nama = binding.etNamaPetugas.text.toString().trim()
            val username = binding.etUsernamePetugas.text.toString().trim()
            val password = binding.etPasswordPetugas.text.toString()
            
            val idLevel = if (binding.rbAdmin.isChecked) "1" else "2"

            if (nama.isNotEmpty() && username.isNotEmpty() && password.isNotEmpty()) {
                binding.pbRegisterPetugas.visibility = View.VISIBLE
                val request = mapOf(
                    "nama_petugas" to nama,
                    "username" to username,
                    "password" to password,
                    "id_level" to idLevel
                )
                viewModel.adminRegister(request)
            } else {
                Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupBottomNav() {
        // Map to Home since Register is not in Bottom Nav (limit 5 items)
        binding.bottomNavigationAdmin.selectedItemId = R.id.nav_admin_home
        binding.bottomNavigationAdmin.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_admin_home -> {
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_admin_barang -> {
                    startActivity(Intent(this, AdminBarangListActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_admin_audit -> {
                    startActivity(Intent(this, AdminAuditActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_admin_laporan -> {
                    startActivity(Intent(this, GenerateLaporanActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_admin_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
