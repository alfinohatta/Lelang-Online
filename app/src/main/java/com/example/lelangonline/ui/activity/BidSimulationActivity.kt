package com.example.lelangonline.ui.activity

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.BidHistoryItem
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityBidSimulationBinding
import com.example.lelangonline.ui.adapter.BidHistoryAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.text.NumberFormat
import java.util.*

class BidSimulationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBidSimulationBinding
    private lateinit var adapter: BidHistoryAdapter
    private lateinit var auctionViewModel: AuctionViewModel
    
    private var currentSimPrice = 0
    private var selectedItemName = "Pilih Item"
    private val simLogs = mutableListOf<BidHistoryItem>()
    private val chartEntries = mutableListOf<Entry>()
    private var closedAuctions = listOf<Lelang>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBidSimulationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarSimulation)
        binding.toolbarSimulation.setNavigationOnClickListener { finish() }

        val repo = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repo)
        auctionViewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupRecyclerView()
        setupChart()
        setupListeners()
        setupObservers()

        // Fetch closed auctions for data baseline
        auctionViewModel.getAuctions()
    }

    private fun setupRecyclerView() {
        adapter = BidHistoryAdapter(emptyList())
        binding.rvSimLogs.layoutManager = LinearLayoutManager(this)
        binding.rvSimLogs.adapter = adapter
    }

    private fun setupChart() {
        binding.simPriceChart.description.isEnabled = false
        binding.simPriceChart.xAxis.setDrawGridLines(false)
        binding.simPriceChart.axisRight.isEnabled = false
    }

    private fun setupObservers() {
        auctionViewModel.auctions.observe(this) { response ->
            if (response != null && response.isSuccessful) {
                closedAuctions = response.body()?.data?.filter { it.status == "ditutup" } ?: emptyList()
                if (closedAuctions.isNotEmpty()) {
                    showItemSelectionDialog()
                } else {
                    // Fallback to dummy if no historical data found
                    startSimulation("MacBook Pro 2023", 20000000)
                }
            }
        }
    }

    private fun showItemSelectionDialog() {
        val items = closedAuctions.map { "${it.namaBarang} (Final: ${formatRupiah(it.hargaAkhir ?: 0)})" }.toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle("Pilih Data Historis")
            .setItems(items) { _, which ->
                val selected = closedAuctions[which]
                startSimulation(selected.namaBarang ?: "Item", selected.hargaAwal ?: 0)
            }
            .setCancelable(false)
            .show()
    }

    private fun startSimulation(name: String, startPrice: Int) {
        selectedItemName = name
        currentSimPrice = startPrice
        
        binding.toolbarSimulation.title = "Simulasi: $name"
        binding.tvSimCurrentPrice.text = formatRupiah(currentSimPrice)
        binding.tvSimYourBid.text = "-"
        
        simLogs.clear()
        chartEntries.clear()
        chartEntries.add(Entry(0f, startPrice.toFloat()))
        
        updateChart()
        adapter.updateData(simLogs)
        
        Toast.makeText(this, "Simulasi dimulai untuk $name", Toast.LENGTH_SHORT).show()
    }

    private fun setupListeners() {
        binding.btnSimPlaceBid.setOnClickListener {
            val amountStr = binding.etSimBidAmount.text.toString()
            if (amountStr.isNotEmpty()) {
                val amount = amountStr.toInt()
                if (amount > currentSimPrice) {
                    processSimBid(amount)
                } else {
                    Toast.makeText(this, "Tawaran harus lebih tinggi dari ${formatRupiah(currentSimPrice)}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun processSimBid(amount: Int) {
        currentSimPrice = amount
        binding.tvSimCurrentPrice.text = formatRupiah(amount)
        binding.tvSimYourBid.text = formatRupiah(amount)
        binding.etSimBidAmount.text?.clear()

        // Update logs
        simLogs.add(0, BidHistoryItem(
            namaBarang = selectedItemName,
            penawaranHarga = amount,
            tglBid = "Baru saja",
            namaUser = "Anda (Simulasi)"
        ))
        adapter.updateData(simLogs)

        // Update chart
        chartEntries.add(Entry(chartEntries.size.toFloat(), amount.toFloat()))
        updateChart()
        
        // Add a "Competition" bid after a short delay
        binding.root.postDelayed({
            addCompetitionBid()
        }, 1500)
    }

    private fun addCompetitionBid() {
        val botBid = currentSimPrice + (currentSimPrice * 0.05).toInt() // Increases by 5%
        currentSimPrice = botBid
        binding.tvSimCurrentPrice.text = formatRupiah(botBid)
        
        simLogs.add(0, BidHistoryItem(
            namaBarang = selectedItemName,
            penawaranHarga = botBid,
            tglBid = "Baru saja",
            namaUser = "Penawar Lain (Simulasi)"
        ))
        adapter.updateData(simLogs)
        
        chartEntries.add(Entry(chartEntries.size.toFloat(), botBid.toFloat()))
        updateChart()
        
        Toast.makeText(this, "Tawaran Anda dilampaui!", Toast.LENGTH_SHORT).show()
    }

    private fun updateChart() {
        val dataSet = LineDataSet(chartEntries, "Kenaikan Harga")
        dataSet.color = Color.parseColor("#2196F3")
        dataSet.setCircleColor(Color.BLUE)
        dataSet.lineWidth = 2.5f
        dataSet.setDrawValues(false)
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        
        binding.simPriceChart.data = LineData(dataSet)
        binding.simPriceChart.invalidate()
    }

    private fun formatRupiah(number: Int): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return formatter.format(number).replace(",00", "").replace("Rp", "Rp ")
    }
}
