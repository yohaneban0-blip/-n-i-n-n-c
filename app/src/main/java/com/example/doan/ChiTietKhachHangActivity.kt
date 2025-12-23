package com.example.doan

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ChiTietKhachHangActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chi_tiet_khach_hang)

        dbHelper = DatabaseHelper.getInstance(this)

        val khachHangId = intent.getStringExtra("KHACH_HANG_ID") ?: ""

        if (khachHangId.isEmpty()) {
            Toast.makeText(this, "Không có ID khách hàng", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadChiTietKhachHang(khachHangId)
    }

    private fun loadChiTietKhachHang(id: String) {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM KhachHang WHERE id = ?",
            arrayOf(id)
        )

        cursor.use {
            if (it.moveToFirst()) {
                findViewById<TextView>(R.id.tv_ten_khach).text =
                    it.getString(it.getColumnIndexOrThrow("ho_ten"))

                findViewById<TextView>(R.id.tv_sdt).text =
                    it.getString(it.getColumnIndexOrThrow("sdt"))

                findViewById<TextView>(R.id.tv_phong).text =
                    it.getString(it.getColumnIndexOrThrow("ten_phong"))

                findViewById<TextView>(R.id.tv_trang_thai).text =
                    it.getString(it.getColumnIndexOrThrow("trang_thai"))

                findViewById<TextView>(R.id.tv_tien_coc).text =
                    it.getDouble(it.getColumnIndexOrThrow("tien_coc")).toInt().toString() + " đ"
            }
        }
    }
}
