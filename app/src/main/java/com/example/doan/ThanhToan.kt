package com.example.doan.model

import java.util.*

data class ThanhToan(
    val id: String,  // 🔥 String
    val hoaDonId: String,  // 🔥 String
    val maGiaoDich: String,
    val phuongThuc: String,  // "Tiền mặt", "Chuyển khoản", "Ví điện tử"
    val soTien: Double,  // 🔥 Đổi Long thành Double
    val ngayThanhToan: String,
    val ghiChu: String = ""
) {
    companion object {
        fun generateMaGiaoDich(): String {
            val timestamp = System.currentTimeMillis()
            return "TT_${timestamp}"
        }
    }
}