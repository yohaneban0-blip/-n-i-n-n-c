package com.example.doan

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "QuanLyTro.db"
        private const val DATABASE_VERSION = 5

        @Volatile
        private var INSTANCE: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DatabaseHelper(context.applicationContext).also {
                    INSTANCE = it
                    Log.d("DatabaseHelper", "✅ Đã tạo DatabaseHelper - Version $DATABASE_VERSION")
                }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        Log.d("DatabaseHelper", "=== TẠO DATABASE MỚI ===")
        taoCacBang(db)
        themDuLieuMau(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d("DatabaseHelper", "🔄 Upgrade database từ $oldVersion lên $newVersion")
        xoaTatCaBang(db)
        onCreate(db)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.w("DatabaseHelper", "⚠️ Downgrade database từ $oldVersion xuống $newVersion")
        xoaTatCaBang(db)
        onCreate(db)
    }

    private fun taoCacBang(db: SQLiteDatabase) {
        val CREATE_TABLE_PHONG = """
            CREATE TABLE IF NOT EXISTS Phong (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ma_phong TEXT UNIQUE NOT NULL,
                ten_phong TEXT,
                dien_tich REAL DEFAULT 20,
                gia_phong REAL DEFAULT 0,
                tien_coc REAL DEFAULT 0,
                mo_ta TEXT,
                trang_thai TEXT DEFAULT 'Trống',
                khach_hang_id TEXT,
                ten_khach_hang TEXT,
                ngay_bat_dau_thue TEXT,
                ngay_ket_thuc_thue TEXT,
                ngay_tao TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        val CREATE_TABLE_KHACH_HANG = """
            CREATE TABLE IF NOT EXISTS KhachHang (
                id TEXT PRIMARY KEY,
                ho_ten TEXT NOT NULL,
                cccd TEXT UNIQUE,
                ngay_sinh TEXT,
                gioi_tinh TEXT DEFAULT 'Nam',
                sdt TEXT NOT NULL,
                email TEXT,
                dia_chi TEXT,
                nghe_nghiep TEXT,
                ma_phong TEXT,
                ten_phong TEXT,
                gia_phong REAL DEFAULT 0,
                ngay_bat_dau TEXT,
                ngay_ket_thuc TEXT,
                tien_coc REAL DEFAULT 0,
                trang_thai TEXT DEFAULT 'Đang thuê',
                nguoi_lien_he TEXT,
                sdt_lien_he TEXT,
                ghi_chu TEXT,
                anh_cccd_truoc TEXT,
                anh_cccd_sau TEXT,
                ngay_tao TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (ma_phong) REFERENCES Phong(ma_phong)
            )
        """.trimIndent()

        val CREATE_TABLE_HOA_DON = """
            CREATE TABLE IF NOT EXISTS HoaDon (
                id TEXT PRIMARY KEY,
                ma_phong TEXT NOT NULL,
                ten_phong TEXT,
                ten_khach_hang TEXT,
                thang INTEGER,
                nam INTEGER,
                dien_so_cu REAL DEFAULT 0,
                dien_so_moi REAL DEFAULT 0,
                don_gia_dien REAL DEFAULT 0,
                nuoc_so_cu REAL DEFAULT 0,
                nuoc_so_moi REAL DEFAULT 0,
                don_gia_nuoc REAL DEFAULT 0,
                so_dien REAL DEFAULT 0,
                so_nuoc REAL DEFAULT 0,
                tien_dien REAL DEFAULT 0,
                tien_nuoc REAL DEFAULT 0,
                tong_tien REAL DEFAULT 0,
                da_thanh_toan INTEGER DEFAULT 0,
                ngay_tao TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (ma_phong) REFERENCES Phong(ma_phong) ON DELETE CASCADE
            )
        """.trimIndent()

        val CREATE_TABLE_THANH_TOAN = """
            CREATE TABLE IF NOT EXISTS ThanhToan (
                id TEXT PRIMARY KEY,
                hoa_don_id TEXT NOT NULL,
                ma_giao_dich TEXT UNIQUE,
                phuong_thuc TEXT DEFAULT 'Tiền mặt',
                so_tien REAL NOT NULL,
                ngay_thanh_toan TEXT DEFAULT CURRENT_TIMESTAMP,
                ghi_chu TEXT,
                FOREIGN KEY (hoa_don_id) REFERENCES HoaDon(id) ON DELETE CASCADE
            )
        """.trimIndent()

        val CREATE_TABLE_NGUOI_DUNG = """
            CREATE TABLE IF NOT EXISTS NguoiDung (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ten_dang_nhap TEXT UNIQUE NOT NULL,
                mat_khau TEXT NOT NULL,
                ho_ten TEXT,
                email TEXT,
                sdt TEXT,
                ngay_tao TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        val CREATE_TABLE_DICH_VU = """
            CREATE TABLE IF NOT EXISTS DichVu (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ten_dich_vu TEXT NOT NULL,
                don_gia REAL DEFAULT 0,
                don_vi TEXT,
                mo_ta TEXT,
                ngay_tao TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        db.execSQL(CREATE_TABLE_PHONG)
        db.execSQL(CREATE_TABLE_KHACH_HANG)
        db.execSQL(CREATE_TABLE_HOA_DON)
        db.execSQL(CREATE_TABLE_THANH_TOAN)
        db.execSQL(CREATE_TABLE_NGUOI_DUNG)
        db.execSQL(CREATE_TABLE_DICH_VU)

        Log.d("DatabaseHelper", "✅ Đã tạo 6 bảng")
    }

    private fun themDuLieuMau(db: SQLiteDatabase) {
        Log.d("DatabaseHelper", "=== THÊM DỮ LIỆU MẪU (2025) ===")

        try {
            // 1. Thêm người dùng admin
            db.execSQL("INSERT OR IGNORE INTO NguoiDung (ten_dang_nhap, mat_khau, ho_ten, email) VALUES ('admin', '123456', 'Quản lý trọ', 'admin@gmail.com')")

            // 2. Thêm phòng (3 tầng, mỗi tầng 5 phòng - Tổng 15 phòng)
            val phongList = listOf(
                // Tầng 1
                "('P101', 'Phòng 101 - Tầng 1', 18, 1800000, 1800000, 'Phòng nhỏ, có cửa sổ', 'Trống')",
                "('P102', 'Phòng 102 - Tầng 1', 20, 2000000, 2000000, 'Phòng vừa, thoáng mát', 'Trống')",
                "('P103', 'Phòng 103 - Tầng 1', 22, 2200000, 2200000, 'Phòng rộng, ban công', 'Trống')",
                "('P104', 'Phòng 104 - Tầng 1', 25, 2500000, 2500000, 'Phòng lớn, view đẹp', 'Trống')",
                "('P105', 'Phòng 105 - Tầng 1', 28, 2800000, 2800000, 'Phòng siêu rộng, đầy đủ tiện nghi', 'Trống')",

                // Tầng 2
                "('P201', 'Phòng 201 - Tầng 2', 20, 2100000, 2100000, 'Phòng mới sửa chữa', 'Trống')",
                "('P202', 'Phòng 202 - Tầng 2', 22, 2300000, 2300000, 'Phòng có gác lửng', 'Trống')",
                "('P203', 'Phòng 203 - Tầng 2', 24, 2500000, 2500000, 'Phòng full nội thất', 'Trống')",
                "('P204', 'Phòng 204 - Tầng 2', 26, 2700000, 2700000, 'Phòng cao cấp', 'Trống')",
                "('P205', 'Phòng 205 - Tầng 2', 30, 3000000, 3000000, 'Phòng gia đình nhỏ', 'Trống')",

                // Tầng 3
                "('P301', 'Phòng 301 - Tầng 3', 25, 2600000, 2600000, 'Phòng view thành phố', 'Trống')",
                "('P302', 'Phòng 302 - Tầng 3', 27, 2800000, 2800000, 'Phòng mới xây', 'Trống')",
                "('P303', 'Phòng 303 - Tầng 3', 29, 3000000, 3000000, 'Phòng có máy lạnh', 'Trống')",
                "('P304', 'Phòng 304 - Tầng 3', 32, 3300000, 3300000, 'Phòng studio', 'Trống')",
                "('P305', 'Phòng 305 - Tầng 3', 35, 3500000, 3500000, 'Phòng penthouse mini', 'Trống')"
            )

            for (values in phongList) {
                db.execSQL("INSERT OR IGNORE INTO Phong (ma_phong, ten_phong, dien_tich, gia_phong, tien_coc, mo_ta, trang_thai) VALUES $values")
            }

            // 3. Thêm khách hàng mẫu (10 khách - 7 đang thuê, 3 đã trả phòng)

            // Khách đang thuê
            val khachHangList = listOf(
                // Đang thuê - Tầng 1
                "('KH001', 'Nguyễn Văn An', '025111111111', '15/05/1990', 'Nam', '0911111111', 'an.nguyen@gmail.com', 'Hà Nội', 'Kỹ sư IT', 'P101', 'Phòng 101 - Tầng 1', 1800000, '01/06/2025', '', 1800000, 'Đang thuê', 'Nguyễn Thị B', '0912222222', 'Khách hàng tốt, thanh toán đúng hạn', '', '', '01/06/2025 10:00')",

                "('KH002', 'Trần Thị Bình', '025222222222', '20/08/1995', 'Nữ', '0922222222', 'binh.tran@gmail.com', 'Hồ Chí Minh', 'Giáo viên', 'P102', 'Phòng 102 - Tầng 1', 2000000, '15/07/2025', '', 2000000, 'Đang thuê', 'Trần Văn C', '0923333333', 'Ở cùng con nhỏ', '', '', '15/07/2025 14:30')",

                "('KH003', 'Lê Văn Cường', '025333333333', '10/03/1988', 'Nam', '0933333333', 'cuong.le@gmail.com', 'Đà Nẵng', 'Bác sĩ', 'P103', 'Phòng 103 - Tầng 1', 2200000, '01/08/2025', '', 2200000, 'Đang thuê', 'Lê Thị D', '0934444444', 'Làm ca đêm', '', '', '01/08/2025 09:15')",

                // Đang thuê - Tầng 2
                "('KH004', 'Phạm Thị Dung', '025444444444', '25/11/1992', 'Nữ', '0944444444', 'dung.pham@gmail.com', 'Hải Phòng', 'Nhân viên văn phòng', 'P201', 'Phòng 201 - Tầng 2', 2100000, '10/09/2025', '', 2100000, 'Đang thuê', 'Phạm Văn E', '0945555555', 'Thuê dài hạn', '', '', '10/09/2025 16:45')",

                "('KH005', 'Hoàng Văn Em', '025555555555', '05/07/1998', 'Nam', '0955555555', 'em.hoang@gmail.com', 'Cần Thơ', 'Sinh viên', 'P202', 'Phòng 202 - Tầng 2', 2300000, '20/09/2025', '', 2300000, 'Đang thuê', 'Hoàng Thị F', '0956666666', 'Sinh viên năm cuối', '', '', '20/09/2025 11:20')",

                "('KH006', 'Vũ Thị Phương', '025666666666', '12/09/1993', 'Nữ', '0966666666', 'phuong.vu@gmail.com', 'Nghệ An', 'Kế toán', 'P203', 'Phòng 203 - Tầng 2', 2500000, '01/10/2025', '', 2500000, 'Đang thuê', 'Vũ Văn G', '0967777777', 'Chuyển công tác đến TP', '', '', '01/10/2025 08:30')",

                // Đang thuê - Tầng 3
                "('KH007', 'Đặng Văn Hùng', '025777777777', '30/01/1985', 'Nam', '0977777777', 'hung.dang@gmail.com', 'Quảng Ninh', 'Kỹ sư xây dựng', 'P301', 'Phòng 301 - Tầng 3', 2600000, '15/10/2025', '', 2600000, 'Đang thuê', 'Đặng Thị H', '0978888888', 'Tham gia dự án mới', '', '', '15/10/2025 13:45')",

                // Đã trả phòng (trong năm 2025)
                "('KH008', 'Bùi Thị Lan', '025888888888', '18/04/1996', 'Nữ', '0988888888', 'lan.bui@gmail.com', 'Bình Dương', 'Nhân viên bán hàng', 'P104', 'Phòng 104 - Tầng 1', 2500000, '01/01/2025', '31/05/2025', 2500000, 'Đã trả phòng', 'Bùi Văn I', '0989999999', 'Hết hợp đồng, về quê', '', '', '01/01/2025 10:10')",

                "('KH009', 'Trương Văn Khoa', '025999999999', '22/07/1991', 'Nam', '0999999999', 'khoa.truong@gmail.com', 'Đồng Nai', 'Kinh doanh tự do', 'P204', 'Phòng 204 - Tầng 2', 2700000, '15/02/2025', '15/08/2025', 2700000, 'Đã trả phòng', 'Trương Thị L', '0990000000', 'Mở cửa hàng mới', '', '', '15/02/2025 12:25')",

                "('KH010', 'Ngô Thị Mai', '025000000000', '30/10/1994', 'Nữ', '0900000000', 'mai.ngo@gmail.com', 'Long An', 'Nhân viên ngân hàng', 'P302', 'Phòng 302 - Tầng 3', 2800000, '01/03/2025', '30/11/2025', 2800000, 'Đã trả phòng', 'Ngô Văn M', '0901111111', 'Chuyển ra nước ngoài', '', '', '01/03/2025 15:40')"
            )

            for (khach in khachHangList) {
                db.execSQL("INSERT OR IGNORE INTO KhachHang (id, ho_ten, cccd, ngay_sinh, gioi_tinh, sdt, email, dia_chi, nghe_nghiep, ma_phong, ten_phong, gia_phong, ngay_bat_dau, ngay_ket_thuc, tien_coc, trang_thai, nguoi_lien_he, sdt_lien_he, ghi_chu, anh_cccd_truoc, anh_cccd_sau, ngay_tao) VALUES $khach")
            }

            // 4. Cập nhật trạng thái phòng cho những phòng đã có khách
            val phongDaThue = listOf("P101", "P102", "P103", "P201", "P202", "P203", "P301", "P104", "P204", "P302")
            for (maPhong in phongDaThue) {
                val trangThai = if (maPhong in listOf("P104", "P204", "P302")) "Trống" else "Đang thuê"
                db.execSQL("UPDATE Phong SET trang_thai = '$trangThai' WHERE ma_phong = '$maPhong'")

                // Cập nhật thông tin khách hàng cho phòng đang thuê
                if (trangThai == "Đang thuê") {
                    val khachId = when (maPhong) {
                        "P101" -> "KH001"
                        "P102" -> "KH002"
                        "P103" -> "KH003"
                        "P201" -> "KH004"
                        "P202" -> "KH005"
                        "P203" -> "KH006"
                        "P301" -> "KH007"
                        else -> ""
                    }
                    if (khachId.isNotEmpty()) {
                        db.execSQL("UPDATE Phong SET khach_hang_id = '$khachId', ten_khach_hang = (SELECT ho_ten FROM KhachHang WHERE id = '$khachId') WHERE ma_phong = '$maPhong'")
                    }
                }
            }

            // 5. Thêm hóa đơn mẫu năm 2025 (Tháng 11 và 12)
            val hoaDonList = listOf(
                // Tháng 11/2025 - Đã thanh toán
                "('HD202511001', 'P101', 'Phòng 101 - Tầng 1', 'Nguyễn Văn An', 11, 2025, 250, 320, 3800, 120, 165, 15000, 70, 45, 266000, 675000, 941000, 1, '05/11/2025 10:00')",
                "('HD202511002', 'P102', 'Phòng 102 - Tầng 1', 'Trần Thị Bình', 11, 2025, 280, 360, 3800, 135, 185, 15000, 80, 50, 304000, 750000, 1054000, 1, '05/11/2025 11:30')",
                "('HD202511003', 'P103', 'Phòng 103 - Tầng 1', 'Lê Văn Cường', 11, 2025, 300, 390, 3800, 150, 210, 15000, 90, 60, 342000, 900000, 1242000, 1, '06/11/2025 09:15')",

                // Tháng 12/2025 - Chưa thanh toán
                "('HD202512001', 'P101', 'Phòng 101 - Tầng 1', 'Nguyễn Văn An', 12, 2025, 320, 400, 3800, 165, 220, 15000, 80, 55, 304000, 825000, 1129000, 0, '05/12/2025 14:20')",
                "('HD202512002', 'P102', 'Phòng 102 - Tầng 1', 'Trần Thị Bình', 12, 2025, 360, 450, 3800, 185, 245, 15000, 90, 60, 342000, 900000, 1242000, 0, '05/12/2025 15:45')",
                "('HD202512003', 'P201', 'Phòng 201 - Tầng 2', 'Phạm Thị Dung', 12, 2025, 200, 280, 3800, 100, 150, 15000, 80, 50, 304000, 750000, 1054000, 0, '06/12/2025 10:30')",
                "('HD202512004', 'P202', 'Phòng 202 - Tầng 2', 'Hoàng Văn Em', 12, 2025, 180, 260, 3800, 90, 140, 15000, 80, 50, 304000, 750000, 1054000, 0, '07/12/2025 11:15')"
            )

            for (hoaDon in hoaDonList) {
                db.execSQL("INSERT OR IGNORE INTO HoaDon (id, ma_phong, ten_phong, ten_khach_hang, thang, nam, dien_so_cu, dien_so_moi, don_gia_dien, nuoc_so_cu, nuoc_so_moi, don_gia_nuoc, so_dien, so_nuoc, tien_dien, tien_nuoc, tong_tien, da_thanh_toan, ngay_tao) VALUES $hoaDon")
            }

            // 6. Thêm thanh toán mẫu
            val thanhToanList = listOf(
                "('TT001', 'HD202511001', 'TT202511001', 'Chuyển khoản', 941000, '10/11/2025 09:00', 'Đã thanh toán đầy đủ')",
                "('TT002', 'HD202511002', 'TT202511002', 'Tiền mặt', 1054000, '10/11/2025 14:30', 'Khách trả tiền mặt')",
                "('TT003', 'HD202511003', 'TT202511003', 'Chuyển khoản', 1242000, '11/11/2025 11:20', 'Thanh toán qua ngân hàng')"
            )

            for (tt in thanhToanList) {
                db.execSQL("INSERT OR IGNORE INTO ThanhToan (id, hoa_don_id, ma_giao_dich, phuong_thuc, so_tien, ngay_thanh_toan, ghi_chu) VALUES $tt")
            }

            Log.d("DatabaseHelper", "✅ Đã thêm dữ liệu mẫu (2025):")
            Log.d("DatabaseHelper", "• 15 phòng (3 tầng x 5 phòng)")
            Log.d("DatabaseHelper", "• 10 khách hàng (7 đang thuê, 3 đã trả)")
            Log.d("DatabaseHelper", "• 7 hóa đơn (4 đã thanh toán, 3 chưa thanh toán)")
            Log.d("DatabaseHelper", "• 3 thanh toán mẫu")

        } catch (e: Exception) {
            Log.e("DatabaseHelper", "❌ Lỗi thêm dữ liệu mẫu: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun xoaTatCaBang(db: SQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS ThanhToan")
        db.execSQL("DROP TABLE IF EXISTS HoaDon")
        db.execSQL("DROP TABLE IF EXISTS KhachHang")
        db.execSQL("DROP TABLE IF EXISTS Phong")
        db.execSQL("DROP TABLE IF EXISTS NguoiDung")
        db.execSQL("DROP TABLE IF EXISTS DichVu")
        Log.d("DatabaseHelper", "✅ Đã xóa tất cả bảng")
    }

    // ========== HÀM PUBLIC ==========
    //Hiển thị hóa đơn chưa thanh toán
    //
    //So sánh tình trạng thu tiền//
        @Suppress("unused")
        fun demHoaDonDaThanhToan(): Int {
            val db = this.readableDatabase
            val cursor = db.rawQuery("SELECT COUNT(*) FROM HoaDon WHERE da_thanh_toan = 1", null)
            return cursor.use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
        }

        @Suppress("unused")
        fun demHoaDonChoThanhToan(): Int {
            val db = this.readableDatabase
            val cursor = db.rawQuery("SELECT COUNT(*) FROM HoaDon WHERE da_thanh_toan = 0", null)
            return cursor.use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
        }

    fun layDoanhThuTheoNam(): List<HashMap<String, Any>> {
        val doanhThuList = ArrayList<HashMap<String, Any>>()
        val db = this.readableDatabase

        val cursor = db.rawQuery("""
            SELECT nam, SUM(tong_tien) as tong_doanh_thu 
            FROM HoaDon 
            WHERE da_thanh_toan = 1 
            GROUP BY nam 
            ORDER BY nam
        """, null)

        cursor.use {
            while (it.moveToNext()) {
                val item = HashMap<String, Any>()
                item["nam"] = it.getInt(it.getColumnIndexOrThrow("nam"))
                item["tong_doanh_thu"] = it.getDouble(it.getColumnIndexOrThrow("tong_doanh_thu"))
                doanhThuList.add(item)
            }
        }
        return doanhThuList
    }

    fun layDichVuTheoTen(ten: String): DichVu? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM DichVu WHERE ten_dich_vu = ?",
            arrayOf(ten)
        )

        cursor.use {
            if (it.moveToFirst()) {
                return DichVu(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    tenDichVu = it.getString(it.getColumnIndexOrThrow("ten_dich_vu")),
                    donGia = it.getDouble(it.getColumnIndexOrThrow("don_gia")),
                    donVi = it.getString(it.getColumnIndexOrThrow("don_vi"))
                )
            }
        }
        return null

    }
    fun themHoacCapNhatDichVu(
        ten: String,
        donGia: Double,
        donVi: String
    ) {
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put("ten_dich_vu", ten)
            put("don_gia", donGia)
            put("don_vi", donVi)
        }

        // Kiểm tra đã tồn tại chưa
        val cursor = db.rawQuery(
            "SELECT id FROM DichVu WHERE ten_dich_vu = ?",
            arrayOf(ten)
        )

        cursor.use {
            if (it.moveToFirst()) {
                val id = it.getInt(it.getColumnIndexOrThrow("id"))
                db.update(
                    "DichVu",
                    values,
                    "id = ?",
                    arrayOf(id.toString())
                )
            } else {
                db.insert("DichVu", null, values)
            }
        }
    }



    fun kiemTraCoPhongKhong(): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM Phong", null)
        return cursor.use {
            it.moveToFirst() && it.getInt(0) > 0
        }
    }

    fun themPhong(
        maPhong: String,
        tenPhong: String,
        dienTich: Double,
        giaPhong: Double,
        tienCoc: Double,
        moTa: String,
        trangThai: String = "Trống"
    ): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("ma_phong", maPhong)
            put("ten_phong", tenPhong)
            put("dien_tich", dienTich)
            put("gia_phong", giaPhong)
            put("tien_coc", tienCoc)
            put("mo_ta", moTa)
            put("trang_thai", trangThai)
        }
        return db.insert("Phong", null, values)
    }

    fun layTatCaPhong(): List<HashMap<String, Any>> {
        val phongList = ArrayList<HashMap<String, Any>>()
        val db = this.readableDatabase

        val cursor = db.rawQuery("SELECT * FROM Phong ORDER BY ma_phong", null)

        cursor.use {
            val idIndex = it.getColumnIndexOrThrow("id")
            val maPhongIndex = it.getColumnIndexOrThrow("ma_phong")
            val tenPhongIndex = it.getColumnIndexOrThrow("ten_phong")
            val tenKhachHangIndex = it.getColumnIndexOrThrow("ten_khach_hang")
            val trangThaiIndex = it.getColumnIndexOrThrow("trang_thai")

            while (it.moveToNext()) {
                val phong = HashMap<String, Any>()
                phong["id"] = it.getInt(idIndex)
                phong["ma_phong"] = it.getString(maPhongIndex)
                phong["ten_phong"] = it.getString(tenPhongIndex)
                phong["ten_khach_hang"] = it.getString(tenKhachHangIndex) ?: ""
                phong["trang_thai"] = it.getString(trangThaiIndex)
                phongList.add(phong)
            }
        }
        return phongList
    }

    fun layTatCaNguoiDung(): ArrayList<HashMap<String, Any>> {
        val nguoiDungList = ArrayList<HashMap<String, Any>>()
        val db = this.readableDatabase

        val cursor = db.rawQuery("SELECT * FROM NguoiDung", null)

        cursor.use {
            while (it.moveToNext()) {
                val nguoiDung = HashMap<String, Any>()
                nguoiDung["id"] = it.getInt(it.getColumnIndexOrThrow("id"))
                nguoiDung["ten_dang_nhap"] = it.getString(it.getColumnIndexOrThrow("ten_dang_nhap"))
                nguoiDung["ho_ten"] = it.getString(it.getColumnIndexOrThrow("ho_ten"))
                nguoiDung["email"] = it.getString(it.getColumnIndexOrThrow("email"))
                nguoiDung["sdt"] = it.getString(it.getColumnIndexOrThrow("sdt"))
                nguoiDung["ngay_tao"] = it.getString(it.getColumnIndexOrThrow("ngay_tao"))
                nguoiDungList.add(nguoiDung)
            }
        }
        return nguoiDungList
    }

    fun themHoaDon(
        id: String = UUID.randomUUID().toString(),
        maPhong: String,
        tenPhong: String,
        tenKhachHang: String,
        thang: Int,
        nam: Int,
        dienSoCu: Double,
        dienSoMoi: Double,
        donGiaDien: Double,
        nuocSoCu: Double,
        nuocSoMoi: Double,
        donGiaNuoc: Double,
        tongTien: Double,
        daThanhToan: Boolean = false
    ): Long {
        Log.d("DatabaseHelper", "=== BẮT ĐẦU THÊM HÓA ĐƠN ===")
        Log.d("DatabaseHelper", "• ID: $id")
        Log.d("DatabaseHelper", "• Mã phòng: $maPhong, Tên phòng: $tenPhong")
        Log.d("DatabaseHelper", "• Khách hàng: $tenKhachHang")
        Log.d("DatabaseHelper", "• Tháng/Năm: $thang/$nam")
        Log.d("DatabaseHelper", "• Điện: $dienSoCu → $dienSoMoi")
        Log.d("DatabaseHelper", "• Nước: $nuocSoCu → $nuocSoMoi")

        val soDien = dienSoMoi - dienSoCu
        val soNuoc = nuocSoMoi - nuocSoCu
        val tienDien = soDien * donGiaDien
        val tienNuoc = soNuoc * donGiaNuoc
        val tongTienTinhLai = tienDien + tienNuoc

        Log.d("DatabaseHelper", "• Số điện: $soDien, Tiền điện: $tienDien")
        Log.d("DatabaseHelper", "• Số nước: $soNuoc, Tiền nước: $tienNuoc")
        Log.d("DatabaseHelper", "• Tổng tiền tính lại: $tongTienTinhLai")

        val db = this.writableDatabase
        val values = ContentValues().apply {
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
            put("tong_tien", tongTienTinhLai)
            put("da_thanh_toan", if (daThanhToan) 1 else 0)
            put("ngay_tao", SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()))
        }

        val result = db.insert("HoaDon", null, values)

        Log.d("DatabaseHelper", "• Kết quả insert: $result")

        if (result == -1L) {
            Log.e("DatabaseHelper", "❌ Lỗi insert hóa đơn vào database!")
        } else {
            Log.d("DatabaseHelper", "✅ Đã thêm hóa đơn thành công!")
        }

        return result
    }

    fun layTatCaHoaDon(): List<HashMap<String, Any>> {
        Log.d("DatabaseHelper", "=== LẤY TẤT CẢ HÓA ĐƠN ===")

        val hoaDonList = ArrayList<HashMap<String, Any>>()
        val db = this.readableDatabase

        val cursor = db.rawQuery("SELECT * FROM HoaDon ORDER BY nam DESC, thang DESC", null)

        cursor.use {
            val count = it.count
            Log.d("DatabaseHelper", "• Số hóa đơn tìm thấy: $count")

            while (it.moveToNext()) {
                val hoaDon = HashMap<String, Any>()
                hoaDon["id"] = it.getString(it.getColumnIndexOrThrow("id"))
                hoaDon["ma_phong"] = it.getString(it.getColumnIndexOrThrow("ma_phong"))
                hoaDon["ten_phong"] = it.getString(it.getColumnIndexOrThrow("ten_phong"))
                hoaDon["ten_khach_hang"] = it.getString(it.getColumnIndexOrThrow("ten_khach_hang"))
                hoaDon["thang"] = it.getInt(it.getColumnIndexOrThrow("thang"))
                hoaDon["nam"] = it.getInt(it.getColumnIndexOrThrow("nam"))
                hoaDon["dien_so_cu"] = it.getDouble(it.getColumnIndexOrThrow("dien_so_cu"))
                hoaDon["dien_so_moi"] = it.getDouble(it.getColumnIndexOrThrow("dien_so_moi"))
                hoaDon["don_gia_dien"] = it.getDouble(it.getColumnIndexOrThrow("don_gia_dien"))
                hoaDon["nuoc_so_cu"] = it.getDouble(it.getColumnIndexOrThrow("nuoc_so_cu"))
                hoaDon["nuoc_so_moi"] = it.getDouble(it.getColumnIndexOrThrow("nuoc_so_moi"))
                hoaDon["don_gia_nuoc"] = it.getDouble(it.getColumnIndexOrThrow("don_gia_nuoc"))
                hoaDon["tong_tien"] = it.getDouble(it.getColumnIndexOrThrow("tong_tien"))
                hoaDon["da_thanh_toan"] = it.getInt(it.getColumnIndexOrThrow("da_thanh_toan"))
                hoaDonList.add(hoaDon)
            }
        }

        return hoaDonList
    }
    fun layHoaDonChuaThanhToan(): List<HashMap<String, Any>> {
        Log.d("DatabaseHelper", "=== LẤY HÓA ĐƠN CHƯA THANH TOÁN ===")

        val hoaDonList = ArrayList<HashMap<String, Any>>()
        val db = this.readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM HoaDon WHERE da_thanh_toan = 0 ORDER BY nam DESC, thang DESC",
            null
        )

        cursor.use {
            Log.d("DatabaseHelper", "• Số hóa đơn chưa thanh toán: ${it.count}")

            while (it.moveToNext()) {
                val hoaDon = HashMap<String, Any>()
                hoaDon["id"] = it.getString(it.getColumnIndexOrThrow("id"))
                hoaDon["ma_phong"] = it.getString(it.getColumnIndexOrThrow("ma_phong"))
                hoaDon["ten_phong"] = it.getString(it.getColumnIndexOrThrow("ten_phong"))
                hoaDon["ten_khach_hang"] = it.getString(it.getColumnIndexOrThrow("ten_khach_hang"))
                hoaDon["thang"] = it.getInt(it.getColumnIndexOrThrow("thang"))
                hoaDon["nam"] = it.getInt(it.getColumnIndexOrThrow("nam"))
                hoaDon["tong_tien"] = it.getDouble(it.getColumnIndexOrThrow("tong_tien"))
                hoaDonList.add(hoaDon)
            }
        }

        return hoaDonList
    }


    fun layTatCaKhachHang(): ArrayList<HashMap<String, Any>> {
        val khachHangList = ArrayList<HashMap<String, Any>>()
        val db = this.readableDatabase

        val cursor = db.rawQuery("SELECT * FROM KhachHang ORDER BY ngay_tao DESC", null)

        cursor.use {
            while (it.moveToNext()) {
                val khachHang = HashMap<String, Any>()
                khachHang["id"] = it.getString(it.getColumnIndexOrThrow("id"))
                khachHang["ho_ten"] = it.getString(it.getColumnIndexOrThrow("ho_ten"))
                khachHang["cccd"] = it.getString(it.getColumnIndexOrThrow("cccd"))
                khachHang["sdt"] = it.getString(it.getColumnIndexOrThrow("sdt"))
                khachHang["email"] = it.getString(it.getColumnIndexOrThrow("email"))
                khachHang["dia_chi"] = it.getString(it.getColumnIndexOrThrow("dia_chi"))
                khachHang["ma_phong"] = it.getString(it.getColumnIndexOrThrow("ma_phong"))
                khachHang["ten_phong"] = it.getString(it.getColumnIndexOrThrow("ten_phong"))
                khachHang["gia_phong"] = it.getDouble(it.getColumnIndexOrThrow("gia_phong"))
                khachHang["tien_coc"] = it.getDouble(it.getColumnIndexOrThrow("tien_coc"))
                khachHang["trang_thai"] = it.getString(it.getColumnIndexOrThrow("trang_thai"))
                khachHang["ngay_bat_dau"] = it.getString(it.getColumnIndexOrThrow("ngay_bat_dau"))
                khachHang["ngay_ket_thuc"] = it.getString(it.getColumnIndexOrThrow("ngay_ket_thuc"))
                khachHang["ngay_tao"] = it.getString(it.getColumnIndexOrThrow("ngay_tao"))
                khachHangList.add(khachHang)
            }
        }
        return khachHangList
    }

    fun themKhachHang(values: ContentValues): Long {
        val db = this.writableDatabase
        return db.insert("KhachHang", null, values)
    }

    fun xoaKhachHang(id: String): Int {
        val db = this.writableDatabase
        return db.delete("KhachHang", "id = ?", arrayOf(id))
    }

    fun capNhatTrangThaiPhong(maPhong: String, trangThai: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("trang_thai", trangThai)
        }
        return db.update("Phong", values, "ma_phong = ?", arrayOf(maPhong))
    }

    fun capNhatThongTinPhong(
        maPhong: String,
        trangThai: String,
        khachHangId: String,
        tenKhachHang: String,
        ngayBatDauThue: String
    ): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("trang_thai", trangThai)
            put("khach_hang_id", khachHangId)
            put("ten_khach_hang", tenKhachHang)
            put("ngay_bat_dau_thue", ngayBatDauThue)
        }
        return db.update("Phong", values, "ma_phong = ?", arrayOf(maPhong))
    }

    fun demTongHoaDon(): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM HoaDon", null)
        return cursor.use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun tinhTongDoanhThu(): Double {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT SUM(tong_tien) FROM HoaDon WHERE da_thanh_toan = 1", null)
        return cursor.use {
            if (it.moveToFirst()) it.getDouble(0) else 0.0
        }
    }

    fun kiemTraPhongTonTai(maPhong: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM Phong WHERE ma_phong = ?", arrayOf(maPhong))
        return cursor.use {
            it.moveToFirst() && it.getInt(0) > 0
        }
    }

    fun capNhatTrangThaiHoaDon(id: String, daThanhToan: Boolean): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("da_thanh_toan", if (daThanhToan) 1 else 0)
        }
        return db.update("HoaDon", values, "id = ?", arrayOf(id))
    }

    fun themThanhToan(
        id: String = UUID.randomUUID().toString(),
        hoaDonId: String,
        maGiaoDich: String,
        phuongThuc: String,
        soTien: Double,
        ngayThanhToan: String,
        ghiChu: String = ""
    ): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("id", id)
            put("hoa_don_id", hoaDonId)
            put("ma_giao_dich", maGiaoDich)
            put("phuong_thuc", phuongThuc)
            put("so_tien", soTien)
            put("ngay_thanh_toan", ngayThanhToan)
            put("ghi_chu", ghiChu)
        }
        return db.insert("ThanhToan", null, values)
    }

    fun xoaHoaDon(id: String): Int {
        val db = this.writableDatabase
        return db.delete("HoaDon", "id = ?", arrayOf(id))
    }

    fun xoaPhong(maPhong: String): Int {
        val db = this.writableDatabase
        return db.delete("Phong", "ma_phong = ?", arrayOf(maPhong))
    }
}