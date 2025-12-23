package com.example.doan

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DichVuActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var edtGiaDien: EditText
    private lateinit var edtGiaNuoc: EditText
    private lateinit var btnLuu: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dich_vu)

        db = DatabaseHelper.getInstance(this)

        edtGiaDien = findViewById(R.id.edt_gia_dien)
        edtGiaNuoc = findViewById(R.id.edt_gia_nuoc)
        btnLuu = findViewById(R.id.btn_luu)

        loadGia()

        btnLuu.setOnClickListener {
            luuGia()
        }
    }

    private fun loadGia() {
        val dien = db.layDichVuTheoTen("Điện")
        val nuoc = db.layDichVuTheoTen("Nước")

        edtGiaDien.setText(dien?.donGia?.toInt()?.toString() ?: "3500")
        edtGiaNuoc.setText(nuoc?.donGia?.toInt()?.toString() ?: "12000")
    }

    private fun luuGia() {
        val giaDienText = edtGiaDien.text.toString().trim()
        val giaNuocText = edtGiaNuoc.text.toString().trim()

        if (giaDienText.isEmpty() || giaNuocText.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ giá điện và nước", Toast.LENGTH_SHORT).show()
            return
        }

        val giaDien = giaDienText.toDoubleOrNull()
        val giaNuoc = giaNuocText.toDoubleOrNull()

        if (giaDien == null || giaNuoc == null) {
            Toast.makeText(this, "Giá trị không hợp lệ", Toast.LENGTH_SHORT).show()
            return
        }

        // SỬA: Không gán vào biến Boolean nữa
        db.themHoacCapNhatDichVu("Điện", giaDien, "kWh")
        db.themHoacCapNhatDichVu("Nước", giaNuoc, "m³")

        Toast.makeText(this, "✅ Đã lưu đơn giá dịch vụ", Toast.LENGTH_SHORT).show()
        finish()
    }
}
