package com.example.lelangonline.ui.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.R
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.Barang
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityAdminBarangListBinding
import com.example.lelangonline.ui.adapter.BarangAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager

class AdminBarangListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBarangListBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var adapter: BarangAdapter
    private lateinit var sessionManager: SessionManager
    private var fullList: List<Barang> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBarangListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupListeners()
        setupSearch()
        setupBottomNav()
    }

    private fun setupBottomNav() {
        binding.bottomNavigationAdmin.selectedItemId = R.id.nav_admin_barang
        binding.bottomNavigationAdmin.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_admin_home -> {
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_admin_barang -> true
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
        adapter = BarangAdapter(
            items = emptyList(),
            onEditClick = { barang ->
                val intent = Intent(this, AdminManageBarangActivity::class.java)
                intent.putExtra("IS_EDIT", true)
                intent.putExtra("ID_BARANG", barang.idBarang)
                intent.putExtra("NAMA_BARANG", barang.namaBarang)
                intent.putExtra("HARGA_AWAL", barang.hargaAwal)
                intent.putExtra("DESKRIPSI", barang.deskripsiBarang)
                startActivity(intent)
            },
            onDeleteClick = { barang ->
                showDeleteConfirmation(barang.idBarang)
            },
            onPublishClick = { barang ->
                val intent = Intent(this, AdminAddLelangActivity::class.java)
                intent.putExtra("ID_BARANG", barang.idBarang)
                intent.putExtra("NAMA_BARANG", barang.namaBarang)
                startActivity(intent)
            }
        )
        binding.rvAdminBarang.layoutManager = LinearLayoutManager(this)
        binding.rvAdminBarang.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.barangList.observe(this) { response ->
            binding.pbAdminBarang.visibility = View.GONE
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                fullList = response.body()?.data ?: emptyList()
                filterData(binding.etSearch.text.toString())
            }
        }

        viewModel.deleteItemResult.observe(this) { response ->
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                Toast.makeText(this, "Barang dihapus", Toast.LENGTH_SHORT).show()
                loadData()
            }
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterData(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterData(query: String) {
        val filtered = if (query.isEmpty()) {
            fullList
        } else {
            fullList.filter { 
                it.namaBarang.contains(query, ignoreCase = true) || 
                it.deskripsiBarang.contains(query, ignoreCase = true) 
            }
        }
        adapter.updateData(filtered)
    }

    private fun showDeleteConfirmation(idBarang: Int) {
        AlertDialog.Builder(this)
            .setTitle("Hapus")
            .setMessage("Yakin hapus barang?")
            .setPositiveButton("Ya") { _, _ -> viewModel.deleteItem(idBarang) }
            .setNegativeButton("Tidak", null)
            .show()
    }
    
    private fun setupListeners() {
        binding.fabAddBarang.setOnClickListener {
            startActivity(Intent(this, AdminManageBarangActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        binding.pbAdminBarang.visibility = View.VISIBLE
        viewModel.getBarang()
    }
}
