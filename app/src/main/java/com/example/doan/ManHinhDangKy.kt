package com.example.doan

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.example.doan.model.NguoiDung
import com.example.doan.utility.ShareGPreference
import com.example.doan.utility.XuLyChuoi

class ManHinhDangKy : AppCompatActivity() {

    private lateinit var nhapHoTen: EditText
    private lateinit var nhapEmail: EditText
    private lateinit var nhapSoDienThoai: EditText
    private lateinit var nhapMatKhau: EditText
    private lateinit var nhapLaiMatKhau: EditText
    private lateinit var nutDangKy: Button
    private lateinit var nutChuyenDangNhap: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dangky)

        // Ánh xạ view
        nhapHoTen = findViewById(R.id.nhap_ho_ten)
        nhapEmail = findViewById(R.id.nhap_email_dang_ky)
        nhapSoDienThoai = findViewById(R.id.nhap_so_dien_thoai)
        nhapMatKhau = findViewById(R.id.nhap_mat_khau_dang_ky)
        nhapLaiMatKhau = findViewById(R.id.nhap_lai_mat_khau)
        nutDangKy = findViewById(R.id.nut_dang_ky)
        nutChuyenDangNhap = findViewById(R.id.nut_chuyen_dang_nhap)

        nutDangKy.setOnClickListener {
            dangKy()
        }

        nutChuyenDangNhap.setOnClickListener {
            val intent = Intent(this, ManHinhDangNhap::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun dangKy() {
        val hoTen = nhapHoTen.text.toString().trim()
        val email = nhapEmail.text.toString().trim()
        val soDienThoai = nhapSoDienThoai.text.toString().trim()
        val matKhau = nhapMatKhau.text.toString().trim()
        val nhapLaiMatKhauValue = nhapLaiMatKhau.text.toString().trim()

        if (!kiemTraDuLieu(hoTen, email, soDienThoai, matKhau, nhapLaiMatKhauValue)) {
            return
        }

        // Kiểm tra email tồn tại
        if (ShareGPreference.kiemTraEmailTonTai(this, email)) {
            Toast.makeText(this, "Email đã tồn tại", Toast.LENGTH_SHORT).show()
            return
        }

        // Tạo đối tượng người dùng mới
        val nguoiDungMoi = NguoiDung(
            tenDangNhap = email,
            matKhau = matKhau,
            hoTen = hoTen,
            email = email,
            sdt = soDienThoai
        )

        // Lưu thông tin người dùng vào danh sách
        ShareGPreference.luuThongTinNguoiDung(this, nguoiDungMoi)

        // QUAN TRỌNG: Chỉ lưu thông tin tên và email, KHÔNG lưu trạng thái đăng nhập
        // Đăng ký xong phải đăng nhập lại
        ShareGPreference.luuEmail(this, email)  // Chỉ để dễ đăng nhập lại
        ShareGPreference.luuTenNguoiDung(this, hoTen) // Lưu tên để sau này lấy ra hiển thị

        Toast.makeText(this, getString(R.string.dang_ky_thanh_cong), Toast.LENGTH_SHORT).show()
        Toast.makeText(this, "Vui lòng đăng nhập để tiếp tục", Toast.LENGTH_SHORT).show()

        // Quay lại màn hình đăng nhập (KHÔNG vào thẳng app)
        val intent = Intent(this, ManHinhDangNhap::class.java)
        // Có thể truyền email sang cho dễ đăng nhập lại
        intent.putExtra("email_da_dang_ky", email)
        startActivity(intent)
        finish()
    }

    private fun kiemTraDuLieu(
        hoTen: String,
        email: String,
        soDienThoai: String,
        matKhau: String,
        nhapLaiMatKhauValue: String
    ): Boolean {
        nhapHoTen.error = null
        nhapEmail.error = null
        nhapSoDienThoai.error = null
        nhapMatKhau.error = null
        nhapLaiMatKhau.error = null

        if (hoTen.isEmpty()) {
            nhapHoTen.error = getString(R.string.loi_ho_ten_trong)
            return false
        }
        if (email.isEmpty()) {
            nhapEmail.error = getString(R.string.loi_email_trong)
            return false
        }
        if (!XuLyChuoi.kiemTraEmail(email)) {
            nhapEmail.error = getString(R.string.loi_email_khong_hop_le)
            return false
        }
        if (soDienThoai.isEmpty()) {
            nhapSoDienThoai.error = getString(R.string.loi_sdt_trong)
            return false
        }
        if (!XuLyChuoi.kiemTraSoDienThoai(soDienThoai)) {
            nhapSoDienThoai.error = "Số điện thoại không hợp lệ"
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
        if (nhapLaiMatKhauValue.isEmpty()) {
            nhapLaiMatKhau.error = "Vui lòng nhập lại mật khẩu"
            return false
        }
        if (matKhau != nhapLaiMatKhauValue) {
            nhapLaiMatKhau.error = getString(R.string.loi_mat_khau_khong_khop)
            return false
        }
        return true
    }
}