package com.example.doan

import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.NumberFormat
import java.util.*
import java.util.Locale

class BaoCaoActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var btnBack: ImageView
    private lateinit var spinnerThoiGian: Spinner
    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart
    private lateinit var tvTongDoanhThu: TextView
    private lateinit var tvHoaDonDaThanhToan: TextView
    private lateinit var tvHoaDonChoThanhToan: TextView
    private lateinit var tvDoanhThuTrungBinh: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bao_cao)

        dbHelper = DatabaseHelper.getInstance(this)

        // Ánh xạ view
        btnBack = findViewById(R.id.btn_back_baocao)
        spinnerThoiGian = findViewById(R.id.spinner_thoi_gian)
        barChart = findViewById(R.id.barChart)
        pieChart = findViewById(R.id.pieChart)
        tvTongDoanhThu = findViewById(R.id.tv_tong_doanh_thu)
        tvHoaDonDaThanhToan = findViewById(R.id.tv_hoadon_dathanhtoan)
        tvHoaDonChoThanhToan = findViewById(R.id.tv_hoadon_chothanhtoan)
        tvDoanhThuTrungBinh = findViewById(R.id.tv_doanhthu_trungbinh)

        // Setup Spinner
        setupSpinner()

        // Setup biểu đồ
        setupBarChart()
        setupPieChart()

        // Load dữ liệu mặc định (năm hiện tại)
        loadDuLieuBaoCao(Calendar.getInstance().get(Calendar.YEAR))

        // Xử lý nút back
        btnBack.setOnClickListener {
            finish()
        }

        // Xử lý thay đổi Spinner
        spinnerThoiGian.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                val selected = parent.getItemAtPosition(position).toString()
                xuLyChonThoiGian(selected)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupSpinner() {
        val namHienTai = Calendar.getInstance().get(Calendar.YEAR)
        val cacNam = mutableListOf<String>()

        // Tạo danh sách 5 năm gần nhất
        for (i in 4 downTo 0) {
            cacNam.add("Năm ${namHienTai - i}")
        }
        cacNam.add("Tất cả")

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cacNam)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerThoiGian.adapter = adapter
        spinnerThoiGian.setSelection(4)
    }

    private fun xuLyChonThoiGian(selected: String) {
        if (selected == "Tất cả") {
            loadDuLieuTatCa()
        } else {
            val nam = selected.replace("Năm ", "").toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
            loadDuLieuBaoCao(nam)
        }
    }

    private fun loadDuLieuBaoCao(nam: Int) {
        val tatCaHoaDon = dbHelper.layTatCaHoaDon()
        val hoaDonTrongNam = tatCaHoaDon.filter {
            val hoaDonNam = it["nam"] as Int
            hoaDonNam == nam
        }

        // Thống kê
        val doanhThuTheoThang = DoubleArray(12)
        val daThanhToan = hoaDonTrongNam.count {
            (it["da_thanh_toan"] as Int) == 1
        }
        val choThanhToan = hoaDonTrongNam.count {
            (it["da_thanh_toan"] as Int) == 0
        }
        val tongDoanhThu = hoaDonTrongNam.sumOf {
            it["tong_tien"] as Double
        }
        val doanhThuTrungBinh = if (daThanhToan > 0) tongDoanhThu / daThanhToan else 0.0

        // Nhóm doanh thu theo tháng
        for (hoaDon in hoaDonTrongNam.filter { (it["da_thanh_toan"] as Int) == 1 }) {
            val thangIndex = (hoaDon["thang"] as Int) - 1
            if (thangIndex in 0..11) {
                doanhThuTheoThang[thangIndex] += hoaDon["tong_tien"] as Double
            }
        }

        // Cập nhật UI - SỬA: Sử dụng hàm formatVND đúng cách
        tvTongDoanhThu.text = formatVND(tongDoanhThu)
        tvHoaDonDaThanhToan.text = "$daThanhToan hóa đơn"
        tvHoaDonChoThanhToan.text = "$choThanhToan hóa đơn"
        tvDoanhThuTrungBinh.text = formatVND(doanhThuTrungBinh)

        // Cập nhật biểu đồ
        updateBarChart(doanhThuTheoThang, nam)
        updatePieChart(daThanhToan, choThanhToan)
    }

    private fun loadDuLieuTatCa() {
        val tatCaHoaDon = dbHelper.layTatCaHoaDon()

        // Thống kê tổng
        val daThanhToan = tatCaHoaDon.count {
            (it["da_thanh_toan"] as Int) == 1
        }
        val choThanhToan = tatCaHoaDon.count {
            (it["da_thanh_toan"] as Int) == 0
        }
        val tongDoanhThu = tatCaHoaDon.sumOf {
            it["tong_tien"] as Double
        }
        val doanhThuTrungBinh = if (daThanhToan > 0) tongDoanhThu / daThanhToan else 0.0

        // Cập nhật UI - SỬA: Sử dụng hàm formatVND đúng cách
        tvTongDoanhThu.text = formatVND(tongDoanhThu)
        tvHoaDonDaThanhToan.text = "$daThanhToan hóa đơn"
        tvHoaDonChoThanhToan.text = "$choThanhToan hóa đơn"
        tvDoanhThuTrungBinh.text = formatVND(doanhThuTrungBinh)

        // Biểu đồ tất cả - hiển thị theo năm
        updateChartForAllYears(tatCaHoaDon)
    }

    private fun setupBarChart() {
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = true
        barChart.setDrawGridBackground(false)
        barChart.setTouchEnabled(true)
        barChart.isDragEnabled = true
        barChart.setScaleEnabled(true)
        barChart.setPinchZoom(true)

        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.labelCount = 12
        xAxis.valueFormatter = IndexAxisValueFormatter(getThangLabels())

        val leftAxis = barChart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.axisMinimum = 0f

        barChart.axisRight.isEnabled = false
    }

    private fun setupPieChart() {
        pieChart.description.isEnabled = false
        pieChart.setUsePercentValues(true)
        pieChart.isDrawHoleEnabled = true
        pieChart.holeRadius = 30f
        pieChart.transparentCircleRadius = 35f
        pieChart.setEntryLabelColor(Color.BLACK)
        pieChart.setEntryLabelTextSize(12f)
        pieChart.legend.isEnabled = true
        pieChart.setDrawEntryLabels(true)
    }

    private fun updateBarChart(data: DoubleArray, nam: Int) {
        val entries = ArrayList<BarEntry>()
        for (i in data.indices) {
            entries.add(BarEntry(i.toFloat(), data[i].toFloat()))
        }

        val dataSet = BarDataSet(entries, "Doanh thu tháng ($nam)")
        dataSet.color = Color.parseColor("#4CAF50")
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 10f

        val barData = BarData(dataSet)
        barData.barWidth = 0.7f

        barChart.data = barData
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(getThangLabels())
        barChart.invalidate()
        barChart.animateY(1000)
    }

    private fun updateChartForAllYears(tatCaHoaDon: List<HashMap<String, Any>>) {
        // Lấy danh sách năm từ hóa đơn
        val years = tatCaHoaDon.map { it["nam"] as Int }.distinct().sorted()

        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        for ((index, year) in years.withIndex()) {
            val doanhThuNam = tatCaHoaDon
                .filter {
                    (it["nam"] as Int) == year &&
                            (it["da_thanh_toan"] as Int) == 1
                }
                .sumOf {
                    it["tong_tien"] as Double
                }

            entries.add(BarEntry(index.toFloat(), doanhThuNam.toFloat()))
            labels.add("$year")
        }

        val dataSet = BarDataSet(entries, "Doanh thu theo năm")
        dataSet.color = Color.parseColor("#2196F3")
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 10f

        val barData = BarData(dataSet)
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        barChart.data = barData
        barChart.invalidate()
        barChart.animateY(1000)
    }
//ty le thanh toan//
    private fun updatePieChart(daThanhToan: Int, choThanhToan: Int) {
        val entries = ArrayList<PieEntry>()

        if (daThanhToan > 0) {
            entries.add(PieEntry(daThanhToan.toFloat(), "Đã thanh toán"))
        }
        if (choThanhToan > 0) {
            entries.add(PieEntry(choThanhToan.toFloat(), "Chờ thanh toán"))
        }

        if (entries.isEmpty()) {
            entries.add(PieEntry(1f, "Không có dữ liệu"))
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(
            Color.parseColor("#4CAF50"),
            Color.parseColor("#FF9800")
        )
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 14f
        dataSet.setDrawValues(true)

        val pieData = PieData(dataSet)
        pieChart.data = pieData
        pieChart.invalidate()
        pieChart.animateY(1000)
    }

    private fun getThangLabels(): Array<String> {
        return arrayOf(
            "T1", "T2", "T3", "T4", "T5", "T6",
            "T7", "T8", "T9", "T10", "T11", "T12"
        )
    }

    // 🔥 THÊM HÀM FORMAT VND TRỰC TIẾP VÀO ACTIVITY
    private fun formatVND(amount: Double): String {
        return try {
            val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
            formatter.format(amount)
        } catch (e: Exception) {
            "0 ₫"
        }
    }
}