package com.example.doan

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.NumberFormat
import java.util.*

class KhachHangActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnThemKhach: ImageView
    private lateinit var edtTimKiem: EditText
    private lateinit var spinnerLoc: Spinner
    private lateinit var tvDangThue: TextView
    private lateinit var tvDaTraPhong: TextView
    private lateinit var tvTongKhach: TextView
    private lateinit var recyclerKhachHang: RecyclerView
    private lateinit var fabThemNhanh: FloatingActionButton

    private lateinit var dbHelper: DatabaseHelper
    private var originalKhachHangList: MutableList<HashMap<String, Any>> = mutableListOf()
    private var currentKhachHangList: MutableList<HashMap<String, Any>> = mutableListOf()
    private lateinit var adapter: KhachHangAdapter

    private val filterOptions = arrayOf("Tất cả", "Đang thuê", "Đã trả phòng")
    private val currencyFormat = NumberFormat.getNumberInstance(Locale.getDefault())

    private val TAG = "KhachHangActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            Log.d(TAG, "=== BẮT ĐẦU KHACHHANGACTIVITY ===")
            setContentView(R.layout.activity_khach_hang)
            Log.d(TAG, "Đã load layout thành công")

            // Khởi tạo DatabaseHelper
            dbHelper = DatabaseHelper.getInstance(this)
            Log.d(TAG, "Đã khởi tạo DatabaseHelper")

            // Ánh xạ view
            anhXaView()
            Log.d(TAG, "Đã ánh xạ view")

            // Thiết lập RecyclerView (ban đầu với danh sách rỗng)
            setupRecyclerView()

            // Thiết lập Spinner
            setupSpinner()

            // Xử lý sự kiện
            xuLySuKien()

            // Load dữ liệu từ database
            loadKhachHangTuDatabase()

        } catch (e: Exception) {
            Log.e(TAG, "LỖI NGHIÊM TRỌNG trong onCreate: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Lỗi khởi tạo: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun anhXaView() {
        try {
            btnBack = findViewById(R.id.btn_back)
            btnThemKhach = findViewById(R.id.btn_them_khach)
            edtTimKiem = findViewById(R.id.edt_tim_kiem)
            spinnerLoc = findViewById(R.id.spinner_loc)
            tvDangThue = findViewById(R.id.tv_dang_thue)
            tvDaTraPhong = findViewById(R.id.tv_da_tra_phong)
            tvTongKhach = findViewById(R.id.tv_tong_khach)
            recyclerKhachHang = findViewById(R.id.recycler_khach_hang)
            fabThemNhanh = findViewById(R.id.fab_them_nhanh)
            Log.d(TAG, "✅ Đã ánh xạ tất cả view")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Lỗi ánh xạ view: ${e.message}")
            throw e
        }
    }

    private fun setupRecyclerView() {
        try {
            Log.d(TAG, "=== SETUP RECYCLERVIEW ===")

            // Khởi tạo danh sách rỗng
            originalKhachHangList = mutableListOf()
            currentKhachHangList = mutableListOf()

            // Thiết lập layout manager
            recyclerKhachHang.layoutManager = LinearLayoutManager(this)
            Log.d(TAG, "Đã set layout manager")

            // Tạo adapter với danh sách rỗng ban đầu
            adapter = KhachHangAdapter(currentKhachHangList) { khachHang ->
                moChiTietKhachHang(khachHang)
            }

            // Gán adapter cho RecyclerView
            recyclerKhachHang.adapter = adapter
            Log.d(TAG, "Đã set adapter với danh sách rỗng")

        } catch (e: Exception) {
            Log.e(TAG, "Lỗi setup RecyclerView: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Lỗi thiết lập danh sách: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun loadKhachHangTuDatabase() {
        try {
            Log.d(TAG, "=== LOAD KHACH HANG TU DATABASE ===")

            // Gọi hàm từ DatabaseHelper để lấy dữ liệu
            val danhSachTuDB = dbHelper.layTatCaKhachHang()
            Log.d(TAG, "Database trả về ${danhSachTuDB.size} khách hàng")

            // DEBUG: In ra để kiểm tra dữ liệu
            if (danhSachTuDB.isNotEmpty()) {
                Log.d(TAG, "DỮ LIỆU TỪ DATABASE:")
                for ((index, khach) in danhSachTuDB.withIndex()) {
                    Log.d(TAG, "${index + 1}. ${khach["ho_ten"]} | ${khach["sdt"]} | ${khach["ma_phong"]} | ${khach["trang_thai"]} | Tiền cọc: ${khach["tien_coc"]}")
                }
            } else {
                Log.d(TAG, "Database KHÁCH HÀNG trống - Có thể chưa có dữ liệu mẫu")
                runOnUiThread {
                    Toast.makeText(this, "Chưa có dữ liệu khách hàng trong database", Toast.LENGTH_SHORT).show()
                }
            }

            if (danhSachTuDB.isNotEmpty()) {
                // Cập nhật danh sách
                originalKhachHangList.clear()
                originalKhachHangList.addAll(danhSachTuDB)

                currentKhachHangList.clear()
                currentKhachHangList.addAll(danhSachTuDB)

                // Cập nhật adapter
                adapter.updateData(currentKhachHangList)

                // Cập nhật thống kê
                updateThongKe(currentKhachHangList)

                Log.d(TAG, "✅ Đã load ${currentKhachHangList.size} khách hàng từ database")
                runOnUiThread {
                    Toast.makeText(this, "Đã tải ${currentKhachHangList.size} khách hàng", Toast.LENGTH_SHORT).show()
                }
            } else {
                // Nếu database trống, show message
                runOnUiThread {
                    Toast.makeText(this, "Chưa có dữ liệu khách hàng. Vui lòng thêm khách hàng mới.", Toast.LENGTH_LONG).show()
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "❌ Lỗi load từ database: ${e.message}")
            e.printStackTrace()

            runOnUiThread {
                Toast.makeText(this, "Lỗi tải dữ liệu từ database: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupSpinner() {
        try {
            val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, filterOptions)
            adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerLoc.adapter = adapterSpinner

            spinnerLoc.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    locDuLieuTheoOption(filterOptions[position])
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi setup Spinner: ${e.message}")
        }
    }

    private fun xuLySuKien() {
        // Nút quay lại
        btnBack.setOnClickListener {
            finish()
        }

        // Nút thêm khách (trên header)
        btnThemKhach.setOnClickListener {
            moThemKhachHang()
        }

        // Nút thêm nhanh (FAB)
        fabThemNhanh.setOnClickListener {
            moThemKhachHang()
        }

        // Tìm kiếm theo text
        edtTimKiem.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                timKiemKhachHang(s.toString())
            }
        })
    }

    private fun moThemKhachHang() {
        try {
            val intent = Intent(this, ThemKhachHangActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi mở ThemKhachHangActivity: ${e.message}")
            Toast.makeText(this, "Không thể mở màn hình thêm khách hàng", Toast.LENGTH_SHORT).show()
        }
    }

    private fun moChiTietKhachHang(khachHang: HashMap<String, Any>) {
        try {
            val tenKhach = khachHang["ho_ten"] as? String ?: "Không tên"
            val maPhong = khachHang["ma_phong"] as? String ?: ""
            Toast.makeText(this, "Chi tiết: $tenKhach - Phòng $maPhong", Toast.LENGTH_SHORT).show()

            // TODO: Mở activity chi tiết khách hàng
            // val intent = Intent(this, ChiTietKhachHangActivity::class.java)
            // intent.putExtra("KHACH_HANG_ID", khachHang["id"] as? String ?: "")
            // startActivity(intent)

        } catch (e: Exception) {
            Log.e(TAG, "Lỗi mở chi tiết: ${e.message}")
        }
    }

    private fun timKiemKhachHang(keyword: String) {
        try {
            if (keyword.isEmpty()) {
                // Nếu không có từ khóa, hiển thị toàn bộ theo filter hiện tại
                val selectedFilter = spinnerLoc.selectedItem as? String ?: "Tất cả"
                locDuLieuTheoOption(selectedFilter)
                return
            }

            val filteredList = originalKhachHangList.filter {
                val hoTen = it["ho_ten"] as? String ?: ""
                val sdt = it["sdt"] as? String ?: ""
                val maPhong = it["ma_phong"] as? String ?: ""
                val cccd = it["cccd"] as? String ?: ""

                hoTen.contains(keyword, true) ||
                        sdt.contains(keyword) ||
                        maPhong.contains(keyword, true) ||
                        cccd.contains(keyword)
            }.toMutableList()

            currentKhachHangList.clear()
            currentKhachHangList.addAll(filteredList)
            adapter.updateData(currentKhachHangList)
            updateThongKe(currentKhachHangList)

        } catch (e: Exception) {
            Log.e(TAG, "Lỗi tìm kiếm: ${e.message}")
        }
    }

    private fun locDuLieuTheoOption(option: String) {
        try {
            val filteredList = when (option) {
                "Đang thuê" -> originalKhachHangList.filter {
                    (it["trang_thai"] as? String ?: "") == "Đang thuê"
                }.toMutableList()
                "Đã trả phòng" -> originalKhachHangList.filter {
                    (it["trang_thai"] as? String ?: "") == "Đã trả phòng"
                }.toMutableList()
                else -> originalKhachHangList // Tất cả
            }

            currentKhachHangList.clear()
            currentKhachHangList.addAll(filteredList)
            adapter.updateData(currentKhachHangList)

            // Cập nhật thống kê sau khi lọc
            updateThongKe(currentKhachHangList)

            Log.d(TAG, "Đã lọc theo '$option': ${currentKhachHangList.size} kết quả")

        } catch (e: Exception) {
            Log.e(TAG, "Lỗi lọc dữ liệu: ${e.message}")
        }
    }

    private fun updateThongKe(list: List<HashMap<String, Any>>) {
        try {
            val dangThue = list.count {
                (it["trang_thai"] as? String ?: "") == "Đang thuê"
            }
            val daTraPhong = list.count {
                (it["trang_thai"] as? String ?: "") == "Đã trả phòng"
            }
            val tongKhach = list.size

            tvDangThue.text = dangThue.toString()
            tvDaTraPhong.text = daTraPhong.toString()
            tvTongKhach.text = tongKhach.toString()

            Log.d(TAG, "📊 Thống kê: Đang thuê=$dangThue, Đã trả=$daTraPhong, Tổng=$tongKhach")

        } catch (e: Exception) {
            Log.e(TAG, "Lỗi load thống kê: ${e.message}")
            tvDangThue.text = "0"
            tvDaTraPhong.text = "0"
            tvTongKhach.text = "0"
        }
    }

    // ADAPTER HOÀN CHỈNH
    inner class KhachHangAdapter(
        private var khachHangList: MutableList<HashMap<String, Any>>,
        private val onItemClick: (HashMap<String, Any>) -> Unit
    ) : RecyclerView.Adapter<KhachHangAdapter.KhachHangViewHolder>() {

        inner class KhachHangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvTenKhach: TextView = itemView.findViewById(R.id.tv_ten_khach)
            val tvTrangThai: TextView = itemView.findViewById(R.id.tv_trang_thai)
            val tvPhong: TextView = itemView.findViewById(R.id.tv_phong)
            val tvSDT: TextView = itemView.findViewById(R.id.tv_sdt)
            val tvGiaPhong: TextView = itemView.findViewById(R.id.tv_gia_phong)
            val tvNgayVao: TextView = itemView.findViewById(R.id.tv_ngay_vao)
            val tvTienCoc: TextView = itemView.findViewById(R.id.tv_tien_coc)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KhachHangViewHolder {
            try {
                val view = layoutInflater.inflate(R.layout.item_khach_hang, parent, false)
                return KhachHangViewHolder(view)
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi inflate layout: ${e.message}")
                // Tạo một TextView đơn giản nếu layout lỗi
                val textView = TextView(parent.context)
                textView.text = "Lỗi hiển thị"
                return KhachHangViewHolder(textView)
            }
        }

        override fun onBindViewHolder(holder: KhachHangViewHolder, position: Int) {
            try {
                if (position >= khachHangList.size) return

                val khachHang = khachHangList[position]

                // Lấy dữ liệu từ HashMap với giá trị mặc định
                val hoTen = khachHang["ho_ten"] as? String ?: "Không tên"
                val trangThai = khachHang["trang_thai"] as? String ?: "Không xác định"
                val maPhong = khachHang["ma_phong"] as? String ?: "Không có"
                val tenPhong = khachHang["ten_phong"] as? String ?: ""
                val sdt = khachHang["sdt"] as? String ?: "Không có"
                val giaPhong = (khachHang["gia_phong"] as? Number)?.toDouble() ?: 0.0
                val tienCoc = (khachHang["tien_coc"] as? Number)?.toDouble() ?: 0.0
                val ngayBatDau = khachHang["ngay_bat_dau"] as? String ?: "Không có"

                // Hiển thị thông tin
                holder.tvTenKhach.text = hoTen
                holder.tvTrangThai.text = trangThai

                // Hiển thị phòng
                val phongText = if (tenPhong.isNotEmpty())
                    "Phòng: $maPhong - $tenPhong"
                else
                    "Phòng: $maPhong"
                holder.tvPhong.text = phongText

                // Hiển thị số điện thoại
                holder.tvSDT.text = "📞 $sdt"

                // Hiển thị giá phòng
                holder.tvGiaPhong.text = "${currencyFormat.format(giaPhong)} đ"

                // Hiển thị ngày vào
                holder.tvNgayVao.text = "📅 $ngayBatDau"

                // Hiển thị tiền cọc
                holder.tvTienCoc.text = "💰 Cọc: ${currencyFormat.format(tienCoc)} đ"

                // Thiết lập màu cho trạng thái
                when (trangThai) {
                    "Đang thuê" -> {
                        holder.tvTrangThai.setBackgroundColor(ContextCompat.getColor(this@KhachHangActivity, android.R.color.holo_green_dark))
                        holder.tvTrangThai.setTextColor(ContextCompat.getColor(this@KhachHangActivity, android.R.color.white))
                    }
                    "Đã trả phòng" -> {
                        holder.tvTrangThai.setBackgroundColor(ContextCompat.getColor(this@KhachHangActivity, android.R.color.holo_orange_dark))
                        holder.tvTrangThai.setTextColor(ContextCompat.getColor(this@KhachHangActivity, android.R.color.white))
                    }
                    else -> {
                        holder.tvTrangThai.setBackgroundColor(ContextCompat.getColor(this@KhachHangActivity, android.R.color.darker_gray))
                        holder.tvTrangThai.setTextColor(ContextCompat.getColor(this@KhachHangActivity, android.R.color.white))
                    }
                }

                // Xử lý click
                holder.itemView.setOnClickListener {
                    onItemClick(khachHang)
                }

            } catch (e: Exception) {
                Log.e(TAG, "Lỗi bind view holder tại vị trí $position: ${e.message}")
                holder.tvTenKhach.text = "Lỗi hiển thị"
            }
        }

        override fun getItemCount(): Int = khachHangList.size

        fun updateData(newList: MutableList<HashMap<String, Any>>) {
            khachHangList = newList
            notifyDataSetChanged()
            Log.d(TAG, "Adapter đã update với ${newList.size} items")
        }
    }

    override fun onResume() {
        super.onResume()
        // Load lại dữ liệu từ database khi quay lại màn hình
        try {
            Log.d(TAG, "=== ON RESUME - LOAD LẠI DỮ LIỆU ===")
            loadKhachHangTuDatabase()
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi refresh dữ liệu khi onResume: ${e.message}")
        }
    }
}