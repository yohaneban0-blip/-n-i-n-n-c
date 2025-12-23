package com.example.doan

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.doan.R
import com.example.doan.utility.ShareGPreference

class ManHinhChao : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.man_hinh_chao)

        // 🔥 KIỂM TRA VÀ THÊM DỮ LIỆU MẪU NẾU CẦN
        khoiTaoDatabase()

        // Chuyển hướng sau 2 giây
        Handler(Looper.getMainLooper()).postDelayed({
            chuyenManHinh()
        }, 2000)
    }

    private fun khoiTaoDatabase() {
        try {
            Log.d("ManHinhChao", "=== KHỞI TẠO DATABASE ===")

            // 1. Lấy instance DatabaseHelper
            val databaseHelper = DatabaseHelper.getInstance(this)

            // 2. Kiểm tra xem database có dữ liệu phòng chưa
            val coPhong = databaseHelper.kiemTraCoPhongKhong()

            if (!coPhong) {
                Log.d("ManHinhChao", "Database trống, đang thêm dữ liệu mẫu...")

                // Thêm 5 phòng mẫu nếu chưa có
                val phongList = listOf(
                    Triple("P101", "Phòng 101", 20.0),
                    Triple("P102", "Phòng 102", 22.0),
                    Triple("P103", "Phòng 103", 18.0),
                    Triple("P201", "Phòng 201", 25.0),
                    Triple("P202", "Phòng 202", 20.0)
                )

                for (phong in phongList) {
                    databaseHelper.themPhong(
                        maPhong = phong.first,
                        tenPhong = phong.second,
                        dienTich = phong.third,
                        giaPhong = 1500000.0,
                        tienCoc = 3000000.0,
                        moTa = "Phòng mẫu tự động thêm",
                        trangThai = "Trống"
                    )
                }

                Log.d("ManHinhChao", "Đã thêm 5 phòng mẫu vào database")

                // Thêm 1 vài hóa đơn mẫu để test
                val currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
                val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)

                // Hóa đơn 1
                databaseHelper.themHoaDon(
                    maPhong = "P101",
                    tenPhong = "Phòng 101",
                    tenKhachHang = "Nguyễn Văn Mẫu",
                    thang = currentMonth,
                    nam = currentYear,
                    dienSoCu = 100.0,
                    dienSoMoi = 150.0,
                    donGiaDien = 3500.0,
                    nuocSoCu = 50.0,
                    nuocSoMoi = 70.0,
                    donGiaNuoc = 15000.0,
                    tongTien = 1850000.0,
                    daThanhToan = true
                )

                // Hóa đơn 2
                databaseHelper.themHoaDon(
                    maPhong = "P102",
                    tenPhong = "Phòng 102",
                    tenKhachHang = "Trần Thị Mẫu",
                    thang = currentMonth,
                    nam = currentYear,
                    dienSoCu = 120.0,
                    dienSoMoi = 180.0,
                    donGiaDien = 3500.0,
                    nuocSoCu = 60.0,
                    nuocSoMoi = 85.0,
                    donGiaNuoc = 15000.0,
                    tongTien = 2250000.0,
                    daThanhToan = false
                )

                Log.d("ManHinhChao", "Đã thêm 2 hóa đơn mẫu")

            } else {
                Log.d("ManHinhChao", "Database đã có dữ liệu, bỏ qua")
            }

            // 3. Debug thông tin
            val tongHoaDon = databaseHelper.demTongHoaDon()
            val doanhThu = databaseHelper.tinhTongDoanhThu()

            Log.d("ManHinhChao", "📊 Thống kê: $tongHoaDon hóa đơn, Doanh thu: $doanhThu VNĐ")

        } catch (e: Exception) {
            Log.e("ManHinhChao", "❌ Lỗi khởi tạo database: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun chuyenManHinh() {
        try {
            // Kiểm tra nếu đã đăng nhập rồi thì chuyển thẳng vào app
            val daDangNhap = ShareGPreference.daDangNhap(this)

            val intent = if (daDangNhap) {
                Log.d("ManHinhChao", "Đã đăng nhập, chuyển đến ManHinhChinh")
                // Đã đăng nhập → vào màn hình chính
                Intent(this, ManHinhChinh::class.java)
            } else {
                Log.d("ManHinhChao", "Chưa đăng nhập, chuyển đến ManHinhDangNhap")
                // Chưa đăng nhập → vào màn hình đăng nhập
                Intent(this, ManHinhDangNhap::class.java)
            }

            startActivity(intent)
            finish()

        } catch (e: Exception) {
            Log.e("ManHinhChao", "❌ Lỗi chuyển màn hình: ${e.message}")
            // Fallback: luôn chuyển đến đăng nhập nếu có lỗi
            val intent = Intent(this, ManHinhDangNhap::class.java)
            startActivity(intent)
            finish()
        }
    }
}