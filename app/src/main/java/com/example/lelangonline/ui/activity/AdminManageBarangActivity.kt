package com.example.lelangonline.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityAdminManageBarangBinding
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

class AdminManageBarangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminManageBarangBinding
    private lateinit var viewModel: AuctionViewModel
    private var isEditMode = false
    private var idBarang: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminManageBarangBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        checkIntent()
        setupObservers()
        setupListeners()
    }

    private fun checkIntent() {
        isEditMode = intent.getBooleanExtra("IS_EDIT", false)
        if (isEditMode) {
            idBarang = intent.getIntExtra("ID_BARANG", -1)
            binding.etNamaBarang.setText(intent.getStringExtra("NAMA_BARANG"))
            binding.etHargaAwal.setText(intent.getIntExtra("HARGA_AWAL", 0).toString())
            binding.etDeskripsiBarang.setText(intent.getStringExtra("DESKRIPSI"))
            supportActionBar?.title = "Edit Barang"
        } else {
            supportActionBar?.title = "Tambah Barang"
        }
    }

    private fun setupObservers() {
        viewModel.createItemResult.observe(this) { response ->
            binding.pbManageBarang.visibility = View.GONE
            if (response.isSuccessful && response.body()?.success == true) {
                Toast.makeText(this, "Barang berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, response.body()?.message ?: "Gagal menambah barang", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.updateItemResult.observe(this) { response ->
            binding.pbManageBarang.visibility = View.GONE
            if (response.isSuccessful && response.body()?.success == true) {
                Toast.makeText(this, "Barang berhasil diperbarui", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, response.body()?.message ?: "Gagal memperbarui barang", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnSaveBarang.setOnClickListener {
            val nama = binding.etNamaBarang.text.toString().trim()
            val harga = binding.etHargaAwal.text.toString().trim()
            val deskripsi = binding.etDeskripsiBarang.text.toString().trim()
            val tgl = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            if (nama.isNotEmpty() && harga.isNotEmpty() && deskripsi.isNotEmpty()) {
                binding.pbManageBarang.visibility = View.VISIBLE
                val request = mapOf(
                    "nama_barang" to nama,
                    "tgl" to tgl,
                    "harga_awal" to harga,
                    "deskripsi_barang" to deskripsi
                )
                
                if (isEditMode) {
                    viewModel.updateItem(idBarang, request)
                } else {
                    viewModel.createItem(request)
                }
            } else {
                Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
