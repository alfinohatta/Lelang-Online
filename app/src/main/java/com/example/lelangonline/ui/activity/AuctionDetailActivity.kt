package com.example.lelangonline.ui.activity

import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelangonline.data.api.ApiClient
import com.example.lelangonline.data.model.Lelang
import com.example.lelangonline.data.repository.AuctionRepository
import com.example.lelangonline.data.repository.BidRepository
import com.example.lelangonline.databinding.ActivityAuctionDetailBinding
import com.example.lelangonline.ui.adapter.BidHistoryAdapter
import com.example.lelangonline.ui.viewmodel.AuctionViewModel
import com.example.lelangonline.ui.viewmodel.BidViewModel
import com.example.lelangonline.ui.viewmodel.ViewModelFactory
import com.example.lelangonline.util.SessionManager
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class AuctionDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuctionDetailBinding
    private lateinit var auctionViewModel: AuctionViewModel
    private lateinit var bidViewModel: BidViewModel
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: BidHistoryAdapter
    private var countDownTimer: CountDownTimer? = null

    private var idLelang: Int = -1
    private var idBarang: Int = -1
    private var hargaTertinggi: Int = 0
    private var statusLelang: String? = null
    private var estimatedFairValue: Int = 0
    
    private var maxProxyBid: Int = 0
    private var isProxyActive: Boolean = false

    private val handler = Handler(Looper.getMainLooper())
    private val refreshRunnable = object : Runnable {
        override fun run() {
            refreshData()
            handler.postDelayed(this, 10000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuctionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarDetail)
        binding.toolbarDetail.setNavigationOnClickListener { finish() }

        sessionManager = SessionManager(this)
        idLelang = intent.getIntExtra("ID_LELANG", -1)
        idBarang = intent.getIntExtra("ID_BARANG", -1)
        hargaTertinggi = intent.getIntExtra("HARGA_TERTINGGI", 0)
        statusLelang = intent.getStringExtra("STATUS")

        val auctionRepo = AuctionRepository(ApiClient.instance)
        val bidRepo = BidRepository(ApiClient.instance)
        
        val factory = ViewModelFactory(auctionRepo)
        val bidFactory = ViewModelFactory(bidRepo)

        auctionViewModel = ViewModelProvider(this, factory)[AuctionViewModel::class.java]
        bidViewModel = ViewModelProvider(this, bidFactory)[BidViewModel::class.java]

        setupRecyclerView()
        setupChart()
        setupUI()
        setupObservers()
        setupListeners()
    }

    private fun setupRecyclerView() {
        adapter = BidHistoryAdapter(emptyList())
        binding.rvBidHistoryDetail.layoutManager = LinearLayoutManager(this)
        binding.rvBidHistoryDetail.adapter = adapter
    }

    private fun setupChart() {
        binding.priceChart.description.isEnabled = false
        binding.priceChart.setTouchEnabled(true)
        binding.priceChart.setPinchZoom(true)
        binding.priceChart.xAxis.setDrawGridLines(false)
        binding.priceChart.axisLeft.setDrawGridLines(true)
        binding.priceChart.axisRight.isEnabled = false
        binding.priceChart.animateX(1000)
    }

    private fun setupUI() {
        if (statusLelang == "ditutup") {
            binding.etBidAmount.isEnabled = false
            binding.btnPlaceBid.isEnabled = false
            binding.btnPlaceBid.text = "Lelang Ditutup"
            binding.tvStatusDetail.text = "DITUTUP"
            binding.cardCountdown.visibility = View.GONE
            binding.cardReserveInsight.visibility = View.GONE
            binding.cardProxyStatus.visibility = View.GONE
        } else {
            binding.tvStatusDetail.text = "DIBUKA"
        }
    }

    private fun setupObservers() {
        auctionViewModel.auctionDetail.observe(this) { response ->
            binding.progressBarDetail.visibility = View.GONE
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                val barang = response.body()?.data
                barang?.let {
                    binding.tvDetailNamaBarang.text = it.namaBarang
                    binding.tvDetailHargaAwal.text = formatRupiah(it.hargaAwal)
                    binding.tvDetailDeskripsi.text = it.deskripsiBarang
                }
            }
        }

        auctionViewModel.auctions.observe(this) { response ->
            if (response != null && response.isSuccessful) {
                val allAuctions = response.body()?.data ?: emptyList()
                val lelang = allAuctions.find { it.idLelang == idLelang }
                lelang?.tglAkhir?.let { startCountDown(it) }
                
                calculateFairValue(allAuctions)
                updateReserveInsight()
            }
        }

        bidViewModel.auctionBids.observe(this) { response ->
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                val bids = response.body()?.data ?: emptyList()
                adapter.updateData(bids)
                updateChartData(bids)
                
                if (bids.isNotEmpty()) {
                    val latestMax = bids.maxOf { it.penawaranHarga }
                    if (latestMax > hargaTertinggi) {
                        hargaTertinggi = latestMax
                        binding.tvCurrentBid.text = formatRupiah(hargaTertinggi)
                        updateReserveInsight()
                        
                        // Check Proxy Logic
                        checkProxyBid()
                    }
                } else {
                    binding.tvCurrentBid.text = formatRupiah(hargaTertinggi)
                }
            }
        }

        bidViewModel.bidResult.observe(this) { response ->
            if (response != null && response.isSuccessful && response.body()?.success == true) {
                Toast.makeText(this, "Penawaran berhasil!", Toast.LENGTH_SHORT).show()
                if (!isProxyActive) binding.etBidAmount.text?.clear()
                refreshData()
            } else {
                Toast.makeText(this, response?.body()?.message ?: "Gagal menawar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkProxyBid() {
        if (isProxyActive && maxProxyBid > hargaTertinggi) {
            // Automatic step increment (e.g., current + 100k or just current + 1)
            // eBay style: bid enough to beat the other person but not more than max
            val nextAutoBid = hargaTertinggi + 50000 
            if (nextAutoBid <= maxProxyBid) {
                val idUser = sessionManager.getUserId()
                bidViewModel.placeBid(mapOf(
                    "id_lelang" to idLelang,
                    "id_barang" to idBarang,
                    "id_user" to idUser,
                    "penawaran_harga" to nextAutoBid
                ))
            } else {
                isProxyActive = false
                binding.cardProxyStatus.visibility = View.GONE
                Toast.makeText(this, "Batas Auto-Bid Anda telah terlampaui!", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun calculateFairValue(allAuctions: List<Lelang>) {
        val closedSimilar = allAuctions.filter { 
            it.status == "ditutup" && it.idBarang == idBarang && it.hargaAkhir != null 
        }
        
        estimatedFairValue = if (closedSimilar.isNotEmpty()) {
            closedSimilar.map { it.hargaAkhir!! }.average().toInt()
        } else {
            (hargaTertinggi * 1.25).toInt()
        }
        
        binding.tvFairValue.text = formatRupiah(estimatedFairValue)
    }

    private fun updateReserveInsight() {
        if (estimatedFairValue == 0) return
        val reservePrice = (estimatedFairValue * 0.9).toInt()
        val progress = ((hargaTertinggi.toFloat() / reservePrice.toFloat()) * 100).toInt()
        binding.reserveProgress.progress = progress.coerceAtMost(100)
        
        when {
            progress >= 100 -> {
                binding.tvReserveStatus.text = "Target Jual Tercapai"
                binding.reserveProgress.setIndicatorColor(Color.parseColor("#4CAF50"))
            }
            progress >= 80 -> {
                binding.tvReserveStatus.text = "Dekat Target Jual"
                binding.reserveProgress.setIndicatorColor(Color.parseColor("#FF9800"))
            }
            else -> {
                binding.tvReserveStatus.text = "Menuju Target Jual"
                binding.reserveProgress.setIndicatorColor(Color.parseColor("#2196F3"))
            }
        }
    }

    private fun formatRupiah(number: Int): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return formatter.format(number).replace(",00", "").replace("Rp", "Rp ")
    }

    private fun updateChartData(bids: List<com.example.lelangonline.data.model.BidHistoryItem>) {
        if (bids.isEmpty()) return
        val entries = mutableListOf<Entry>()
        val sortedBids = bids.sortedBy { it.tglBid ?: "" }
        sortedBids.forEachIndexed { index, bid -> entries.add(Entry(index.toFloat(), bid.penawaranHarga.toFloat())) }
        val dataSet = LineDataSet(entries, "Tren Harga")
        dataSet.color = Color.BLUE
        dataSet.lineWidth = 2f
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        binding.priceChart.data = LineData(dataSet)
        binding.priceChart.invalidate()
    }

    private fun startCountDown(endDateStr: String) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val endDate = sdf.parse(endDateStr) ?: return
            val currentTime = System.currentTimeMillis()
            val diff = endDate.time - currentTime
            countDownTimer?.cancel()
            if (diff > 0) {
                countDownTimer = object : CountDownTimer(diff, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        val hours = (millisUntilFinished / (1000 * 60 * 60)) % 24
                        val minutes = (millisUntilFinished / (1000 * 60)) % 60
                        val seconds = (millisUntilFinished / 1000) % 60
                        binding.tvCountdown.text = String.format("%02d : %02d : %02d", hours, minutes, seconds)
                    }
                    override fun onFinish() {
                        binding.tvCountdown.text = "LELANG BERAKHIR"
                        binding.btnPlaceBid.isEnabled = false
                    }
                }.start()
            }
        } catch (e: Exception) {
            binding.cardCountdown.visibility = View.GONE
        }
    }

    private fun setupListeners() {
        binding.btnPlaceBid.setOnClickListener {
            val amountStr = binding.etBidAmount.text.toString()
            val idUser = sessionManager.getUserId()

            if (amountStr.isNotEmpty() && idUser != -1) {
                val amount = amountStr.toInt()
                if (amount <= hargaTertinggi) {
                    Toast.makeText(this, "Tawaran harus > Rp $hargaTertinggi", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                if (binding.switchAutoBid.isChecked) {
                    activateProxyBidding(amount)
                } else {
                    showConfirmDialog(amount, idUser)
                }
            } else {
                Toast.makeText(this, "Masukkan nominal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun activateProxyBidding(maxAmount: Int) {
        maxProxyBid = maxAmount
        isProxyActive = true
        binding.cardProxyStatus.visibility = View.VISIBLE
        binding.tvProxyInfo.text = "Auto-Bid Aktif hingga ${formatRupiah(maxAmount)}"
        Toast.makeText(this, "Auto-Proxy Bidding diaktifkan!", Toast.LENGTH_SHORT).show()
        
        // Initial bid to take lead
        checkProxyBid()
    }

    private fun refreshData() {
        if (idBarang != -1) auctionViewModel.getAuctionDetail(idBarang)
        if (idLelang != -1) bidViewModel.getAuctionBids(idLelang)
        auctionViewModel.getAuctions()
    }

    private fun showConfirmDialog(amount: Int, idUser: Int) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi")
            .setMessage("Tawar Rp $amount?")
            .setPositiveButton("Ya") { _, _ ->
                bidViewModel.placeBid(mapOf(
                    "id_lelang" to idLelang,
                    "id_barang" to idBarang,
                    "id_user" to idUser,
                    "penawaran_harga" to amount
                ))
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        handler.post(refreshRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(refreshRunnable)
        countDownTimer?.cancel()
    }
}
