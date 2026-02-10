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
import com.example.lelangonline.databinding.ActivityWinnerBinding
import com.example.lelangonline.ui.adapter.AuctionAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class WinnerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWinnerBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var adapter: AuctionAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWinnerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupRecyclerView()
        setupBottomNav()
        setupObservers()

        loadData()
    }

    private fun setupRecyclerView() {
        adapter = AuctionAdapter(emptyList()) { lelang ->
            val intent = Intent(this, AuctionDetailActivity::class.java)
            intent.putExtra("ID_LELANG", lelang.idLelang)
            intent.putExtra("ID_BARANG", lelang.idBarang)
            intent.putExtra("STATUS", lelang.status)
            startActivity(intent)
        }
        binding.rvWinners.layoutManager = LinearLayoutManager(this)
        binding.rvWinners.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.auctions.observe(this) { response ->
            binding.pbWinners.visibility = View.GONE
            if (response != null && response.isSuccessful) {
                val myWins = response.body()?.data?.filter { 
                    it.status == "ditutup" && it.idUser == sessionManager.getUserId() 
                } ?: emptyList()
                
                adapter.updateData(myWins)
                binding.tvEmptyWinners.visibility = if (myWins.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun setupBottomNav() {
        binding.bottomNavigation.selectedItemId = R.id.nav_wins
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_lelang -> {
                    startActivity(Intent(this, AuctionListActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_wins -> true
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

    private fun loadData() {
        binding.pbWinners.visibility = View.VISIBLE
        viewModel.getAuctions()
    }
}
