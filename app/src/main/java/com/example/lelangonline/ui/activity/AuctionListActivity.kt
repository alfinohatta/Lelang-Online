package com.example.lelangonline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.R
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityAuctionListBinding
import com.example.lelangonline.ui.adapter.AuctionAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class AuctionListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuctionListBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var adapter: AuctionAdapter
    private lateinit var sessionManager: SessionManager
    private var fullList: List<Lelang> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuctionListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupRecyclerView()
        setupBottomNav()
        setupObservers()
        setupListeners()
    }

    private fun setupRecyclerView() {
        adapter = AuctionAdapter(emptyList()) { lelang ->
            val intent = Intent(this, AuctionDetailActivity::class.java)
            intent.putExtra("ID_LELANG", lelang.idLelang)
            intent.putExtra("ID_BARANG", lelang.idBarang)
            intent.putExtra("HARGA_TERTINGGI", lelang.hargaAkhir ?: lelang.hargaAwal ?: 0)
            intent.putExtra("STATUS", lelang.status)
            startActivity(intent)
        }
        binding.rvAuctions.layoutManager = LinearLayoutManager(this)
        binding.rvAuctions.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.auctions.observe(this) { response ->
            binding.progressBar.visibility = View.GONE
            binding.swipeRefresh.isRefreshing = false
            if (response != null && response.isSuccessful) {
                fullList = response.body()?.data?.filter { it.status == "dibuka" } ?: emptyList()
                applyFilterAndSort()
            }
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener { viewModel.getAuctions() }
        
        // Advanced Feature: Real-time Search
        binding.toolbarAuctionList.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_logout) {
                logout()
                true
            } else false
        }

        // Sorting Trigger (Simulated via a long press on title or adding a button in layout)
        binding.toolbarAuctionList.setOnClickListener { showSortMenu(it) }
    }

    private fun showSortMenu(view: View) {
        val popup = PopupMenu(this, view)
        popup.menu.add("Harga Terendah")
        popup.menu.add("Harga Tertinggi")
        popup.menu.add("Nama A-Z")
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Harga Terendah" -> adapter.updateData(fullList.sortedBy { it.hargaAkhir ?: it.hargaAwal })
                "Harga Tertinggi" -> adapter.updateData(fullList.sortedByDescending { it.hargaAkhir ?: it.hargaAwal })
                "Nama A-Z" -> adapter.updateData(fullList.sortedBy { it.namaBarang })
            }
            true
        }
        popup.show()
    }

    private fun applyFilterAndSort() {
        adapter.updateData(fullList)
    }

    private fun setupBottomNav() {
        binding.bottomNavigation.selectedItemId = R.id.nav_lelang
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_lelang -> true
                R.id.nav_wins -> {
                    startActivity(Intent(this, WinnerActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_history -> {
                    startActivity(Intent(this, BidHistoryActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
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

    private fun logout() {
        sessionManager.logout()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        binding.progressBar.visibility = View.VISIBLE
        viewModel.getAuctions()
    }
}
