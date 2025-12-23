package com.example.doan.model

import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*

data class HoaDon(
    val id: String,
    val maPhong: String,
    val tenPhong: String,
    val tenKhachHang: String,
    val thang: Int,
    val nam: Int,
    val dienSoCu: Double = 0.0,
    val dienSoMoi: Double = 0.0,
    val donGiaDien: Double = 0.0,
    val nuocSoCu: Double = 0.0,
    val nuocSoMoi: Double = 0.0,
    val donGiaNuoc: Double = 0.0,
    val soDien: Double = 0.0,      // Thêm từ code DatabaseHelper
    val soNuoc: Double = 0.0,      // Thêm từ code DatabaseHelper
    val tienDien: Double = 0.0,    // Thêm từ code DatabaseHelper
    val tienNuoc: Double = 0.0,    // Thêm từ code DatabaseHelper
    val tongTien: Double = 0.0,
    val daThanhToan: Boolean = false,
    val ngayTao: String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
) : Serializable {

    companion object {
        fun taoIdMoi(): String {
            return UUID.randomUUID().toString()  // Giống với DatabaseHelper
        }

        // Hàm tạo từ HashMap (để convert từ database)
        fun tuHashMap(map: HashMap<String, Any>): HoaDon {
            return HoaDon(
                id = map["id"] as? String ?: "",
                maPhong = map["ma_phong"] as? String ?: "",
                tenPhong = map["ten_phong"] as? String ?: "",
                tenKhachHang = map["ten_khach_hang"] as? String ?: "",
                thang = (map["thang"] as? Number)?.toInt() ?: 0,
                nam = (map["nam"] as? Number)?.toInt() ?: 0,
                dienSoCu = (map["dien_so_cu"] as? Number)?.toDouble() ?: 0.0,
                dienSoMoi = (map["dien_so_moi"] as? Number)?.toDouble() ?: 0.0,
                donGiaDien = (map["don_gia_dien"] as? Number)?.toDouble() ?: 0.0,
                nuocSoCu = (map["nuoc_so_cu"] as? Number)?.toDouble() ?: 0.0,
                nuocSoMoi = (map["nuoc_so_moi"] as? Number)?.toDouble() ?: 0.0,
                donGiaNuoc = (map["don_gia_nuoc"] as? Number)?.toDouble() ?: 0.0,
                soDien = (map["so_dien"] as? Number)?.toDouble() ?: 0.0,
                soNuoc = (map["so_nuoc"] as? Number)?.toDouble() ?: 0.0,
                tienDien = (map["tien_dien"] as? Number)?.toDouble() ?: 0.0,
                tienNuoc = (map["tien_nuoc"] as? Number)?.toDouble() ?: 0.0,
                tongTien = (map["tong_tien"] as? Number)?.toDouble() ?: 0.0,
                daThanhToan = (map["da_thanh_toan"] as? Int ?: 0) == 1,
                ngayTao = map["ngay_tao"] as? String ?: ""
            )
        }
    }

    // Hàm chuyển đổi sang ContentValues để lưu database
    fun toContentValues(): android.content.ContentValues {
        return android.content.ContentValues().apply {
            put("id", id)
            put("ma_phong", maPhong)
            put("ten_phong", tenPhong)
            put("ten_khach_hang", tenKhachHang)
            put("thang", thang)
            put("nam", nam)
            put("dien_so_cu", dienSoCu)
            put("dien_so_moi", dienSoMoi)
            put("don_gia_dien", donGiaDien)
            put("nuoc_so_cu", nuocSoCu)
            put("nuoc_so_moi", nuocSoMoi)
            put("don_gia_nuoc", donGiaNuoc)
            put("so_dien", soDien)
            put("so_nuoc", soNuoc)
            put("tien_dien", tienDien)
            put("tien_nuoc", tienNuoc)
            put("tong_tien", tongTien)
            put("da_thanh_toan", if (daThanhToan) 1 else 0)
            put("ngay_tao", ngayTao)
        }
    }

    // Format hiển thị
    fun getThangNam(): String = "Tháng $thang/$nam"

    fun getTrangThai(): String = if (daThanhToan) "Đã thanh toán" else "Chưa thanh toán"

    fun getTongTienFormatted(): String = String.format("%,.0f đ", tongTien)
}