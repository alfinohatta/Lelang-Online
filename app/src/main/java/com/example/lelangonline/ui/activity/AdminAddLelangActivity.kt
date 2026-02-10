package com.example.lelangonline.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.Barang
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityAdminAddLelangBinding
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager
import java.text.SimpleDateFormat
import java.util.*

class AdminAddLelangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAddLelangBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var sessionManager: SessionManager
    private var listBarang: List<Barang> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminAddLelangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupObservers()
        setupListeners()

        viewModel.getBarang()
    }

    private fun setupObservers() {
        viewModel.barangList.observe(this) { response ->
            if (response.isSuccessful && response.body()?.success == true) {
                listBarang = response.body()?.data ?: emptyList()
                val adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    listBarang.map { it.namaBarang }
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spBarang.adapter = adapter
            }
        }

        viewModel.auctionActionResults.observe(this) { response ->
            binding.pbAddLelang.visibility = View.GONE
            if (response.isSuccessful && response.body()?.success == true) {
                Toast.makeText(this, "Lelang berhasil dibuka", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, response.body()?.message ?: "Gagal membuka lelang", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnSubmitLelang.setOnClickListener {
            val selectedPos = binding.spBarang.selectedItemPosition
            if (selectedPos != -1 && listBarang.isNotEmpty()) {
                val barang = listBarang[selectedPos]
                val idPetugas = sessionManager.getUserId()
                
                binding.pbAddLelang.visibility = View.VISIBLE
                // We use openAuction but since it's a new entry in tb_lelang, 
                // the backend API should handle creating the row if id_lelang is not provided or use a separate endpoint.
                // Based on blueprint API: /admin/open-auction takes Map<String, Int>
                // Usually this opens a NEW auction for a barang.
                viewModel.openAuction(barang.idBarang, idPetugas)
            }
        }
    }
}
