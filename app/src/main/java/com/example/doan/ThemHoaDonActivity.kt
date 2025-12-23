package com.example.doan

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class ThemHoaDonActivity : AppCompatActivity() {

    // Spinner
    private lateinit var spinnerMaPhong: Spinner
    private lateinit var spinnerThang: Spinner

    // EditText
    private lateinit var editTenKhachHang: EditText
    private lateinit var editDienSoMoi: EditText
    private lateinit var editDienSoCu: EditText
    private lateinit var editNuocSoMoi: EditText
    private lateinit var editNuocSoCu: EditText

    // TextView
    private lateinit var txtDonGiaDien: TextView
    private lateinit var txtDonGiaNuoc: TextView
    private lateinit var txtTongTienDien: TextView
    private lateinit var txtTongTienNuoc: TextView
    private lateinit var txtTongCong: TextView

    // Button
    private lateinit var btnLuu: Button
    private lateinit var btnLamMoi: Button
    private lateinit var btnThoat: Button

    private lateinit var dbHelper: DatabaseHelper

    // Danh sách phòng
    private var danhSachPhong: List<HashMap<String, Any>> = emptyList()

    // Đơn giá
    private val DON_GIA_DIEN = 3500.0
    private val DON_GIA_NUOC = 12000.0

    // Năm hiện tại - SỬA THÀNH 2025
    private val NAM_HIEN_TAI = 2025

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_them_hoa_don)

        Log.d("ThemHoaDonActivity", "=== BẮT ĐẦU ACTIVITY ===")

        try {
            dbHelper = DatabaseHelper.getInstance(this)
            anhXaView()
            kiemTraVaTaiDuLieu()
            Log.d("ThemHoaDonActivity", "✅ Activity khởi tạo thành công")

        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "❌ LỖI KHỞI TẠO: ${e.message}", e)
            Toast.makeText(this, "Lỗi khởi tạo: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun kiemTraVaTaiDuLieu() {
        danhSachPhong = dbHelper.layTatCaPhong()
        Log.d("ThemHoaDonActivity", "Số phòng trong database: ${danhSachPhong.size}")

        if (danhSachPhong.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Thông báo")
                .setMessage("Chưa có phòng nào. Bạn có muốn thêm phòng mẫu?")
                .setPositiveButton("Có") { dialog, which ->
                    themPhongMau()
                    recreate()
                }
                .setNegativeButton("Không") { dialog, which ->
                    finish()
                }
                .setCancelable(false)
                .show()
            return
        }

        setupSpinner()
        xuLySuKien()
        setupTinhToanTuDong()
    }

    private fun themPhongMau() {
        try {
            dbHelper.themPhong("P101", "Phòng 101", 20.0, 1500000.0, 3000000.0, "Phòng đơn", "Trống")
            dbHelper.themPhong("P102", "Phòng 102", 25.0, 1800000.0, 3600000.0, "Phòng đôi", "Trống")
            dbHelper.themPhong("P103", "Phòng 103", 18.0, 1300000.0, 2600000.0, "Phòng nhỏ", "Trống")

            Toast.makeText(this, "✅ Đã thêm 3 phòng mẫu", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "Lỗi thêm phòng mẫu: ${e.message}")
        }
    }

    private fun anhXaView() {
        Log.d("ThemHoaDonActivity", "Ánh xạ view...")

        try {
            spinnerMaPhong = findViewById(R.id.spinner_ma_phong)
            spinnerThang = findViewById(R.id.spinner_thang)

            editTenKhachHang = findViewById(R.id.edit_ten_khach_hang)
            editDienSoMoi = findViewById(R.id.edit_dien_so_moi)
            editDienSoCu = findViewById(R.id.edit_dien_so_cu)
            editNuocSoMoi = findViewById(R.id.edit_nuoc_so_moi)
            editNuocSoCu = findViewById(R.id.edit_nuoc_so_cu)

            txtDonGiaDien = findViewById(R.id.txt_don_gia_dien)
            txtDonGiaNuoc = findViewById(R.id.txt_don_gia_nuoc)
            txtTongTienDien = findViewById(R.id.txt_tong_tien_dien)
            txtTongTienNuoc = findViewById(R.id.txt_tong_tien_nuoc)
            txtTongCong = findViewById(R.id.txt_tong_cong)

            btnLuu = findViewById(R.id.btn_luu)
            btnLamMoi = findViewById(R.id.btn_lam_moi)
            btnThoat = findViewById(R.id.btn_thoat)

            // SỬA: Dùng hàm formatTienHelper thay vì formatSo
            txtDonGiaDien.text = formatTienHelper(DON_GIA_DIEN)
            txtDonGiaNuoc.text = formatTienHelper(DON_GIA_NUOC)

            Log.d("ThemHoaDonActivity", "✅ Đã ánh xạ xong tất cả view")

        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "❌ LỖI ÁNH XẠ VIEW: ${e.message}", e)
            AlertDialog.Builder(this)
                .setTitle("Lỗi ánh xạ view")
                .setMessage("Không tìm thấy view: ${e.message}\n\nKiểm tra lại ID trong layout XML")
                .setPositiveButton("OK") { dialog, which ->
                    finish()
                }
                .show()
            throw e
        }
    }

    private fun setupSpinner() {
        Log.d("ThemHoaDonActivity", "Setup spinner...")

        if (danhSachPhong.isEmpty()) {
            Toast.makeText(this, "Danh sách phòng trống!", Toast.LENGTH_SHORT).show()
            return
        }

        val phongAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            danhSachPhong.map {
                val maPhong = it["ma_phong"] as? String ?: ""
                val tenPhong = it["ten_phong"] as? String ?: ""
                "$maPhong - $tenPhong"
            }
        )
        phongAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerMaPhong.adapter = phongAdapter

        val thangAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            (1..12).map { "Tháng $it" }
        )
        thangAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerThang.adapter = thangAdapter

        val thangHienTai = Calendar.getInstance().get(Calendar.MONTH) + 1
        spinnerThang.setSelection(thangHienTai - 1)

        spinnerMaPhong.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                Log.d("ThemHoaDonActivity", "Chọn phòng ở vị trí: $position")

                if (position in danhSachPhong.indices) {
                    val phong = danhSachPhong[position]
                    val tenKhachHang = phong["ten_khach_hang"] as? String ?: ""
                    editTenKhachHang.setText(tenKhachHang)

                    val maPhong = phong["ma_phong"] as? String ?: ""
                    Log.d("ThemHoaDonActivity", "Đã chọn phòng: $maPhong")
                    layChiSoCuTuDatabase(maPhong)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Không làm gì
            }
        }

        if (danhSachPhong.isNotEmpty()) {
            spinnerMaPhong.setSelection(0, false)
        }

        Log.d("ThemHoaDonActivity", "✅ Đã setup spinner xong")
    }

    private fun layChiSoCuTuDatabase(maPhong: String) {
        try {
            Log.d("ThemHoaDonActivity", "Đang lấy chỉ số cũ cho phòng: $maPhong")

            val hoaDonGanNhat = layHoaDonGanNhatByMaPhong(maPhong)

            if (hoaDonGanNhat != null) {
                val dienSoMoi = hoaDonGanNhat["dien_so_moi"] as? Double ?: 0.0
                val nuocSoMoi = hoaDonGanNhat["nuoc_so_moi"] as? Double ?: 0.0

                editDienSoCu.setText(dienSoMoi.toString())
                editNuocSoCu.setText(nuocSoMoi.toString())

                editDienSoMoi.requestFocus()
                editDienSoMoi.selectAll()

                Log.d("ThemHoaDonActivity", "Đã điền số cũ: điện=$dienSoMoi, nước=$nuocSoMoi")
            } else {
                editDienSoCu.setText("0")
                editNuocSoCu.setText("0")
                editDienSoMoi.requestFocus()
            }
        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "Lỗi lấy số cũ: ${e.message}")
            editDienSoCu.setText("0")
            editNuocSoCu.setText("0")
        }
    }

    private fun layHoaDonGanNhatByMaPhong(maPhong: String): HashMap<String, Any>? {
        return try {
            val tatCaHoaDon = dbHelper.layTatCaHoaDon()
            val hoaDonPhong = tatCaHoaDon.filter {
                val hoaDonMaPhong = it["ma_phong"] as? String ?: ""
                hoaDonMaPhong == maPhong
            }

            hoaDonPhong.maxByOrNull {
                val nam = it["nam"] as? Int ?: 0
                val thang = it["thang"] as? Int ?: 0
                nam * 100 + thang
            }
        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "Lỗi lấy hóa đơn gần nhất: ${e.message}")
            null
        }
    }

    private fun setupTinhToanTuDong() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                tinhToanTongTien()
            }
        }

        editDienSoMoi.addTextChangedListener(textWatcher)
        editDienSoCu.addTextChangedListener(textWatcher)
        editNuocSoMoi.addTextChangedListener(textWatcher)
        editNuocSoCu.addTextChangedListener(textWatcher)

        Log.d("ThemHoaDonActivity", "✅ Đã setup tính toán tự động")
    }

    private fun tinhToanTongTien() {
        try {
            val dienSoMoi = editDienSoMoi.text.toString().toDoubleOrNull() ?: 0.0
            val dienSoCu = editDienSoCu.text.toString().toDoubleOrNull() ?: 0.0
            val soDien = dienSoMoi - dienSoCu
            val tienDien = if (soDien > 0) soDien * DON_GIA_DIEN else 0.0

            val nuocSoMoi = editNuocSoMoi.text.toString().toDoubleOrNull() ?: 0.0
            val nuocSoCu = editNuocSoCu.text.toString().toDoubleOrNull() ?: 0.0
            val soNuoc = nuocSoMoi - nuocSoCu
            val tienNuoc = if (soNuoc > 0) soNuoc * DON_GIA_NUOC else 0.0

            val tongCong = tienDien + tienNuoc

            // SỬA: Dùng formatTienHelper thay vì formatTien
            txtTongTienDien.text = "Điện: ${formatTienHelper(tienDien)} đ"
            txtTongTienNuoc.text = "Nước: ${formatTienHelper(tienNuoc)} đ"
            txtTongCong.text = "TỔNG CỘNG: ${formatTienHelper(tongCong)} đ"

        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "Lỗi tính toán: ${e.message}")
            txtTongTienDien.text = "Điện: 0 đ"
            txtTongTienNuoc.text = "Nước: 0 đ"
            txtTongCong.text = "TỔNG CỘNG: 0 đ"
        }
    }

    private fun xuLySuKien() {
        btnLuu.setOnClickListener {
            Log.d("ThemHoaDonActivity", "Nhấn nút LƯU")
            if (kiemTraDuLieu()) {
                luuHoaDon()
            }
        }

        btnLamMoi.setOnClickListener {
            Log.d("ThemHoaDonActivity", "Nhấn nút LÀM MỚI")
            lamMoiDuLieu()
        }

        btnThoat.setOnClickListener {
            Log.d("ThemHoaDonActivity", "Nhấn nút THOÁT")
            finish()
        }

        Log.d("ThemHoaDonActivity", "✅ Đã setup xử lý sự kiện")
    }

    private fun kiemTraDuLieu(): Boolean {
        if (spinnerMaPhong.selectedItemPosition < 0) {
            Toast.makeText(this, "Vui lòng chọn phòng", Toast.LENGTH_SHORT).show()
            return false
        }

        val tenKH = editTenKhachHang.text.toString().trim()
        if (tenKH.isEmpty()) {
            editTenKhachHang.error = "Vui lòng nhập tên khách hàng"
            editTenKhachHang.requestFocus()
            return false
        }

        val dienSoMoi = editDienSoMoi.text.toString().toDoubleOrNull()
        val dienSoCu = editDienSoCu.text.toString().toDoubleOrNull()

        if (dienSoMoi == null || dienSoMoi <= 0) {
            editDienSoMoi.error = "Vui lòng nhập số điện mới hợp lệ"
            editDienSoMoi.requestFocus()
            return false
        }

        if (dienSoCu == null) {
            editDienSoCu.error = "Số điện cũ không hợp lệ"
            editDienSoCu.requestFocus()
            return false
        }

        if (dienSoMoi < dienSoCu) {
            editDienSoMoi.error = "Số mới phải lớn hơn số cũ"
            editDienSoMoi.requestFocus()
            return false
        }

        val nuocSoMoi = editNuocSoMoi.text.toString().toDoubleOrNull()
        val nuocSoCu = editNuocSoCu.text.toString().toDoubleOrNull()

        if (nuocSoMoi == null || nuocSoMoi <= 0) {
            editNuocSoMoi.error = "Vui lòng nhập số nước mới hợp lệ"
            editNuocSoMoi.requestFocus()
            return false
        }

        if (nuocSoCu == null) {
            editNuocSoCu.error = "Số nước cũ không hợp lệ"
            editNuocSoCu.requestFocus()
            return false
        }

        if (nuocSoMoi < nuocSoCu) {
            editNuocSoMoi.error = "Số mới phải lớn hơn số cũ"
            editNuocSoMoi.requestFocus()
            return false
        }

        return true
    }

    private fun luuHoaDon() {
        try {
            val selectedPosition = spinnerMaPhong.selectedItemPosition
            if (selectedPosition !in danhSachPhong.indices) {
                Toast.makeText(this, "Vui lòng chọn phòng hợp lệ", Toast.LENGTH_SHORT).show()
                return
            }

            val phong = danhSachPhong[selectedPosition]
            val thang = spinnerThang.selectedItemPosition + 1
            val nam = NAM_HIEN_TAI  // SỬA: Dùng NAM_HIEN_TAI thay vì Calendar
            val maPhong = phong["ma_phong"] as? String ?: ""

            Log.d("ThemHoaDonActivity", "Chuẩn bị lưu hóa đơn cho phòng: $maPhong, tháng $thang/$nam")

            if (kiemTraHoaDonDaTonTai(maPhong, thang, nam)) {
                AlertDialog.Builder(this)
                    .setTitle("Cảnh báo")
                    .setMessage("Phòng $maPhong đã có hóa đơn tháng $thang/$nam. Bạn có muốn cập nhật không?")
                    .setPositiveButton("Có") { dialog, which ->
                        xoaHoaDonCu(maPhong, thang, nam)
                        themHoaDonMoi(phong, thang, nam)
                    }
                    .setNegativeButton("Không", null)
                    .show()
                return
            }

            themHoaDonMoi(phong, thang, nam)

        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "Lỗi trong luuHoaDon: ${e.message}", e)
            Toast.makeText(this, "Lỗi lưu hóa đơn: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun kiemTraHoaDonDaTonTai(maPhong: String, thang: Int, nam: Int): Boolean {
        return try {
            val tatCaHoaDon = dbHelper.layTatCaHoaDon()
            tatCaHoaDon.any {
                val hoaDonMaPhong = it["ma_phong"] as? String ?: ""
                val hoaDonThang = it["thang"] as? Int ?: 0
                val hoaDonNam = it["nam"] as? Int ?: 0
                hoaDonMaPhong == maPhong && hoaDonThang == thang && hoaDonNam == nam
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun xoaHoaDonCu(maPhong: String, thang: Int, nam: Int) {
        try {
            val tatCaHoaDon = dbHelper.layTatCaHoaDon()
            val hoaDonCu = tatCaHoaDon.find {
                val hoaDonMaPhong = it["ma_phong"] as? String ?: ""
                val hoaDonThang = it["thang"] as? Int ?: 0
                val hoaDonNam = it["nam"] as? Int ?: 0
                hoaDonMaPhong == maPhong && hoaDonThang == thang && hoaDonNam == nam
            }

            hoaDonCu?.let {
                val id = it["id"] as? String ?: return
                dbHelper.xoaHoaDon(id)
            }
        } catch (e: Exception) {
            // Bỏ qua lỗi
        }
    }

    private fun themHoaDonMoi(phong: HashMap<String, Any>, thang: Int, nam: Int) {
        try {
            val dienSoMoi = editDienSoMoi.text.toString().toDouble()
            val dienSoCu = editDienSoCu.text.toString().toDouble()
            val soDien = dienSoMoi - dienSoCu
            val tienDien = if (soDien > 0) soDien * DON_GIA_DIEN else 0.0

            val nuocSoMoi = editNuocSoMoi.text.toString().toDouble()
            val nuocSoCu = editNuocSoCu.text.toString().toDouble()
            val soNuoc = nuocSoMoi - nuocSoCu
            val tienNuoc = if (soNuoc > 0) soNuoc * DON_GIA_NUOC else 0.0

            val tongTien = tienDien + tienNuoc

            val maPhong = phong["ma_phong"] as? String ?: ""
            val tenPhong = phong["ten_phong"] as? String ?: ""
            val tenKhachHang = editTenKhachHang.text.toString().trim()

            Log.d("ThemHoaDonActivity", "=== CHUẨN BỊ LƯU HÓA ĐƠN ===")
            Log.d("ThemHoaDonActivity", "• Mã phòng: $maPhong")
            Log.d("ThemHoaDonActivity", "• Tên phòng: $tenPhong")
            Log.d("ThemHoaDonActivity", "• Khách hàng: $tenKhachHang")
            Log.d("ThemHoaDonActivity", "• Tháng/Năm: $thang/$nam")
            Log.d("ThemHoaDonActivity", "• Tổng tiền: ${formatTienHelper(tongTien)}")

            val result = dbHelper.themHoaDon(
                id = UUID.randomUUID().toString(),
                maPhong = maPhong,
                tenPhong = tenPhong,
                tenKhachHang = tenKhachHang,
                thang = thang,
                nam = nam,
                dienSoCu = dienSoCu,
                dienSoMoi = dienSoMoi,
                donGiaDien = DON_GIA_DIEN,
                nuocSoCu = nuocSoCu,
                nuocSoMoi = nuocSoMoi,
                donGiaNuoc = DON_GIA_NUOC,
                tongTien = tongTien,
                daThanhToan = false
            )

            Log.d("ThemHoaDonActivity", "Kết quả lưu database: $result (${if (result != -1L) "THÀNH CÔNG" else "THẤT BẠI"})")

            if (result != -1L) {
                Toast.makeText(this, "✅ Đã lưu hóa đơn thành công!", Toast.LENGTH_SHORT).show()

                kiemTraHoaDonVuaThem(maPhong, thang, nam)

                AlertDialog.Builder(this)
                    .setTitle("Thành công")
                    .setMessage("Hóa đơn đã được lưu. Bạn có muốn thêm hóa đơn mới?")
                    .setPositiveButton("Có") { dialog, which ->
                        lamMoiDuLieu()
                    }
                    .setNegativeButton("Không") { dialog, which ->
                        setResult(RESULT_OK)
                        finish()
                    }
                    .show()
            } else {
                Log.e("ThemHoaDonActivity", "❌ Lỗi khi insert vào database!")
                Toast.makeText(this, "❌ Lỗi khi lưu hóa đơn!", Toast.LENGTH_SHORT).show()
                kiemTraLoiDatabase()
            }

        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "Lỗi tạo hóa đơn: ${e.message}", e)
            Toast.makeText(this, "Lỗi tạo hóa đơn: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun kiemTraHoaDonVuaThem(maPhong: String, thang: Int, nam: Int) {
        try {
            val tatCaHoaDon = dbHelper.layTatCaHoaDon()
            val hoaDonMoi = tatCaHoaDon.find {
                val hoaDonMaPhong = it["ma_phong"] as? String ?: ""
                val hoaDonThang = it["thang"] as? Int ?: 0
                val hoaDonNam = it["nam"] as? Int ?: 0
                hoaDonMaPhong == maPhong && hoaDonThang == thang && hoaDonNam == nam
            }

            if (hoaDonMoi != null) {
                Log.d("ThemHoaDonActivity", "✅ KIỂM TRA: Hóa đơn đã có trong database!")
                Log.d("ThemHoaDonActivity", "  - ID: ${hoaDonMoi["id"]}")
                Log.d("ThemHoaDonActivity", "  - Tổng tiền: ${hoaDonMoi["tong_tien"]}")
            } else {
                Log.w("ThemHoaDonActivity", "⚠️ KIỂM TRA: KHÔNG tìm thấy hóa đơn vừa thêm!")
            }
        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "Lỗi khi kiểm tra hóa đơn: ${e.message}")
        }
    }

    private fun kiemTraLoiDatabase() {
        try {
            val db = dbHelper.readableDatabase
            val cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='HoaDon'",
                null
            )
            val tableExists = cursor.use { it.count > 0 }

            Log.d("ThemHoaDonActivity", "Bảng HoaDon tồn tại: $tableExists")

            if (tableExists) {
                val cursor2 = db.rawQuery("SELECT COUNT(*) FROM HoaDon", null)
                val count = cursor2.use {
                    if (it.moveToFirst()) it.getInt(0) else 0
                }
                Log.d("ThemHoaDonActivity", "Tổng số hóa đơn trong database: $count")
            }
        } catch (e: Exception) {
            Log.e("ThemHoaDonActivity", "Lỗi kiểm tra database: ${e.message}")
        }
    }

    private fun lamMoiDuLieu() {
        val currentPhong = spinnerMaPhong.selectedItemPosition

        editTenKhachHang.text.clear()
        editDienSoMoi.text.clear()
        editDienSoCu.text.clear()
        editNuocSoMoi.text.clear()
        editNuocSoCu.text.clear()

        txtTongTienDien.text = "Điện: 0 đ"
        txtTongTienNuoc.text = "Nước: 0 đ"
        txtTongCong.text = "TỔNG CỘNG: 0 đ"

        if (currentPhong in danhSachPhong.indices) {
            spinnerMaPhong.setSelection(currentPhong)
            val maPhong = danhSachPhong[currentPhong]["ma_phong"] as? String ?: ""
            layChiSoCuTuDatabase(maPhong)
        }

        editDienSoMoi.requestFocus()
        Toast.makeText(this, "Đã làm mới dữ liệu", Toast.LENGTH_SHORT).show()
    }

    // THÊM HÀM FORMAT VÀO ĐÂY
    private fun formatTienHelper(soTien: Double): String {
        return try {
            String.format("%,.0f", soTien).replace(",", ".")
        } catch (e: Exception) {
            soTien.toString()
        }
    }
}