package com.example.doan.utility

import android.content.Context
import android.util.Log
import com.example.doan.model.HoaDon
import com.example.doan.model.NguoiDung
import com.example.doan.model.Phong
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

object ShareGPreference {

    private const val PREF_NAME = "UserPrefs"
    private const val TAG = "ShareGPreference"

    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_TEN_DANG_NHAP = "user_ten_dang_nhap"

    private const val KEY_USERS = "users_list"
    private const val KEY_HOA_DON = "hoa_don_list"
    private const val KEY_PHONG = "phong_list"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    // ================= ĐĂNG NHẬP =================

    fun luuTrangThaiDangNhap(context: Context, isLoggedIn: Boolean) {
        prefs(context).edit().putBoolean(KEY_IS_LOGGED_IN, isLoggedIn).apply()
    }

    fun daDangNhap(context: Context): Boolean =
        prefs(context).getBoolean(KEY_IS_LOGGED_IN, false)

    fun luuEmail(context: Context, email: String) {
        prefs(context).edit().putString(KEY_USER_EMAIL, email).apply()
    }

    fun layEmail(context: Context): String? =
        prefs(context).getString(KEY_USER_EMAIL, null)

    // Lưu và lấy tên đăng nhập
    fun luuTenDangNhap(context: Context, tenDangNhap: String) {
        prefs(context).edit().putString(KEY_USER_TEN_DANG_NHAP, tenDangNhap).apply()
    }

    fun layTenDangNhap(context: Context): String? =
        prefs(context).getString(KEY_USER_TEN_DANG_NHAP, null)

    // 🔥 LƯU + LẤY TÊN NGƯỜI DÙNG (hoTen)
    fun luuTenNguoiDung(context: Context, ten: String) {
        prefs(context).edit().putString(KEY_USER_NAME, ten).apply()
    }

    fun layTenNguoiDung(context: Context): String? =
        prefs(context).getString(KEY_USER_NAME, null)

    fun dangXuat(context: Context) {
        prefs(context).edit().clear().apply()
    }

    // ================= NGƯỜI DÙNG =================

    fun luuThongTinNguoiDung(context: Context, nguoiDung: NguoiDung) {
        val list = layDanhSachNguoiDung(context).toMutableList()
        list.add(nguoiDung)
        prefs(context).edit().putString(KEY_USERS, Gson().toJson(list)).apply()
    }

    fun layThongTinNguoiDung(context: Context, email: String): NguoiDung? {
        return try {
            val danhSach = layDanhSachNguoiDung(context)
            danhSach.find {
                it.email.equals(email.trim(), ignoreCase = true)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi lấy thông tin người dùng với email $email: ${e.message}")
            null
        }
    }

    fun layThongTinNguoiDungTheoTenDangNhap(context: Context, tenDangNhap: String): NguoiDung? =
        layDanhSachNguoiDung(context).find {
            it.tenDangNhap.equals(tenDangNhap.trim(), ignoreCase = true)
        }

    fun kiemTraEmailTonTai(context: Context, email: String): Boolean =
        layDanhSachNguoiDung(context).any {
            it.email.equals(email.trim(), ignoreCase = true)
        }

    fun kiemTraTenDangNhapTonTai(context: Context, tenDangNhap: String): Boolean =
        layDanhSachNguoiDung(context).any {
            it.tenDangNhap.equals(tenDangNhap.trim(), ignoreCase = true)
        }

    private fun layDanhSachNguoiDung(context: Context): List<NguoiDung> {
        return try {
            val json = prefs(context).getString(KEY_USERS, "[]") ?: "[]"
            Log.d(TAG, "layDanhSachNguoiDung - JSON: $json")

            if (json.isEmpty() || json == "[]") {
                Log.d(TAG, "layDanhSachNguoiDung - Danh sách rỗng")
                return emptyList()
            }

            val list = Gson().fromJson(json, Array<NguoiDung>::class.java).toList()
            Log.d(TAG, "layDanhSachNguoiDung - Tổng ${list.size} người dùng")
            list
        } catch (e: JsonSyntaxException) {
            Log.e(TAG, "Lỗi cú pháp JSON khi lấy danh sách người dùng: ${e.message}")
            emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi không xác định khi lấy danh sách người dùng: ${e.message}")
            emptyList()
        }
    }

    // ================= HÓA ĐƠN =================

    fun layDanhSachHoaDon(context: Context): List<HoaDon> {
        val json = prefs(context).getString(KEY_HOA_DON, "[]")
        return Gson().fromJson(json, Array<HoaDon>::class.java).toList()
    }

    // ================= PHÒNG =================

    fun layDanhSachPhong(context: Context): List<Phong> {
        val json = prefs(context).getString(KEY_PHONG, "[]")
        return Gson().fromJson(json, Array<Phong>::class.java).toList()
    }

    // ================= HÀM MỚI BỔ SUNG =================

    /**
     * Lấy thông tin hiển thị (email, tên, số điện thoại) của người dùng hiện tại
     */
    fun layThongTinHienThi(context: Context): Triple<String?, String?, String?> {
        return try {
            val email = layEmail(context)
            Log.d(TAG, "layThongTinHienThi - Email: $email")

            val nguoiDung = if (!email.isNullOrEmpty()) {
                val nd = layThongTinNguoiDung(context, email)
                Log.d(TAG, "layThongTinHienThi - Tìm thấy người dùng: ${nd != null}")
                nd
            } else {
                Log.d(TAG, "layThongTinHienThi - Email null hoặc rỗng")
                null
            }

            val ten = nguoiDung?.hoTen ?: layTenNguoiDung(context)
            val sdt = nguoiDung?.sdt

            Log.d(TAG, "layThongTinHienThi - Kết quả: Email=$email, Tên=$ten, SĐT=$sdt")

            Triple(email, ten, sdt)
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi trong layThongTinHienThi: ${e.message}")
            Triple(null, null, null)
        }
    }

    /**
     * Kiểm tra mật khẩu hiện tại có đúng không (bằng email)
     */
    fun kiemTraMatKhauHienTai(context: Context, email: String, matKhau: String): Boolean {
        val nguoiDung = layThongTinNguoiDung(context, email)
        return nguoiDung != null && nguoiDung.matKhau == matKhau
    }

    /**
     * Kiểm tra mật khẩu hiện tại có đúng không (bằng tên đăng nhập)
     */
    fun kiemTraMatKhauHienTaiTheoTenDangNhap(context: Context, tenDangNhap: String, matKhau: String): Boolean {
        val nguoiDung = layThongTinNguoiDungTheoTenDangNhap(context, tenDangNhap)
        return nguoiDung != null && nguoiDung.matKhau == matKhau
    }

    /**
     * Đổi mật khẩu cho người dùng (bằng email)
     */
    fun doiMatKhau(context: Context, email: String, matKhauMoi: String): Boolean {
        try {
            val danhSachNguoiDung = layDanhSachNguoiDung(context).toMutableList()
            val index = danhSachNguoiDung.indexOfFirst {
                it.email.equals(email, ignoreCase = true)
            }

            if (index != -1) {
                val nguoiDungCu = danhSachNguoiDung[index]
                val nguoiDungMoi = NguoiDung(
                    tenDangNhap = nguoiDungCu.tenDangNhap,
                    matKhau = matKhauMoi,  // Thay đổi mật khẩu
                    hoTen = nguoiDungCu.hoTen,
                    email = nguoiDungCu.email,
                    sdt = nguoiDungCu.sdt,
                    ngayTao = nguoiDungCu.ngayTao
                )

                danhSachNguoiDung[index] = nguoiDungMoi
                prefs(context).edit().putString(KEY_USERS, Gson().toJson(danhSachNguoiDung)).apply()
                return true
            }
            return false
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi đổi mật khẩu: ${e.message}")
            return false
        }
    }

    /**
     * Lưu thông tin cá nhân (chỉnh sửa thông tin)
     */
    fun luuThongTinCaNhan(
        context: Context,
        hoTen: String,
        email: String,
        sdt: String
    ): Boolean {
        try {
            val emailHienTai = layEmail(context)
            Log.d(TAG, "luuThongTinCaNhan - Email hiện tại: $emailHienTai, Email mới: $email")

            if (emailHienTai.isNullOrEmpty()) {
                Log.e(TAG, "luuThongTinCaNhan - Không tìm thấy email hiện tại")
                return false
            }

            val danhSachNguoiDung = layDanhSachNguoiDung(context).toMutableList()
            Log.d(TAG, "luuThongTinCaNhan - Tổng ${danhSachNguoiDung.size} người dùng")

            val index = danhSachNguoiDung.indexOfFirst {
                it.email.equals(emailHienTai, ignoreCase = true)
            }

            Log.d(TAG, "luuThongTinCaNhan - Tìm thấy index: $index")

            if (index != -1) {
                val nguoiDungCu = danhSachNguoiDung[index]
                val nguoiDungMoi = NguoiDung(
                    tenDangNhap = nguoiDungCu.tenDangNhap,
                    matKhau = nguoiDungCu.matKhau,
                    hoTen = hoTen,  // Cập nhật họ tên mới
                    email = email,  // Có thể thay đổi email
                    sdt = sdt,      // Cập nhật số điện thoại
                    ngayTao = nguoiDungCu.ngayTao
                )

                danhSachNguoiDung[index] = nguoiDungMoi

                // Cập nhật email trong SharedPreferences nếu email thay đổi
                if (email != emailHienTai) {
                    luuEmail(context, email)
                }

                // Cập nhật tên người dùng
                luuTenNguoiDung(context, hoTen)

                // Lưu danh sách người dùng
                val json = Gson().toJson(danhSachNguoiDung)
                prefs(context).edit().putString(KEY_USERS, json).apply()

                Log.d(TAG, "luuThongTinCaNhan - Lưu thành công")
                return true
            }

            Log.e(TAG, "luuThongTinCaNhan - Không tìm thấy người dùng với email: $emailHienTai")
            return false
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi lưu thông tin cá nhân: ${e.message}")
            e.printStackTrace()
            return false
        }
    }
}