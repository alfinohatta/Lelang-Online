package com.example.lelangonline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityWatchlistBinding
import com.example.lelangonline.ui.adapter.AuctionAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class WatchlistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWatchlistBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var adapter: AuctionAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWatchlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarWatchlist)
        binding.toolbarWatchlist.setNavigationOnClickListener { finish() }

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupRecyclerView()
        setupObservers()

        val userId = sessionManager.getUserId()
        if (userId != -1) {
            binding.pbWatchlist.visibility = View.VISIBLE
            // Implementation note: In a real app, we'd have a specific getWatchlist method in ViewModel
            // For now, we reuse getAuctions or specific logic if available
            viewModel.getAuctions() 
        }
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
        binding.rvWatchlist.layoutManager = LinearLayoutManager(this)
        binding.rvWatchlist.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.auctions.observe(this) { response ->
            binding.pbWatchlist.visibility = View.GONE
            if (response != null && response.isSuccessful) {
                val data = response.body()?.data ?: emptyList()
                adapter.updateData(data)
                binding.tvEmptyWatchlist.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }
}
