package com.example.lelangonline.ui.activity

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.BidHistoryItem
import com.example.lelangonline.data.repository.BidRepository
import com.example.lelangonline.databinding.ActivityAuctionAnalyticsBinding
import com.example.lelangonline.ui.viewmodel.BidViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class AuctionAnalyticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuctionAnalyticsBinding
    private lateinit var viewModel: BidViewModel
    private var idLelang: Int = -1
    private var namaBarang: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuctionAnalyticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        idLelang = intent.getIntExtra("ID_LELANG", -1)
        namaBarang = intent.getStringExtra("NAMA_BARANG")

        setSupportActionBar(binding.toolbarAnalytics)
        binding.toolbarAnalytics.setNavigationOnClickListener { finish() }
        binding.tvAnalyticsItemName.text = namaBarang ?: "Analisis Performa"

        val repository = BidRepository(ApiClient.instance)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[BidViewModel::class.java]

        setupCharts()
        setupObservers()

        if (idLelang != -1) {
            viewModel.getAuctionBids(idLelang)
        }
    }

    private fun setupCharts() {
        // Demand Curve Setup (Cumulative Interest)
        binding.demandChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setPinchZoom(true)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            axisRight.isEnabled = false
            animateX(1000)
        }

        // Activity Histogram Setup (Hourly Intensity)
        binding.activityHistogram.apply {
            description.isEnabled = false
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            axisRight.isEnabled = false
            legend.isEnabled = false
            animateY(1000)
        }
    }

    private fun setupObservers() {
        viewModel.auctionBids.observe(this) { response ->
            if (response != null && response.isSuccessful) {
                val bids = response.body()?.data ?: emptyList()
                processAnalytics(bids)
            }
        }
    }

    private fun processAnalytics(bids: List<BidHistoryItem>) {
        if (bids.isEmpty()) {
            binding.tvOptimalStrategy.text = "Data transaksi tidak mencukupi untuk dianalisis."
            return
        }

        // 1. Metrics Calculation
        val uniqueBidders = bids.distinctBy { it.namaUser }.size
        binding.tvTotalBidsCount.text = uniqueBidders.toString()

        // 2. Real Demand Curve (Cumulative Bidders willing to pay at least P)
        val sortedByPrice = bids.sortedByDescending { it.penawaranHarga }
        val demandEntries = mutableListOf<Entry>()
        
        sortedByPrice.forEachIndexed { index, bid ->
            // Point (Price, Number of Bidders)
            // As price goes down (index increases), demand increases
            demandEntries.add(Entry(bid.penawaranHarga.toFloat(), (index + 1).toFloat()))
        }
        
        // Sort entries by price ASC for LineChart to draw correctly
        demandEntries.sortBy { it.x }

        val lineDataSet = LineDataSet(demandEntries, "Demand Curve (Qty vs Price)")
        lineDataSet.color = Color.parseColor("#4CAF50")
        lineDataSet.setCircleColor(Color.parseColor("#4CAF50"))
        lineDataSet.lineWidth = 3f
        lineDataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        lineDataSet.setDrawFilled(true)
        lineDataSet.fillColor = Color.parseColor("#C8E6C9")
        lineDataSet.setDrawValues(false)

        binding.demandChart.data = LineData(lineDataSet)
        binding.demandChart.invalidate()

        // 3. Peak Time Analysis
        updateActivityHistogram(bids)

        // 4. Strategic Recommendation Engine
        generateOptimalStrategy(bids, uniqueBidders)
    }

    private fun updateActivityHistogram(bids: List<BidHistoryItem>) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val hoursCount = IntArray(24) { 0 }
            
            bids.forEach { bid ->
                bid.tglBid?.let {
                    val date = sdf.parse(it)
                    val calendar = Calendar.getInstance().apply { time = date!! }
                    hoursCount[calendar.get(Calendar.HOUR_OF_DAY)]++
                }
            }

            val barEntries = ArrayList<BarEntry>()
            val labels = ArrayList<String>()
            
            var maxHour = -1
            var peakFreq = -1

            for (i in 0..23) {
                if (hoursCount[i] > 0) {
                    barEntries.add(BarEntry(i.toFloat(), hoursCount[i].toFloat()))
                    if (hoursCount[i] > peakFreq) {
                        peakFreq = hoursCount[i]
                        maxHour = i
                    }
                }
                labels.add(String.format("%02d", i))
            }

            val dataSet = BarDataSet(barEntries, "Intensitas")
            dataSet.color = Color.parseColor("#2196F3")
            
            binding.activityHistogram.data = BarData(dataSet)
            binding.activityHistogram.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            binding.activityHistogram.invalidate()

            if (maxHour != -1) {
                binding.tvPeakTime.text = String.format("%02d:00 - %02d:00", maxHour, maxHour + 1)
            }
        } catch (e: Exception) {
            binding.tvPeakTime.text = "Analisis gagal"
        }
    }

    private fun generateOptimalStrategy(bids: List<BidHistoryItem>, bidderCount: Int) {
        val prices = bids.map { it.penawaranHarga }.sorted()
        val startPrice = prices.first()
        val endPrice = prices.last()
        val totalBids = bids.size
        
        val priceGrowth = ((endPrice.toFloat() - startPrice) / startPrice) * 100
        val avgIncrement = if (totalBids > 1) (endPrice - startPrice) / (totalBids - 1) else 0

        val strategy = StringBuilder()
        
        // 1. Pricing Recommendation
        if (priceGrowth > 50) {
            strategy.append("• Optimasi Harga Awal: Naikkan starting price sebesar 15% untuk menyaring bidder berkualitas tinggi.\n\n")
        } else {
            strategy.append("• Optimasi Harga Awal: Pertahankan starting price saat ini (${formatRupiah(startPrice)}) untuk menjaga volume antusiasme.\n\n")
        }

        // 2. Increment Recommendation
        strategy.append("• Kelipatan Bid (Increment): Rekomendasi kelipatan minimal ${formatRupiah((avgIncrement * 0.2).toInt())} untuk menjaga psikologi persaingan tetap panas.\n\n")

        // 3. Scheduling Insight
        strategy.append("• Strategi Penjadwalan: Penawar Anda paling agresif pada jam ${binding.tvPeakTime.text}. Jadwalkan 'Waktu Penutupan' pada rentang ini untuk memicu 'Last-Minute Bidding War'.\n\n")

        // 4. Market Saturation
        if (bidderCount > 10) {
            strategy.append("• Kesimpulan: Barang ini memiliki permintaan tinggi (Elastic). Tingkatkan frekuensi lelang untuk kategori serupa.")
        } else {
            strategy.append("• Kesimpulan: Barang ini bersifat eksklusif/niche. Fokus pada kualitas deskripsi dan foto untuk menarik kolektor spesifik.")
        }

        binding.tvOptimalStrategy.text = strategy.toString()
    }

    private fun formatRupiah(number: Int): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return formatter.format(number).replace(",00", "").replace("Rp", "Rp ")
    }
}
