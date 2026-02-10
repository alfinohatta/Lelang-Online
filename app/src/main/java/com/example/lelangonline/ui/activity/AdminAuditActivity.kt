package com.example.lelangonline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.R
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityAdminAuditBinding
import com.example.lelangonline.ui.adapter.ReportAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class AdminAuditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAuditBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminAuditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupRecyclerView()
        setupBottomNav()
        setupObservers()

        binding.pbAudit.visibility = View.VISIBLE
        viewModel.getAuctions()
    }

    private fun setupRecyclerView() {
        binding.rvAudit.layoutManager = LinearLayoutManager(this)
        binding.rvAudit.adapter = ReportAdapter(emptyList()) // Reusing ReportAdapter for consistency
    }

    private fun setupObservers() {
        viewModel.auctions.observe(this) { response ->
            binding.pbAudit.visibility = View.GONE
            if (response != null && response.isSuccessful) {
                (binding.rvAudit.adapter as ReportAdapter).updateData(response.body()?.data ?: emptyList())
            }
        }
    }

    private fun setupBottomNav() {
        binding.bottomNavigationAdmin.selectedItemId = R.id.nav_admin_audit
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
                R.id.nav_admin_audit -> true
                R.id.nav_admin_laporan -> {
                    startActivity(Intent(this, GenerateLaporanActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
