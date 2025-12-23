package com.example.doan

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class ThemKhachHangActivity : AppCompatActivity() {

    private lateinit var edtHoTen: EditText
    private lateinit var edtCCCD: EditText
    private lateinit var edtNgaySinh: EditText
    private lateinit var edtSDT: EditText
    private lateinit var edtEmail: EditText
    private lateinit var spnPhong: Spinner
    private lateinit var btnThem: Button
    private lateinit var btnHuy: Button

    // SỬA: Dùng DatabaseHelper thay vì các DAO
    private lateinit var dbHelper: DatabaseHelper

    private val calendar = Calendar.getInstance()
    private var phongList: List<HashMap<String, Any>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_them_khach_hang)

        supportActionBar?.title = "Thêm khách hàng"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // SỬA: Khởi tạo DatabaseHelper
        dbHelper = DatabaseHelper.getInstance(this)

        anhXaView()
        setupSpinnerPhong()
        xuLySuKien()
    }

    private fun anhXaView() {
        edtHoTen = findViewById(R.id.edt_ho_ten)
        edtCCCD = findViewById(R.id.edt_cccd)
        edtNgaySinh = findViewById(R.id.edt_ngay_sinh)
        edtSDT = findViewById(R.id.edt_sdt)
        edtEmail = findViewById(R.id.edt_email)
        spnPhong = findViewById(R.id.spn_phong)
        btnThem = findViewById(R.id.btn_them)
        btnHuy = findViewById(R.id.btn_huy)
    }

    private fun setupSpinnerPhong() {
        // SỬA: Lấy danh sách phòng trống từ DatabaseHelper
        val tatCaPhong = dbHelper.layTatCaPhong()
        phongList = tatCaPhong.filter {
            val trangThai = it["trang_thai"] as? String ?: ""
            trangThai == "Trống"
        }

        // Tạo danh sách hiển thị
        val displayList = mutableListOf<String>()
        if (phongList.isEmpty()) {
            displayList.add("Không có phòng trống")
        } else {
            phongList.forEach { phong ->
                val maPhong = phong["ma_phong"] as? String ?: ""
                val tenPhong = phong["ten_phong"] as? String ?: ""
                val giaPhong = phong["gia_phong"] as? Double ?: 0.0
                displayList.add("Phòng $maPhong - $tenPhong (${formatTien(giaPhong)}đ/tháng)")
            }
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, displayList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnPhong.adapter = adapter
    }

    private fun xuLySuKien() {
        // Chọn ngày sinh
        edtNgaySinh.setOnClickListener {
            showDatePickerDialog(edtNgaySinh)
        }

        // Nút thêm
        btnThem.setOnClickListener {
            if (validateInput()) {
                themKhachHang()
            }
        }

        // Nút hủy
        btnHuy.setOnClickListener {
            finish()
        }
    }

    private fun showDatePickerDialog(editText: EditText) {
        DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(year, month, day)
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                editText.setText(dateFormat.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun validateInput(): Boolean {
        if (edtHoTen.text.toString().trim().isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập họ tên", Toast.LENGTH_SHORT).show()
            return false
        }
        if (edtSDT.text.toString().trim().isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show()
            return false
        }
        if (phongList.isEmpty()) {
            Toast.makeText(this, "Không có phòng trống!", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun themKhachHang() {
        val selectedPhongIndex = spnPhong.selectedItemPosition

        // Kiểm tra nếu chọn "Không có phòng trống"
        if (selectedPhongIndex < 0 || phongList.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn phòng", Toast.LENGTH_SHORT).show()
            return
        }

        // Lấy phòng đã chọn
        val selectedPhong = phongList[selectedPhongIndex]
        val maPhong = selectedPhong["ma_phong"] as? String ?: ""
        val tenPhong = selectedPhong["ten_phong"] as? String ?: ""
        val giaPhong = selectedPhong["gia_phong"] as? Double ?: 0.0
        val tienCoc = selectedPhong["tien_coc"] as? Double ?: 0.0

        // Tạo ContentValues cho khách hàng
        val khachHangId = UUID.randomUUID().toString()
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val khachHangValues = android.content.ContentValues().apply {
            put("id", khachHangId)
            put("ho_ten", edtHoTen.text.toString().trim())
            put("cccd", edtCCCD.text.toString().trim())
            put("ngay_sinh", edtNgaySinh.text.toString().trim())
            put("gioi_tinh", "Nam") // Mặc định
            put("sdt", edtSDT.text.toString().trim())
            put("email", edtEmail.text.toString().trim())
            put("dia_chi", "") // Có thể thêm sau
            put("nghe_nghiep", "") // Có thể thêm sau
            put("ma_phong", maPhong)
            put("ten_phong", tenPhong)
            put("gia_phong", giaPhong)
            put("ngay_bat_dau", currentDate)
            put("ngay_ket_thuc", "")
            put("tien_coc", tienCoc)
            put("trang_thai", "Đang thuê")
            put("nguoi_lien_he", "")
            put("sdt_lien_he", "")
            put("ghi_chu", "")
            put("anh_cccd_truoc", "")
            put("anh_cccd_sau", "")
            put("ngay_tao", currentDate)
        }

        // SỬA: Thêm khách hàng vào Database bằng DatabaseHelper
        val result = themKhachHangVaoDatabase(khachHangValues)

        if (result != -1L) {
            // Cập nhật trạng thái phòng
            val rowsUpdated = capNhatTrangThaiPhong(
                maPhong = maPhong,
                trangThai = "Đang thuê",
                khachHangId = khachHangId,
                tenKhachHang = edtHoTen.text.toString().trim(),
                ngayBatDau = currentDate
            )

            if (rowsUpdated > 0) {
                Toast.makeText(this, "Thêm khách hàng thành công!", Toast.LENGTH_SHORT).show()

                // Tạo Intent để trả về dữ liệu
                val data = Intent().apply {
                    putExtra("KHACH_HANG_MOI", true)
                    putExtra("TEN_KHACH", edtHoTen.text.toString().trim())
                }
                setResult(RESULT_OK, data)
                finish()
            } else {
                // Nếu cập nhật phòng thất bại, xóa khách hàng vừa thêm
                xoaKhachHang(khachHangId)
                Toast.makeText(this, "Lỗi cập nhật trạng thái phòng!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Thêm khách hàng thất bại!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun themKhachHangVaoDatabase(values: android.content.ContentValues): Long {
        val db = dbHelper.writableDatabase
        return db.insert("KhachHang", null, values)
    }

    private fun capNhatTrangThaiPhong(
        maPhong: String,
        trangThai: String,
        khachHangId: String,
        tenKhachHang: String,
        ngayBatDau: String
    ): Int {
        val db = dbHelper.writableDatabase
        val values = android.content.ContentValues().apply {
            put("trang_thai", trangThai)
            put("khach_hang_id", khachHangId)
            put("ten_khach_hang", tenKhachHang)
            put("ngay_bat_dau_thue", ngayBatDau)
        }
        return db.update("Phong", values, "ma_phong = ?", arrayOf(maPhong))
    }

    private fun xoaKhachHang(khachHangId: String): Int {
        val db = dbHelper.writableDatabase
        return db.delete("KhachHang", "id = ?", arrayOf(khachHangId))
    }

    private fun formatTien(soTien: Double): String {
        return String.format("%,.0f", soTien).replace(",", ".")
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}