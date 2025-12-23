package com.example.doan

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.example.doan.utility.ShareGPreference
import com.example.doan.utility.XuLyChuoi

class ManHinhDangNhap : AppCompatActivity() {

    private lateinit var nhapEmail: EditText
    private lateinit var nhapMatKhau: EditText
    private lateinit var nutDangNhap: Button
    private lateinit var nutQuenMatKhau: TextView
    private lateinit var nutChuyenDangKy: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dangnhap)

        nhapEmail = findViewById(R.id.nhap_email)
        nhapMatKhau = findViewById(R.id.nhap_mat_khau)
        nutDangNhap = findViewById(R.id.nut_dang_nhap)
        nutQuenMatKhau = findViewById(R.id.nut_quen_mat_khau)
        nutChuyenDangKy = findViewById(R.id.nut_chuyen_dang_ky)

        nutDangNhap.setOnClickListener { dangNhap() }

        nutQuenMatKhau.setOnClickListener {
            startActivity(Intent(this, ManHinhQuenMatKhau::class.java))
        }

        nutChuyenDangKy.setOnClickListener {
            startActivity(Intent(this, ManHinhDangKy::class.java))
        }

        // Kiểm tra nếu đã đăng nhập thì chuyển thẳng đến màn hình chính
        if (ShareGPreference.daDangNhap(this)) {
            chuyenDenManHinhChinh()
        }

        // Kiểm tra nếu có email từ đăng ký thì điền vào
        val emailDaDangKy = intent.getStringExtra("email_da_dang_ky")
        if (!emailDaDangKy.isNullOrEmpty()) {
            nhapEmail.setText(emailDaDangKy)
            // Focus vào ô mật khẩu để người dùng nhập mật khẩu
            nhapMatKhau.requestFocus()
        }
    }

    private fun dangNhap() {
        val email = nhapEmail.text.toString().trim()
        val matKhau = nhapMatKhau.text.toString().trim()

        if (!kiemTraDuLieu(email, matKhau)) return

        if (kiemTraDangNhap(email, matKhau)) {
            // Lưu trạng thái đăng nhập
            ShareGPreference.luuTrangThaiDangNhap(this, true)
            ShareGPreference.luuEmail(this, email)

            // QUAN TRỌNG: Lấy thông tin người dùng và lưu tên
            val nguoiDung = ShareGPreference.layThongTinNguoiDung(this, email)
            if (nguoiDung != null) {
                ShareGPreference.luuTenNguoiDung(this, nguoiDung.hoTen)
                Toast.makeText(this, "Xin chào, ${nguoiDung.hoTen}!", Toast.LENGTH_SHORT).show()
            }

            Toast.makeText(this, getString(R.string.dang_nhap_thanh_cong), Toast.LENGTH_SHORT).show()
            chuyenDenManHinhChinh()
        } else {
            Toast.makeText(this, "Email hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show()
        }
    }

    private fun kiemTraDuLieu(email: String, matKhau: String): Boolean {
        nhapEmail.error = null
        nhapMatKhau.error = null

        if (email.isEmpty()) {
            nhapEmail.error = getString(R.string.loi_email_trong)
            return false
        }
        if (!XuLyChuoi.kiemTraEmail(email)) {
            nhapEmail.error = getString(R.string.loi_email_khong_hop_le)
            return false
        }
        if (matKhau.isEmpty()) {
            nhapMatKhau.error = getString(R.string.loi_mat_khau_trong)
            return false
        }
        if (matKhau.length < 6) {
            nhapMatKhau.error = "Mật khẩu phải có ít nhất 6 ký tự"
            return false
        }
        return true
    }

    private fun kiemTraDangNhap(email: String, matKhau: String): Boolean {
        val nguoiDung = ShareGPreference.layThongTinNguoiDung(this, email)
        return nguoiDung != null && nguoiDung.matKhau == matKhau
    }

    private fun chuyenDenManHinhChinh() {
        startActivity(Intent(this, ManHinhChinh::class.java))
        finish()
    }
}