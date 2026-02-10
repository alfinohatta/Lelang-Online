package com.example.lelangonline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.R
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.repository.AuthRepository
import com.example.lelangonline.databinding.ActivityAdminStaffListBinding
import com.example.lelangonline.ui.adapter.StaffAdapter
import com.example.lelangonline.ui.viewmodel.AuthViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class AdminStaffListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminStaffListBinding
    private lateinit var viewModel: AuthViewModel
    private lateinit var adapter: StaffAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminStaffListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuthRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        setupRecyclerView()
        setupBottomNav()
        setupObservers()
        setupListeners()

        loadData()
    }

    private fun setupRecyclerView() {
        adapter = StaffAdapter(emptyList())
        binding.rvStaffList.layoutManager = LinearLayoutManager(this)
        binding.rvStaffList.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.staffList.observe(this) { response ->
            binding.pbStaff.visibility = View.GONE
            if (response != null && response.isSuccessful) {
                adapter.updateData(response.body()?.data ?: emptyList())
            } else {
                Toast.makeText(this, "Gagal memuat daftar petugas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.fabAddStaff.setOnClickListener {
            startActivity(Intent(this, AdminRegisterPetugasActivity::class.java))
        }
        
        binding.btnExportStaff.setOnClickListener {
            Toast.makeText(this, "Laporan staf sedang disiapkan (PDF)...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBottomNav() {
        // Staff list is part of the admin dashboard/home flow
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

    private fun loadData() {
        binding.pbStaff.visibility = View.VISIBLE
        viewModel.getStaff()
    }
}
