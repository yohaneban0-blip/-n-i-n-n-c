package com.example.doan

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.doan.utility.ShareGPreference
import com.google.android.material.textfield.TextInputEditText

class DoiMatKhauActivity : AppCompatActivity() {

    private lateinit var edtMatKhauHienTai: TextInputEditText
    private lateinit var edtMatKhauMoi: TextInputEditText
    private lateinit var edtXacNhanMatKhau: TextInputEditText
    private lateinit var btnDoiMatKhau: Button
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doi_mat_khau)

        // Ánh xạ view
        edtMatKhauHienTai = findViewById(R.id.edtMatKhauHienTai)
        edtMatKhauMoi = findViewById(R.id.edtMatKhauMoi)
        edtXacNhanMatKhau = findViewById(R.id.edtXacNhanMatKhau)
        btnDoiMatKhau = findViewById(R.id.btnDoiMatKhau)
        btnBack = findViewById(R.id.btnBack)

        // Nút Back
        btnBack.setOnClickListener {
            finish()
        }

        // Nút Đổi mật khẩu
        btnDoiMatKhau.setOnClickListener {
            doiMatKhau()
        }
    }

    private fun doiMatKhau() {
        val matKhauHienTai = edtMatKhauHienTai.text.toString().trim()
        val matKhauMoi = edtMatKhauMoi.text.toString().trim()
        val xacNhanMatKhau = edtXacNhanMatKhau.text.toString().trim()

        // Kiểm tra dữ liệu
        if (matKhauHienTai.isEmpty()) {
            edtMatKhauHienTai.error = "Vui lòng nhập mật khẩu hiện tại"
            return
        }

        if (matKhauMoi.isEmpty()) {
            edtMatKhauMoi.error = "Vui lòng nhập mật khẩu mới"
            return
        }

        if (matKhauMoi.length < 6) {
            edtMatKhauMoi.error = "Mật khẩu phải có ít nhất 6 ký tự"
            return
        }

        if (xacNhanMatKhau.isEmpty()) {
            edtXacNhanMatKhau.error = "Vui lòng xác nhận mật khẩu"
            return
        }

        if (matKhauMoi != xacNhanMatKhau) {
            edtXacNhanMatKhau.error = "Mật khẩu xác nhận không khớp"
            return
        }

        // Kiểm tra mật khẩu hiện tại
        val email = ShareGPreference.layEmail(this)
        if (email.isNullOrEmpty()) {
            Toast.makeText(this, "Không tìm thấy thông tin đăng nhập", Toast.LENGTH_SHORT).show()
            return
        }

        // Kiểm tra mật khẩu hiện tại
        if (!ShareGPreference.kiemTraMatKhauHienTai(this, email, matKhauHienTai)) {
            edtMatKhauHienTai.error = "Mật khẩu hiện tại không đúng"
            return
        }

        // Đổi mật khẩu
        val success = ShareGPreference.doiMatKhau(this, email, matKhauMoi)

        if (success) {
            Toast.makeText(this, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Đổi mật khẩu thất bại!", Toast.LENGTH_SHORT).show()
        }
    }
}