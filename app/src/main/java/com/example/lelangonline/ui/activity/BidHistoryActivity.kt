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
import com.example.lelangonline.databinding.ActivityBidHistoryBinding
import com.example.lelangonline.ui.adapter.BidHistoryAdapter
import com.example.lelangonline.ui.viewmodel.BidViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class BidHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBidHistoryBinding
    private lateinit var viewModel: BidViewModel
    private lateinit var adapter: BidHistoryAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBidHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = BidRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[BidViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupBottomNav()

        val userId = sessionManager.getUserId()
        if (userId != -1) {
            binding.pbBidHistory.visibility = View.VISIBLE
            viewModel.getMyBids(userId)
        }
    }

    private fun setupBottomNav() {
        binding.bottomNavigation.selectedItemId = R.id.nav_history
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
                R.id.nav_history -> true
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

    private fun setupRecyclerView() {
        adapter = BidHistoryAdapter(emptyList())
        binding.rvBidHistory.layoutManager = LinearLayoutManager(this)
        binding.rvBidHistory.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.myBids.observe(this) { response ->
            binding.pbBidHistory.visibility = View.GONE
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                adapter.updateData(response.body()?.data ?: emptyList())
            } else {
                Toast.makeText(this, "Gagal memuat histori penawaran", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
