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
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityAdminManageLelangBinding
import com.example.lelangonline.ui.adapter.ManageLelangAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class AdminManageLelangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminManageLelangBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var adapter: ManageLelangAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminManageLelangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupListeners()
        setupBottomNav()
    }

    private fun setupBottomNav() {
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

    private fun setupRecyclerView() {
        adapter = ManageLelangAdapter(
            emptyList(),
            onOpenClick = { lelang ->
                viewModel.openAuction(lelang.idLelang, sessionManager.getUserId())
            },
            onCloseClick = { lelang ->
                viewModel.closeAuction(lelang.idLelang)
            }
        )
        binding.rvManageLelang.layoutManager = LinearLayoutManager(this)
        binding.rvManageLelang.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.auctions.observe(this) { response ->
            binding.pbManageLelang.visibility = View.GONE
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                adapter.updateData(response.body()?.data ?: emptyList())
            }
        }

        viewModel.auctionActionResults.observe(this) { response ->
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                Toast.makeText(this, "Status lelang diperbarui", Toast.LENGTH_SHORT).show()
                viewModel.getAuctions()
            }
        }
    }

    private fun setupListeners() {
        binding.fabAddLelang.setOnClickListener {
            startActivity(Intent(this, AdminAddLelangActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        binding.pbManageLelang.visibility = View.VISIBLE
        viewModel.getAuctions()
    }
}
