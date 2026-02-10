package com.example.lelangonline.ui.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.R
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.databinding.ActivityGenerateLaporanBinding
import com.example.lelangonline.ui.adapter.ReportAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.BubbleChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import java.text.NumberFormat
import java.util.*
import kotlin.collections.ArrayList

class GenerateLaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGenerateLaporanBinding
    private lateinit var viewModel: AuctionViewModel
    private lateinit var adapter: ReportAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGenerateLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val repository = AuctionRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]

        setupRecyclerView()
        setupCharts()
        setupObservers()
        setupBottomNav()

        binding.pbLaporan.visibility = View.VISIBLE
        viewModel.getAuctions()
    }

    private fun setupCharts() {
        // Area Chart Setup
        binding.cumulativeAreaChart.apply {
            description.isEnabled = false
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            axisRight.isEnabled = false
            animateX(1000)
        }

        // Bubble Chart Setup
        binding.userBubbleChart.apply {
            description.isEnabled = false
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            animateXY(1000, 1000)
        }

        // Mini Charts
        binding.priceHistogramChart.description.isEnabled = false
        binding.topItemsBarChart.description.isEnabled = false
    }

    private fun updateCharts(items: List<Lelang>) {
        val closedItems = items.filter { it.status == "ditutup" && it.hargaAkhir != null }
        
        updateCumulativeAreaChart(closedItems)
        updateUserBubbleChart(closedItems)
        updateHistogram(closedItems)
        updateTopGrowthBarChart(closedItems)
    }

    private fun updateCumulativeAreaChart(items: List<Lelang>) {
        val sortedByDate = items.sortedBy { it.tglLelang }
        val entries = ArrayList<Entry>()
        val labels = ArrayList<String>()
        
        var cumulativeRevenue = 0f
        var index = 0f
        
        sortedByDate.groupBy { it.tglLelang }.forEach { (date, dailyItems) ->
            cumulativeRevenue += dailyItems.sumOf { it.hargaAkhir ?: 0 }.toFloat()
            entries.add(Entry(index, cumulativeRevenue))
            labels.add(date.substring(5)) // MM-DD
            index++
        }

        val dataSet = LineDataSet(entries, "Total Pendapatan Kumulatif")
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#4CAF50")
        dataSet.color = Color.parseColor("#2E7D32")
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        
        binding.cumulativeAreaChart.data = LineData(dataSet)
        binding.cumulativeAreaChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.cumulativeAreaChart.invalidate()
    }

    private fun updateUserBubbleChart(items: List<Lelang>) {
        // Aggregate by Winner
        val userStats = items.groupBy { it.namaPemenang ?: "Unknown" }.map { (name, wins) ->
            val winCount = wins.size
            val totalValue = wins.sumOf { it.hargaAkhir ?: 0 }.toFloat()
            BubbleEntry(totalValue / 1000000f, totalValue / 1000000f, winCount.toFloat(), name)
        }

        val dataSet = BubbleDataSet(userStats, "Analisis Pemenang (X: Nilai, Y: Nilai, Size: Jml Menang)")
        dataSet.colors = ColorTemplate.JOYFUL_COLORS.toList()
        dataSet.valueTextSize = 8f
        
        binding.userBubbleChart.data = BubbleData(dataSet)
        binding.userBubbleChart.invalidate()
    }

    private fun updateHistogram(items: List<Lelang>) {
        val step = 1000000 // 1M
        val buckets = items.groupBy { (it.hargaAkhir ?: 0) / step }
            .mapValues { it.value.size }
            .toSortedMap()

        val entries = ArrayList<BarEntry>()
        buckets.forEach { (bucket, count) ->
            entries.add(BarEntry(bucket.toFloat(), count.toFloat()))
        }

        val dataSet = BarDataSet(entries, "Distribusi Harga")
        dataSet.color = Color.parseColor("#FF9800")
        binding.priceHistogramChart.data = BarData(dataSet)
        binding.priceHistogramChart.invalidate()
    }

    private fun updateTopGrowthBarChart(items: List<Lelang>) {
        val sorted = items.sortedByDescending { (it.hargaAkhir ?: 0) - (it.hargaAwal ?: 0) }.take(5)
        val entries = ArrayList<BarEntry>()
        
        sorted.forEachIndexed { index, lelang ->
            val growth = (lelang.hargaAkhir ?: 0) - (lelang.hargaAwal ?: 0)
            entries.add(BarEntry(index.toFloat(), growth.toFloat()))
        }

        val dataSet = BarDataSet(entries, "Growth Tertinggi")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
        binding.topItemsBarChart.data = BarData(dataSet)
        binding.topItemsBarChart.invalidate()
    }

    private fun setupBottomNav() {
        binding.bottomNavigationAdmin.selectedItemId = R.id.nav_admin_laporan
        binding.bottomNavigationAdmin.setOnItemSelectedListener { item ->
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
                R.id.nav_admin_audit -> {
                    startActivity(Intent(this, AdminAuditActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_admin_laporan -> true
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
        adapter = ReportAdapter(emptyList())
        binding.rvLaporan.layoutManager = LinearLayoutManager(this)
        binding.rvLaporan.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.auctions.observe(this) { response ->
            binding.pbLaporan.visibility = View.GONE
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                val allAuctions = response.body()?.data ?: emptyList()
                val closedAuctions = allAuctions.filter { it.status == "ditutup" && it.hargaAkhir != null }
                
                adapter.updateData(allAuctions)
                calculateSummary(closedAuctions)
                updateCharts(allAuctions)
            }
        }
    }

    private fun calculateSummary(items: List<Lelang>) {
        val totalRevenue = items.sumOf { it.hargaAkhir ?: 0 }
        val totalSold = items.size

        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        binding.tvTotalRevenue.text = formatter.format(totalRevenue).replace(",00", "").replace("Rp", "Rp ")
        binding.tvTotalItemsSold.text = totalSold.toString()
    }
}
