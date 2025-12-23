package com.example.doan

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*


class ThanhToanActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var tvTongTien: TextView
    private lateinit var tvSoHoaDon: TextView
    private lateinit var tvTongCanThanhToan: TextView
    private lateinit var buttonThanhToan: Button
    private lateinit var btnBack: ImageView
    private lateinit var editTextNgayThanhToan: EditText
    private lateinit var editTextGhiChu: EditText
    private lateinit var radioGroupPhuongThuc: RadioGroup
    private lateinit var recyclerViewHoaDon: RecyclerView
    private lateinit var tvKhongCoHoaDon: TextView

    private lateinit var adapter: HoaDonAdapter
    private val danhSachHoaDon = mutableListOf<HashMap<String, Any>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_thanh_toan)

        dbHelper = DatabaseHelper.getInstance(this)
        anhXa()
        setupRecyclerView()

        editTextNgayThanhToan.setText(getCurrentDate())
        btnBack.setOnClickListener { finish() }

        capNhatThongKe()

        buttonThanhToan.setOnClickListener {
            xuLyThanhToan()
        }
    }

    private fun anhXa() {
        tvTongTien = findViewById(R.id.tv_tong_tien)
        tvSoHoaDon = findViewById(R.id.tv_so_hoa_don)
        tvTongCanThanhToan = findViewById(R.id.tv_tong_can_thanh_toan)
        buttonThanhToan = findViewById(R.id.button_thanh_toan)
        btnBack = findViewById(R.id.btn_back)
        editTextNgayThanhToan = findViewById(R.id.editText_ngay_thanh_toan)
        editTextGhiChu = findViewById(R.id.editText_ghi_chu)
        radioGroupPhuongThuc = findViewById(R.id.radioGroup_phuong_thuc)
        recyclerViewHoaDon = findViewById(R.id.recyclerView_hoa_don)
        tvKhongCoHoaDon = findViewById(R.id.tv_khong_co_hoa_don)
    }

    private fun setupRecyclerView() {
        adapter = HoaDonAdapter(danhSachHoaDon)
        recyclerViewHoaDon.layoutManager = LinearLayoutManager(this)
        recyclerViewHoaDon.adapter = adapter
    }

    private fun capNhatThongKe() {
        try {
            // ✅ CHỈ LẤY HÓA ĐƠN CHƯA THANH TOÁN
            val hoaDonChoTT = dbHelper.layHoaDonChuaThanhToan()

            danhSachHoaDon.clear()
            danhSachHoaDon.addAll(hoaDonChoTT)
            adapter.notifyDataSetChanged()

            if (hoaDonChoTT.isEmpty()) {
                recyclerViewHoaDon.visibility = View.GONE
                tvKhongCoHoaDon.visibility = View.VISIBLE
                buttonThanhToan.isEnabled = false
                buttonThanhToan.text = "KHÔNG CÓ HÓA ĐƠN"
                tvSoHoaDon.text = "0 hóa đơn"
                tvTongTien.text = "0 đ"
                tvTongCanThanhToan.text = "0 đ"
                return
            }

            recyclerViewHoaDon.visibility = View.VISIBLE
            tvKhongCoHoaDon.visibility = View.GONE

            val tongTien = hoaDonChoTT.sumOf {
                it["tong_tien"] as Double
            }

            tvSoHoaDon.text = "${hoaDonChoTT.size} hóa đơn"
            tvTongTien.text = tongTien.formatVND()
            tvTongCanThanhToan.text = tongTien.formatVND()

            buttonThanhToan.isEnabled = true
            buttonThanhToan.text = "✅ XÁC NHẬN THANH TOÁN"

        } catch (e: Exception) {
            Log.e("ThanhToanActivity", "Lỗi load hóa đơn: ${e.message}", e)
            Toast.makeText(this, "Lỗi tải hóa đơn", Toast.LENGTH_SHORT).show()
        }
    }

    private fun xuLyThanhToan() {
        val selectedId = radioGroupPhuongThuc.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, "Vui lòng chọn phương thức thanh toán", Toast.LENGTH_SHORT).show()
            return
        }

        if (danhSachHoaDon.isEmpty()) return

        val phuongThuc = when (selectedId) {
            R.id.radio_tien_mat -> "Tiền mặt"
            R.id.radio_chuyen_khoan -> "Chuyển khoản"
            R.id.radio_vi_dien_tu -> "Ví điện tử"
            else -> "Tiền mặt"
        }

        var dem = 0
        for (hoaDon in danhSachHoaDon) {
            val id = hoaDon["id"] as String
            val tongTien = hoaDon["tong_tien"] as Double

            if (dbHelper.capNhatTrangThaiHoaDon(id, true) > 0) {
                dem++
                dbHelper.themThanhToan(
                    hoaDonId = id,
                    maGiaoDich = "GD_${System.currentTimeMillis()}",
                    phuongThuc = phuongThuc,
                    soTien = tongTien,
                    ngayThanhToan = editTextNgayThanhToan.text.toString(),
                    ghiChu = editTextGhiChu.text.toString()
                )
            }
        }

        Toast.makeText(this, "✅ Đã thanh toán $dem hóa đơn", Toast.LENGTH_LONG).show()
        capNhatThongKe()
    }

    private fun getCurrentDate(): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    }
}

// ===== EXTENSION =====
fun Double.formatVND(): String {
    return String.format("%,.0f đ", this).replace(",", ".")
}
// ================= ADAPTER =================
class HoaDonAdapter(
    private val danhSach: List<HashMap<String, Any>>
) : RecyclerView.Adapter<HoaDonAdapter.HoaDonViewHolder>() {

    class HoaDonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMaPhong: TextView = itemView.findViewById(R.id.tv_ma_phong)
        val tvTenKH: TextView = itemView.findViewById(R.id.tv_ten_kh)
        val tvTongTien: TextView = itemView.findViewById(R.id.tv_tong_tien_item)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HoaDonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hoa_don, parent, false)
        return HoaDonViewHolder(view)
    }

    override fun onBindViewHolder(holder: HoaDonViewHolder, position: Int) {
        val hoaDon = danhSach[position]

        val maPhong = hoaDon["ma_phong"] as? String ?: ""
        val tenKH = hoaDon["ten_khach_hang"] as? String ?: ""
        val tongTien = hoaDon["tong_tien"] as? Double ?: 0.0

        holder.tvMaPhong.text = "Phòng $maPhong"
        holder.tvTenKH.text = tenKH
        holder.tvTongTien.text = String.format("%,.0f đ", tongTien).replace(",", ".")
    }

    override fun getItemCount(): Int = danhSach.size
}
