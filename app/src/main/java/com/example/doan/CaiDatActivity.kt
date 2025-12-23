package com.example.doan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.doan.utility.ShareGPreference

class CaiDatActivity : AppCompatActivity() {

    private lateinit var tvEmail: TextView
    private lateinit var tvHoTen: TextView
    private lateinit var tvSoDienThoai: TextView
    private lateinit var btnChinhSuaThongTin: Button
    private lateinit var btnDoiMatKhau: Button
    private lateinit var btnTaiKhoanNganHang: Button
    private lateinit var switchDarkMode: Switch
    private lateinit var switchThongBao: Switch
    private lateinit var btnXoaHoaDon: Button
    private lateinit var tvPhienBan: TextView
    private lateinit var tvNgayPhatHanh: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cai_dat)

        // Ánh xạ view
        tvEmail = findViewById(R.id.tvEmail)
        tvHoTen = findViewById(R.id.tvHoTen)
        tvSoDienThoai = findViewById(R.id.tvSoDienThoai)
        btnChinhSuaThongTin = findViewById(R.id.btnChinhSuaThongTin)
        btnDoiMatKhau = findViewById(R.id.btnDoiMatKhau)
        btnTaiKhoanNganHang = findViewById(R.id.btnTaiKhoanNganHang)
        switchDarkMode = findViewById(R.id.switchDarkMode)
        switchThongBao = findViewById(R.id.switchThongBao)
        btnXoaHoaDon = findViewById(R.id.btnXoaHoaDon)
        tvPhienBan = findViewById(R.id.tvPhienBan)
        tvNgayPhatHanh = findViewById(R.id.tvNgayPhatHanh)

        // Hiển thị thông tin người dùng
        hienThiThongTinNguoiDung()

        // Sự kiện các nút - ĐÃ SỬA: XÓA COMMENT
        btnChinhSuaThongTin.setOnClickListener {
            Toast.makeText(this, "Mở màn hình chỉnh sửa thông tin", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ChinhSuaThongTinActivity::class.java)
            startActivity(intent)
        }

        btnDoiMatKhau.setOnClickListener {
            Toast.makeText(this, "Mở màn hình đổi mật khẩu", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, DoiMatKhauActivity::class.java)
            startActivity(intent)
        }

        btnTaiKhoanNganHang.setOnClickListener {
            Toast.makeText(this, "Mở màn hình tài khoản ngân hàng", Toast.LENGTH_SHORT).show()
            // Intent(this, TaiKhoanNganHangActivity::class.java).apply { startActivity(this) }
        }

        btnXoaHoaDon.setOnClickListener {
            Toast.makeText(this, "Xóa toàn bộ hóa đơn", Toast.LENGTH_SHORT).show()
            // xoaToanBoHoaDon()
        }

        // Sự kiện switch
        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                Toast.makeText(this, "Đã bật chế độ tối", Toast.LENGTH_SHORT).show()
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                Toast.makeText(this, "Đã bật chế độ sáng", Toast.LENGTH_SHORT).show()
            }
            luuCaiDat()
        }

        switchThongBao.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                Toast.makeText(this, "Đã bật thông báo", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Đã tắt thông báo", Toast.LENGTH_SHORT).show()
            }
            luuCaiDat()
        }

        // Load cài đặt đã lưu
        loadCaiDatDaTao()
    }

    private fun hienThiThongTinNguoiDung() {
        val email = ShareGPreference.layEmail(this)
        val ten = ShareGPreference.layTenNguoiDung(this)

        // Hiển thị email
        if (!email.isNullOrEmpty()) {
            tvEmail.text = email

            // Lấy thêm thông tin để hiển thị SĐT và tên đầy đủ
            val nguoiDung = ShareGPreference.layThongTinNguoiDung(this, email)
            if (nguoiDung != null) {
                if (!nguoiDung.hoTen.isNullOrEmpty()) {
                    tvHoTen.text = nguoiDung.hoTen
                } else {
                    tvHoTen.text = "Chưa cập nhật"
                }

                if (!nguoiDung.sdt.isNullOrEmpty()) {
                    tvSoDienThoai.text = nguoiDung.sdt
                } else {
                    tvSoDienThoai.text = "Chưa cập nhật"
                }
            } else {
                tvHoTen.text = "Chưa cập nhật"
                tvSoDienThoai.text = "Chưa cập nhật"
            }
        } else {
            tvEmail.text = "Chưa đăng nhập"
            tvHoTen.text = "Chưa cập nhật"
            tvSoDienThoai.text = "Chưa cập nhật"
        }
    }

    private fun luuCaiDat() {
        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("dark_mode", switchDarkMode.isChecked)
            putBoolean("thong_bao", switchThongBao.isChecked)
            apply()
        }
    }

    private fun loadCaiDatDaTao() {
        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)
        switchDarkMode.isChecked = prefs.getBoolean("dark_mode", false)
        switchThongBao.isChecked = prefs.getBoolean("thong_bao", true)
    }

    override fun onResume() {
        super.onResume()
        // Cập nhật lại thông tin khi quay lại màn hình
        hienThiThongTinNguoiDung()
    }
}