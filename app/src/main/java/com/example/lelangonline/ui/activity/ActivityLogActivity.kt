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
import com.example.lelangonline.data.repository.BidRepository
import com.example.lelangonline.databinding.ActivityActivityLogBinding
import com.example.lelangonline.ui.adapter.ActivityLogAdapter
import com.example.lelangonline.ui.viewmodel.BidViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class ActivityLogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActivityLogBinding
    private lateinit var viewModel: BidViewModel
    private lateinit var adapter: ActivityLogAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActivityLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = BidRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[BidViewModel::class.java]

        setupRecyclerView()
        setupBottomNav()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = ActivityLogAdapter(emptyList())
        binding.rvActivityLogs.layoutManager = LinearLayoutManager(this)
        binding.rvActivityLogs.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.notifications.observe(this) { response ->
            binding.pbLogs.visibility = View.GONE
            if (response != null && response.isSuccessful) {
                val logs = response.body()?.data ?: emptyList()
                adapter.updateData(logs)
                if (logs.isEmpty()) {
                    Toast.makeText(this, "Tidak ada aktivitas terbaru", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Gagal mengambil data aktivitas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupBottomNav() {
        val role = sessionManager.getUserRole()
        if (role == SessionManager.ROLE_ADMIN || role == SessionManager.ROLE_PETUGAS) {
            setupAdminNav()
        } else {
            setupUserNav()
        }
    }

    private fun setupUserNav() {
        binding.bottomNavigation.menu.clear()
        binding.bottomNavigation.inflateMenu(R.menu.bottom_nav_masyarakat)
        binding.bottomNavigation.selectedItemId = R.id.nav_logs
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_lelang -> {
                    startActivity(Intent(this, AuctionListActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_wins -> {
                    startActivity(Intent(this, WinnerActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_logs -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupAdminNav() {
        binding.bottomNavigation.menu.clear()
        binding.bottomNavigation.inflateMenu(R.menu.bottom_nav_admin)
        // Map to Audit menu as it represents monitoring/logs in current 5-item set
        binding.bottomNavigation.selectedItemId = R.id.nav_admin_audit
        binding.bottomNavigation.setOnItemSelectedListener { item ->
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
        binding.pbLogs.visibility = View.VISIBLE
        viewModel.getNotifications(sessionManager.getUserId())
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}
