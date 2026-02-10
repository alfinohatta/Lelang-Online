package com.example.lelangonline.ui.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.lelangonline.R
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.Petugas
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.data.repository.AuthRepository
import com.example.lelangonline.databinding.ActivityAdminDashboardBinding
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.AuthViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.*
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import java.util.*
import kotlin.collections.ArrayList

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var auctionViewModel: AuctionViewModel
    private lateinit var authViewModel: AuthViewModel
    
    private var staffMap = mutableMapOf<Int, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        
        val auctionRepo = AuctionRepository(ApiClient.instance)
        val authRepo = AuthRepository(ApiClient.instance)
        
        val factory = ViewModelFactory(auctionRepo)
        val authFactory = ViewModelFactory(authRepo)
        
        auctionViewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]
        authViewModel = ViewModelProvider(this, authFactory)[AuthViewModel::class.java]

        setupUI()
        setupCharts()
        setupBottomNav()
        setupListeners()
        setupObservers()
    }

    private fun setupCharts() {
        binding.statusPieChart.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(Color.TRANSPARENT)
            setEntryLabelColor(Color.BLACK)
            setCenterText("Operasional")
            setCenterTextSize(14f)
            legend.isEnabled = true
            animateY(1400, Easing.EaseInOutQuad)
        }

        binding.staffRadarChart.apply {
            description.isEnabled = false
            webLineWidth = 1f
            webColor = Color.LTGRAY
            webLineWidthInner = 1f
            webColorInner = Color.LTGRAY
            webAlpha = 100
            animateXY(1400, 1400, Easing.EaseInOutQuad)
        }

        binding.valuationBarChart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            axisLeft.setDrawGridLines(true)
            axisRight.isEnabled = false
            animateY(1000)
        }

        binding.revenueLineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setPinchZoom(true)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            axisLeft.setDrawGridLines(true)
            axisRight.isEnabled = false
            animateX(1500)
        }
    }

    private fun updatePieChart(opened: Int, closed: Int) {
        val entries = ArrayList<PieEntry>()
        if (opened > 0) entries.add(PieEntry(opened.toFloat(), "Aktif"))
        if (closed > 0) entries.add(PieEntry(closed.toFloat(), "Selesai"))

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(Color.parseColor("#4CAF50"), Color.parseColor("#F44336"))
        dataSet.valueTextSize = 12f
        dataSet.valueTextColor = Color.WHITE

        binding.statusPieChart.data = PieData(dataSet)
        binding.statusPieChart.invalidate()
    }

    private fun updateRadarChart(auctions: List<com.example.lelangonline.data.model.Lelang>) {
        val staffActivity = auctions.groupBy { it.idPetugas }.mapValues { it.value.size }
        val entries = ArrayList<RadarEntry>()
        val labels = ArrayList<String>()
        
        staffActivity.forEach { (id, count) ->
            entries.add(RadarEntry(count.toFloat()))
            labels.add(staffMap[id]?.take(5) ?: "S#$id")
        }

        if (entries.isEmpty()) return

        val dataSet = RadarDataSet(entries, "Beban Kerja Staf")
        dataSet.color = Color.parseColor("#FF9800")
        dataSet.fillColor = Color.parseColor("#FFB74D")
        dataSet.setDrawFilled(true)
        dataSet.fillAlpha = 150
        dataSet.lineWidth = 2f

        binding.staffRadarChart.apply {
            data = RadarData(dataSet)
            xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            invalidate()
        }
    }

    private fun updateValuationChart(auctions: List<com.example.lelangonline.data.model.Lelang>) {
        val items = auctions.filter { it.status == "ditutup" && it.hargaAkhir != null && it.hargaAwal != null }
            .sortedByDescending { it.hargaAkhir }
            .take(5)

        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()
        
        items.forEachIndexed { index, item ->
            val growth = (item.hargaAkhir ?: 0) - (item.hargaAwal ?: 0)
            entries.add(BarEntry(index.toFloat(), floatArrayOf((item.hargaAwal ?: 0).toFloat(), growth.toFloat())))
            labels.add(item.namaBarang?.take(8) ?: "B#${item.idBarang}")
        }

        val dataSet = BarDataSet(entries, "Nilai (Awal vs Kenaikan)")
        dataSet.colors = listOf(Color.LTGRAY, Color.parseColor("#4CAF50"))
        dataSet.stackLabels = arrayOf("Harga Awal", "Kenaikan")

        binding.valuationBarChart.apply {
            data = BarData(dataSet)
            xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            invalidate()
        }
    }

    private fun updateRevenueLineChart(auctions: List<com.example.lelangonline.data.model.Lelang>) {
        val revenueTrend = auctions
            .filter { it.status == "ditutup" && it.hargaAkhir != null }
            .groupBy { it.tglLelang }
            .mapValues { it.value.sumOf { l -> l.hargaAkhir ?: 0 } }
            .toSortedMap()

        val entries = ArrayList<Entry>()
        val labels = ArrayList<String>()
        
        var index = 0f
        revenueTrend.forEach { (date, total) ->
            entries.add(Entry(index, total.toFloat()))
            labels.add(date.substring(5))
            index++
        }

        val dataSet = LineDataSet(entries, "Pendapatan Harian")
        dataSet.color = Color.parseColor("#2196F3")
        dataSet.setCircleColor(Color.BLUE)
        dataSet.lineWidth = 2f
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#BBDEFB")
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER

        binding.revenueLineChart.apply {
            data = LineData(dataSet)
            xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            invalidate()
        }
    }

    private fun setupUI() {
        val name = sessionManager.getUserName()
        binding.tvAdminWelcome.text = "Halo, $name!"
    }

    private fun setupObservers() {
        authViewModel.staffList.observe(this) { response ->
            if (response?.isSuccessful == true) {
                response.body()?.data?.forEach { staffMap[it.idPetugas] = it.namaPetugas }
                auctionViewModel.getAuctions()
            }
        }

        auctionViewModel.auctions.observe(this) { response ->
            if (response?.isSuccessful == true) {
                val list = response.body()?.data ?: emptyList()
                val opened = list.count { it.status == "dibuka" }
                val closed = list.count { it.status == "ditutup" }
                
                updatePieChart(opened, closed)
                updateRadarChart(list)
                updateValuationChart(list)
                updateRevenueLineChart(list)
            }
        }
    }

    private fun setupListeners() {
        binding.btnManageLelang.setOnClickListener {
            startActivity(Intent(this, AdminManageLelangActivity::class.java))
        }

        binding.btnLogoutAdmin.setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }
    }

    private fun setupBottomNav() {
        binding.bottomNavigationAdmin.selectedItemId = R.id.nav_admin_home
        binding.bottomNavigationAdmin.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_admin_home -> true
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

    override fun onResume() {
        super.onResume()
        authViewModel.getStaff()
    }
}
