package com.example.doan.model

data class NguoiDung(
    val tenDangNhap: String,
    val matKhau: String,      // TÊN PHẢI GIỐNG "matKhau"
    val hoTen: String,        // TÊN PHẢI GIỐNG "hoTen"
    val email: String,
    val sdt: String = "",
    val ngayTao: String = ""
)