package com.example.doan

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.drawerlayout.widget.DrawerLayout
import com.example.doan.utility.ShareGPreference
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.*

class ManHinhChinh : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var bottomNavigationView: BottomNavigationView

    // CardView chức năng
    private lateinit var cardThemHoaDon: CardView
    private lateinit var cardThanhToan: CardView
    private lateinit var cardBaoCao: CardView
    private lateinit var cardKhachHang: CardView

    // TextView thống kê
    private lateinit var txtTongHoaDon: TextView
    private lateinit var txtChoThanhToan: TextView
    private lateinit var txtTongTien: TextView
    private lateinit var txtDaThanhToan: TextView
    private lateinit var txtThangHienTai: TextView

    // Menu trái
    private lateinit var txtTenNguoiDung: TextView
    private lateinit var txtEmailNguoiDung: TextView
    private lateinit var imgAnhDaiDien: ImageView

    private lateinit var dbHelper: DatabaseHelper
    private var backPressedTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.man_hinh_chinh)

        // Check login
        if (!ShareGPreference.daDangNhap(this)) {
            chuyenVeDangNhap()
            return
        }

        dbHelper = DatabaseHelper.getInstance(this)

        anhXaView()
        hienThiThongTinNguoiDung()
        xuLySuKien()
        loadDuLieu()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                xuLyNutBack()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        hienThiThongTinNguoiDung()
        loadDuLieu()
    }

    private fun anhXaView() {
        drawerLayout = findViewById(R.id.thanh_keo)
        bottomNavigationView = findViewById(R.id.thanh_dieu_huong_duoi)

        cardThemHoaDon = findViewById(R.id.card_them_hoa_don)
        cardThanhToan = findViewById(R.id.card_thanh_toan)
        cardBaoCao = findViewById(R.id.card_bao_cao)
        cardKhachHang = findViewById(R.id.card_khach_hang)

        txtTongHoaDon = findViewById(R.id.txt_tong_hoa_don)
        txtChoThanhToan = findViewById(R.id.txt_cho_thanh_toan)
        txtTongTien = findViewById(R.id.txt_tong_tien)
        txtDaThanhToan = findViewById(R.id.txt_da_thanh_toan)
        txtThangHienTai = findViewById(R.id.txt_thang_hien_tai)

        txtTenNguoiDung = findViewById(R.id.txt_ten_nguoi_dung)
        txtEmailNguoiDung = findViewById(R.id.txt_email_nguoi_dung)
        imgAnhDaiDien = findViewById(R.id.anh_dai_dien)
    }

    // ================== 🔥 SỬA ĐÚNG Ở ĐÂY ==================
    private fun hienThiThongTinNguoiDung() {
        val ten = ShareGPreference.layTenNguoiDung(this)
        val email = ShareGPreference.layEmail(this)

        txtTenNguoiDung.text = ten ?: "Người dùng"
        txtEmailNguoiDung.text = email ?: "Chưa đăng nhập"

        Log.d("DEBUG", "UserDrawer: ten=$ten | email=$email")
    }
    // ======================================================

    private fun xuLySuKien() {
        findViewById<ImageView>(R.id.bieu_tuong_menu)?.setOnClickListener {
            val menuTrai = findViewById<View>(R.id.menu_trai)
            if (drawerLayout.isDrawerOpen(menuTrai)) {
                drawerLayout.closeDrawer(menuTrai)
            } else {
                drawerLayout.openDrawer(menuTrai)
            }
        }

        cardThemHoaDon.setOnClickListener {
            startActivity(Intent(this, ThemHoaDonActivity::class.java))
        }

        cardThanhToan.setOnClickListener {
            val hoaDonChoTT = dbHelper.layTatCaHoaDon()
                .count { (it["da_thanh_toan"] as? Int ?: 0) == 0 }

            if (hoaDonChoTT == 0) {
                Toast.makeText(this, "Không có hóa đơn chờ thanh toán", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            startActivity(Intent(this, ThanhToanActivity::class.java))
        }

        cardBaoCao.setOnClickListener {
            startActivity(Intent(this, BaoCaoActivity::class.java))
        }

        cardKhachHang.setOnClickListener {
            startActivity(Intent(this, KhachHangActivity::class.java))
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {

                // 1. Trang chủ
                R.id.menu_trang_chu -> {
                    //  ManHinhChinh
                    true
                }

                // 2. Hóa đơn
                R.id.menu_hoa_don -> {
                    startActivity(Intent(this, ThanhToanActivity::class.java))
                    true
                }

                // 3. Khách hàng
                R.id.menu_khach_hang -> {
                    startActivity(Intent(this, KhachHangActivity::class.java))
                    true
                }

                // 4. Báo cáo
                R.id.menu_bao_cao -> {
                    startActivity(Intent(this, BaoCaoActivity::class.java))
                    true
                }

                // 5. Tài khoản
                R.id.menu_tai_khoan -> {
                    startActivity(Intent(this, CaiDatActivity::class.java))
                    true
                }

                else -> false
            }
        }



        setupMenuTrai()
    }

    private fun setupMenuTrai() {

        // Bảng điều khiển (ở lại màn hình chính)
        findViewById<View>(R.id.menu_bang_dieu_khien)?.setOnClickListener {
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Tất cả hóa đơn
        findViewById<View>(R.id.menu_tat_ca_hoa_don)?.setOnClickListener {
            startActivity(Intent(this, ThanhToanActivity::class.java))
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Chờ thanh toán
        findViewById<View>(R.id.menu_cho_thanh_toan)?.setOnClickListener {
            val intent = Intent(this, ThanhToanActivity::class.java)
            intent.putExtra("FILTER", "CHO_THANH_TOAN")
            startActivity(intent)
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Đã thanh toán
        findViewById<View>(R.id.menu_da_thanh_toan)?.setOnClickListener {
            val intent = Intent(this, ThanhToanActivity::class.java)
            intent.putExtra("FILTER", "DA_THANH_TOAN")
            startActivity(intent)
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Quản lý khách hàng
        findViewById<View>(R.id.menu_quan_ly_khach_hang)?.setOnClickListener {
            startActivity(Intent(this, KhachHangActivity::class.java))
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Dịch vụ
        findViewById<View>(R.id.menu_dich_vu)?.setOnClickListener {
            Toast.makeText(this, "Chức năng Dịch vụ (chưa làm)", Toast.LENGTH_SHORT).show()
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Cài đặt
        findViewById<View>(R.id.menu_cai_dat)?.setOnClickListener {
            startActivity(Intent(this, CaiDatActivity::class.java))
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Trợ giúp
        findViewById<View>(R.id.menu_tro_giup)?.setOnClickListener {
            startActivity(Intent(this, TroGiupActivity::class.java))
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Thông tin
        findViewById<View>(R.id.menu_thong_tin)?.setOnClickListener {
            startActivity(Intent(this, ThongTinUngDungActivity::class.java))
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

        // Đăng xuất
        findViewById<View>(R.id.menu_dang_xuat)?.setOnClickListener {
            ShareGPreference.dangXuat(this)
            chuyenVeDangNhap()
        }

        findViewById<View>(R.id.menu_dich_vu)?.setOnClickListener {
            startActivity(Intent(this, DichVuActivity::class.java))
            drawerLayout.closeDrawer(findViewById(R.id.menu_trai))
        }

    }




    private fun loadDuLieu() {
        val tatCaHoaDon = dbHelper.layTatCaHoaDon()

        val tongHoaDon = tatCaHoaDon.size
        val choTT = tatCaHoaDon.count { (it["da_thanh_toan"] as? Int ?: 0) == 0 }
        val daTT = tongHoaDon - choTT
        val tongTien = tatCaHoaDon
            .filter { (it["da_thanh_toan"] as? Int ?: 0) == 0 }
            .sumOf { it["tong_tien"] as? Double ?: 0.0 }

        txtTongHoaDon.text = tongHoaDon.toString()
        txtChoThanhToan.text = choTT.toString()
        txtDaThanhToan.text = daTT.toString()
        txtTongTien.text = formatTien(tongTien)

        val cal = Calendar.getInstance()
        txtThangHienTai.text =
            "THÁNG ${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
    }

    private fun formatTien(soTien: Double): String =
        String.format("%,.0f đ", soTien).replace(",", ".")

    private fun chuyenVeDangNhap() {
        val intent = Intent(this, ManHinhDangNhap::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun xuLyNutBack() {
        val menuTrai = findViewById<View>(R.id.menu_trai)
        if (drawerLayout.isDrawerOpen(menuTrai)) {
            drawerLayout.closeDrawer(menuTrai)
            return
        }

        if (backPressedTime + 2000 > System.currentTimeMillis()) {
            finish()
        } else {
            Toast.makeText(this, "Nhấn lần nữa để thoát", Toast.LENGTH_SHORT).show()
            backPressedTime = System.currentTimeMillis()
        }
    }
}
