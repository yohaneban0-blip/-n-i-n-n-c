package com.example.doan.model

import java.util.*

data class KhachHang(
    val id: String = UUID.randomUUID().toString(),
    val hoTen: String = "",
    val cccd: String = "",
    val ngaySinh: String = "",
    val gioiTinh: String = "Nam",
    val sdt: String = "",
    val email: String = "",
    val diaChi: String = "",
    val ngheNghiep: String = "",

    // Thông tin thuê phòng
    val maPhong: String = "",
    val tenPhong: String = "",
    val giaPhong: Double = 0.0,
    val ngayBatDau: String = "",
    val ngayKetThuc: String = "",
    val tienCoc: Double = 0.0,
    val trangThai: String = "Đang thuê", // "Đang thuê", "Đã trả phòng"

    // Thông tin khẩn cấp
    val nguoiLienHe: String = "",
    val sdtLienHe: String = "",

    // Metadata
    val ghiChu: String = "",
    val anhCccdTruoc: String = "",
    val anhCccdSau: String = "",
    val ngayTao: String = ""
)