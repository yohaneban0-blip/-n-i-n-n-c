package com.example.doan

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.doan.utility.ShareGPreference
import com.google.android.material.textfield.TextInputEditText
import android.util.Log

class ChinhSuaThongTinActivity : AppCompatActivity() {

    private lateinit var edtHoTen: TextInputEditText
    private lateinit var edtEmail: TextInputEditText
    private lateinit var edtSoDienThoai: TextInputEditText
    private lateinit var btnLuu: Button
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chinh_sua_thong_tin)

        // Ánh xạ view
        edtHoTen = findViewById(R.id.edtHoTen)
        edtEmail = findViewById(R.id.edtEmail)
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai)
        btnLuu = findViewById(R.id.btnLuu)
        btnBack = findViewById(R.id.btnBack)

        // Load dữ liệu hiện tại
        loadDuLieuHienTai()

        // Nút Back
        btnBack.setOnClickListener {
            finish()
        }

        // Nút Lưu
        btnLuu.setOnClickListener {
            luuThongTin()
        }
    }

    private fun loadDuLieuHienTai() {
        try {
            // Lấy thông tin hiện tại từ ShareGPreference
            val (email, ten, sdt) = ShareGPreference.layThongTinHienThi(this)

            Log.d("DEBUG_CHINHSUA", "Email: $email, Tên: $ten, SĐT: $sdt")

            // KIỂM TRA NẾU NULL THÌ HIỂN THỊ MESSAGE
            if (email.isNullOrEmpty()) {
                Toast.makeText(this, "Chưa đăng nhập hoặc không có thông tin", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            edtHoTen.setText(ten ?: "")
            edtEmail.setText(email ?: "")
            edtSoDienThoai.setText(sdt ?: "")

            // LOG ĐỂ DEBUG
            Log.d("DEBUG_CHINHSUA", "Đã set text: Tên=${edtHoTen.text}, Email=${edtEmail.text}, SĐT=${edtSoDienThoai.text}")

        } catch (e: Exception) {
            Log.e("DEBUG_CHINHSUA", "Lỗi khi load dữ liệu: ${e.message}")
            Toast.makeText(this, "Lỗi tải thông tin", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun luuThongTin() {
        try {
            val hoTen = edtHoTen.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val soDienThoai = edtSoDienThoai.text.toString().trim()

            // Kiểm tra dữ liệu
            if (hoTen.isEmpty()) {
                edtHoTen.error = "Vui lòng nhập họ tên"
                return
            }

            if (email.isEmpty()) {
                edtEmail.error = "Vui lòng nhập email"
                return
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                edtEmail.error = "Email không hợp lệ"
                return
            }

            if (soDienThoai.isEmpty()) {
                edtSoDienThoai.error = "Vui lòng nhập số điện thoại"
                return
            }

            if (soDienThoai.length < 10) {
                edtSoDienThoai.error = "Số điện thoại phải có ít nhất 10 số"
                return
            }

            Log.d("DEBUG_CHINHSUA", "Đang lưu: $hoTen, $email, $soDienThoai")

            // Lưu thông tin
            val success = ShareGPreference.luuThongTinCaNhan(
                this,
                hoTen = hoTen,
                email = email,
                sdt = soDienThoai
            )

            if (success) {
                Toast.makeText(this, "Lưu thông tin thành công!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Lưu thông tin thất bại!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("DEBUG_CHINHSUA", "Lỗi khi lưu: ${e.message}")
            Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}