package com.example.doan

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class TroGiupActivity : AppCompatActivity() {

    private lateinit var edtPhanHoi: EditText
    private lateinit var btnGuiPhanHoi: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tro_giup)

        // Ánh xạ view
        edtPhanHoi = findViewById(R.id.edtPhanHoi)
        btnGuiPhanHoi = findViewById(R.id.btnGuiPhanHoi)

        // Xử lý sự kiện gửi phản hồi
        btnGuiPhanHoi.setOnClickListener {
            val noiDung = edtPhanHoi.text.toString().trim()

            if (noiDung.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập phản hồi", Toast.LENGTH_SHORT).show()
            } else {
                // Fake gửi phản hồi - chỉ hiển thị thông báo
                edtPhanHoi.text.clear()
                Toast.makeText(this, "✅ Cảm ơn bạn đã phản hồi!", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}