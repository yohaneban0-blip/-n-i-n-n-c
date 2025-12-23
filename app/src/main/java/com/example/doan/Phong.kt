package com.example.doan.model

data class Phong(
    val id: Int = 0,
    val maPhong: String = "",
    val tenPhong: String = "",
    val dienTich: Double = 0.0,
    val giaPhong: Double = 0.0,
    val tienCoc: Double = 0.0,
    val moTa: String = "",

    // Trạng thái phòng
    val trangThai: String = "Trống", // "Trống", "Đang thuê", "Bảo trì"

    // Thông tin khách thuê (nếu có)
    val khachHangId: String = "",
    val tenKhachHang: String = "",
    val ngayBatDauThue: String = "",
    val ngayKetThucThue: String = "",

    val ngayTao: String = ""
)