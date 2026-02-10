package com.example.lelangonline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.R
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityAdminBulkDashboardBinding
import com.example.lelangonline.ui.adapter.BulkBarangAdapter
import com.example.lelangonline.ui.adapter.ManageLelangAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.tabs.TabLayout
import java.text.SimpleDateFormat
import java.util.*

class AdminBulkDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBulkDashboardBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var monitorAdapter: ManageLelangAdapter
    private lateinit var bulkAdapter: BulkBarangAdapter
    private lateinit var sessionManager: SessionManager
    
    private val handler = Handler(Looper.getMainLooper())
    private val refreshRunnable = object : Runnable {
        override fun run() {
            viewModel.getAuctions()
            handler.postDelayed(this, 5000) 
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBulkDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupTabs()
        setupRecyclerViews()
        setupObservers()
        setupBottomNav()
        setupListeners()
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        binding.layoutMonitoring.visibility = View.VISIBLE
                        binding.layoutBulkPublish.visibility = View.GONE
                        startRealTimeMonitoring()
                    }
                    1 -> {
                        binding.layoutMonitoring.visibility = View.GONE
                        binding.layoutBulkPublish.visibility = View.VISIBLE
                        stopRealTimeMonitoring()
                        viewModel.getBarang()
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupRecyclerViews() {
        monitorAdapter = ManageLelangAdapter(emptyList())
        binding.rvMonitor.layoutManager = LinearLayoutManager(this)
        binding.rvMonitor.adapter = monitorAdapter
        
        bulkAdapter = BulkBarangAdapter(emptyList()) { _, _ -> }
        binding.rvBulkSelect.layoutManager = LinearLayoutManager(this)
        binding.rvBulkSelect.adapter = bulkAdapter
    }

    private fun setupObservers() {
        viewModel.auctions.observe(this) { response ->
            binding.pbBulk.visibility = View.GONE
            if (response?.isSuccessful == true) {
                val list = response.body()?.data ?: emptyList()
                monitorAdapter.updateData(list)
                detectAnomalies(list)
            }
        }

        viewModel.barangList.observe(this) { response ->
            if (response?.isSuccessful == true) {
                bulkAdapter.updateData(response.body()?.data ?: emptyList())
            }
        }
    }

    private fun detectAnomalies(list: List<Lelang>) {
        val anomalies = list.filter { 
            val price = it.hargaAkhir ?: 0
            val startPrice = it.hargaAwal ?: 0
            price > (startPrice * 3) // Anomaly if price jumps > 300%
        }
        
        if (anomalies.isNotEmpty()) {
            Toast.makeText(this, "⚠️ TERDETEKSI ${anomalies.size} ANOMALI BIDDING!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupListeners() {
        binding.btnSchedulePublish.setOnClickListener {
            val selectedIds = bulkAdapter.getSelectedIds()
            if (selectedIds.isEmpty()) {
                Toast.makeText(this, "Pilih minimal 1 barang", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Jadwalkan ${selectedIds.size} Barang")
                .build()
            
            datePicker.addOnPositiveButtonClickListener { selection ->
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(selection))
                Toast.makeText(this, "Batch publish ${selectedIds.size} barang dijadwalkan untuk $date!", Toast.LENGTH_LONG).show()
            }
            datePicker.show(supportFragmentManager, "BULK_PUBLISH")
        }
    }

    private fun startRealTimeMonitoring() {
        handler.post(refreshRunnable)
    }

    private fun stopRealTimeMonitoring() {
        handler.removeCallbacks(refreshRunnable)
    }

    private fun setupBottomNav() {
        binding.bottomNavigationAdmin.selectedItemId = R.id.nav_admin_home
        binding.bottomNavigationAdmin.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_admin_home -> {
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_admin_barang -> {
                    startActivity(Intent(this, AdminBarangListActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (binding.tabLayout.selectedTabPosition == 0) startRealTimeMonitoring()
    }

    override fun onPause() {
        super.onPause()
        stopRealTimeMonitoring()
    }
}
