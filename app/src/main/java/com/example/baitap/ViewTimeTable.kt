package com.example.baitap

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

/**
 * ViewTimeTable: Màn hình hiển thị Thời khóa biểu dưới dạng Bảng lưới (Grid).
 * Giúp sinh viên có cái nhìn tổng quan về lịch học trong tuần.
 */
class ViewTimeTable : AppCompatActivity() {
    private lateinit var db: AppDB
    // Mảng định nghĩa tiêu đề cột: Cột đầu tiên là số "Tiết", các cột sau là các Thứ
    private val dsThu = arrayOf("Tiết", "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "CN")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_time_table)
        db = AppDB.get(this)

        // --- Cấu hình Toolbar ---
        val toolbar: androidx.appcompat.widget.Toolbar? = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Nút Back
        supportActionBar?.title = "Thời khóa biểu"

        // Gọi hàm vẽ bảng
        drawTimetable()
    }

    /**
     * Xử lý khi nhấn nút Back trên thanh tiêu đề
     */
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    /**
     * Hàm drawTimetable: Xây dựng bảng lịch học bằng code (Dynamic UI)
     */
    private fun drawTimetable() {
        val table = findViewById<TableLayout>(R.id.tableTimetable)
        val headerRow = findViewById<TableRow>(R.id.headerRow)

        // Lấy toàn bộ dữ liệu lịch học từ Database
        val allData = db.timetableDao().getAll()

        // 1. VẼ DÒNG TIÊU ĐỀ (Header Row)
        // Duyệt qua mảng dsThu để tạo các ô tiêu đề màu xanh
        dsThu.forEach { thu ->
            headerRow.addView(createCell(thu, isBold = true, isHeader = true))
        }

        // 2. VẼ CÁC DÒNG TIẾT HỌC (Từ tiết 1 đến tiết 12)
        for (tiet in 1..12) {
            val row = TableRow(this)

            // --- LOGIC PHÂN TÁCH SÁNG/CHIỀU ---
            // Nếu là tiết 7, chèn một dòng thông báo nghỉ trưa để dễ quan sát
            if (tiet == 7) {
                val breakRow = TableRow(this)
                val breakText = TextView(this).apply {
                    text = "--- NGHỈ TRƯA ---"
                    gravity = Gravity.CENTER
                    setBackgroundColor(Color.parseColor("#EEEEEE")) // Màu xám nhạt
                    setPadding(10, 10, 10, 10)
                }
                val params = TableRow.LayoutParams()
                params.span = 8 // Trải dài qua tất cả 8 cột
                breakRow.addView(breakText, params)
                table.addView(breakRow)
            }

            // A. CỘT ĐẦU TIÊN: Hiển thị số thứ tự tiết (T1, T2...)
            row.addView(createCell("T$tiet", isBold = true))

            // B. CÁC CỘT THỨ (Từ Thứ 2 đến CN)
            for (i in 1..7) {
                val thuHienTai = dsThu[i]

                // Thuật toán: Tìm trong Database xem có môn nào học vào "Thứ i" và "Tiết t" không
                val monHoc = allData.find {
                    it.dayOfWeek == thuHienTai && checkInTime(it.lessonTime, tiet)
                }

                if (monHoc != null) {
                    // Nếu có môn học: Tạo ô màu vàng nhạt hiển thị tên môn
                    row.addView(createCell(monHoc.subjectName, isBold = false, isSubject = true))
                } else {
                    // Nếu trống: Tạo ô màu trắng bình thường
                    row.addView(createCell("", isBold = false))
                }
            }

            // Thêm dòng vừa tạo vào bảng chính
            table.addView(row)
        }
    }

    /**
     * Hàm createCell: Helper để tạo một ô TextView với định dạng chuẩn
     */
    private fun createCell(content: String, isBold: Boolean, isSubject: Boolean = false, isHeader: Boolean = false): TextView {
        return TextView(this).apply {
            text = content
            setPadding(20, 30, 20, 30)
            gravity = Gravity.CENTER
            // Cột "Tiết" hẹp hơn (120px), các cột môn học rộng hơn (300px)
            width = if (isHeader && content == "Tiết") 120 else 300
            minHeight = 150
            textSize = 14f

            // Thiết lập LayoutParams để tạo khoảng cách (Margins) giả làm đường viền kẻ ô
            val params = TableRow.LayoutParams()
            params.setMargins(1, 1, 1, 1)
            layoutParams = params

            // Thiết lập màu sắc dựa trên loại ô
            setBackgroundColor(when {
                isHeader -> Color.parseColor("#3F51B5")   // Màu xanh Header
                isSubject -> Color.parseColor("#FFF9C4")  // Màu vàng nhạt cho Môn học
                else -> Color.WHITE                       // Màu trắng cho ô trống
            })

            if (isHeader) setTextColor(Color.WHITE)      // Chữ trắng cho Header
            if (isBold) setTypeface(null, Typeface.BOLD) // Chữ đậm cho Header/Tiết
        }
    }

    /**
     * Hàm checkInTime: Kiểm tra một tiết cụ thể có nằm trong khoảng thời gian học không
     * Ví dụ: lessonRange = "Tiết 1-3", currentTiet = 2 -> Trả về true
     */
    private fun checkInTime(lessonRange: String, currentTiet: Int): Boolean {
        return try {
            // Loại bỏ chữ "Tiết " và tách số dựa trên dấu gạch ngang
            val range = lessonRange.replace("Tiết ", "").split("-")
            val start = range[0].toInt()
            val end = range[1].toInt()

            // Kiểm tra xem tiết hiện tại có nằm trong [start, end]
            currentTiet in start..end
        } catch (e: Exception) {
            false
        }
    }
}
