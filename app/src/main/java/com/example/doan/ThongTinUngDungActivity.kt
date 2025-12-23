package com.example.doan

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class ThongTinUngDungActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_thong_tin_ung_dung)

        // Ánh xạ nút đóng
        val btnDong = findViewById<Button>(R.id.btnDong)

        btnDong.setOnClickListener {
            finish() // Đóng màn hình khi bấm nút Đóng
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}