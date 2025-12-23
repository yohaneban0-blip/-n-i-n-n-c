package com.example.doan

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.example.doan.R
import com.example.doan.utility.XuLyChuoi

class ManHinhQuenMatKhau : AppCompatActivity() {

    private lateinit var nhapEmail: EditText
    private lateinit var nutGuiEmail: Button
    private lateinit var nutQuayLai: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.man_hinh_quen_mat_khau)

        // Ánh xạ view
        nhapEmail = findViewById(R.id.nhap_email_quen_mat_khau)
        nutGuiEmail = findViewById(R.id.nut_gui_email)
        nutQuayLai = findViewById(R.id.nut_quay_lai_dang_nhap)

        // Xử lý sự kiện
        nutGuiEmail.setOnClickListener {
            guiEmailDatLaiMatKhau()
        }

        nutQuayLai.setOnClickListener {
            val intent = Intent(this, ManHinhDangNhap::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun guiEmailDatLaiMatKhau() {
        val email = nhapEmail.text.toString().trim()

        if (email.isEmpty()) {
            nhapEmail.error = getString(R.string.loi_email_trong)
            return
        }

        if (!XuLyChuoi.kiemTraEmail(email)) {
            nhapEmail.error = getString(R.string.loi_email_khong_hop_le)
            return
        }

        // TODO: Gửi email đặt lại mật khẩu thực tế
        // Tạm thời chỉ hiển thị thông báo

        Toast.makeText(this,
            "Đã gửi email đặt lại mật khẩu đến $email\nVui lòng kiểm tra hộp thư",
            Toast.LENGTH_LONG).show()

        // Quay lại màn hình đăng nhập
        val intent = Intent(this, ManHinhDangNhap::class.java)
        startActivity(intent)
        finish()
    }
}