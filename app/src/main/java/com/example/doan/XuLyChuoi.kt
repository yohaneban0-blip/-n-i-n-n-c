package com.example.doan.utility

import java.text.NumberFormat
import java.util.Locale
import java.util.regex.Pattern

class XuLyChuoi {

    companion object {
        // Kiểm tra định dạng email
        fun kiemTraEmail(email: String): Boolean {
            val pattern = Pattern.compile(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
            )
            return pattern.matcher(email).matches()
        }

        // Kiểm tra số điện thoại
        fun kiemTraSoDienThoai(soDienThoai: String): Boolean {
            val pattern = Pattern.compile("^[0-9]{10,11}$")
            return pattern.matcher(soDienThoai).matches()
        }

        // Kiểm tra mật khẩu mạnh
        fun kiemTraMatKhauManh(matKhau: String): Boolean {
            // Ít nhất 8 ký tự, có chữ hoa, chữ thường, số và ký tự đặc biệt
            val pattern = Pattern.compile(
                "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$"
            )
            return pattern.matcher(matKhau).matches()
        }

        // 🔥 THÊM HÀM FORMAT TIỀN VND
        fun formatVND(soTien: Double): String {
            return try {
                val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
                formatter.format(soTien)
            } catch (e: Exception) {
                "0 ₫"
            }
        }

        // Format cho nullable
        fun formatVNDNullable(soTien: Double?): String {
            return if (soTien != null && soTien > 0) {
                formatVND(soTien)
            } else {
                "0 ₫"
            }
        }

        // Format từ String (nếu cần)
        fun formatVNDFromString(soTienStr: String): String {
            return try {
                val soTien = soTienStr.toDouble()
                formatVND(soTien)
            } catch (e: Exception) {
                "0 ₫"
            }
        }
    }
}