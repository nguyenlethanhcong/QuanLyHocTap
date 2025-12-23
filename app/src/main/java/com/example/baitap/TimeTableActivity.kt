package com.example.baitap

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

/**
 * TimeTableActivity: Màn hình quản lý Thời khóa biểu.
 * Hỗ trợ các chức năng: Thêm, Sửa, Xóa và đặc biệt là KIỂM TRA TRÙNG LỊCH.
 */
class TimeTableActivity : AppCompatActivity() {
    private lateinit var db: AppDB
    private var selectedTKB: Timetable? = null // Lưu đối tượng đang được chọn để Sửa/Xóa

    // --- Dữ liệu mẫu phục vụ cho các Spinner ---
    private val dsThu = arrayOf("Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ Nhật")
    private val dsTiet = Array(12) { i -> "Tiết ${i + 1}" } // Tạo danh sách từ Tiết 1 đến Tiết 12
    private var dsTenMon = listOf<String>()

    // Views
    private lateinit var spnDay: Spinner
    private lateinit var spnSubjectName: Spinner
    private lateinit var spnStart: Spinner
    private lateinit var spnEnd: Spinner
    private lateinit var lv: ListView
    private lateinit var btnAdd: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var btnExit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_time_table)

        db = AppDB.get(this)
        setControl()
        setEvent()
        loadList() // Tải dữ liệu lên ListView ngay khi mở màn hình
    }

    /**
     * Ánh xạ View và khởi tạo các Adapter cho Spinner
     */
    private fun setControl() {
        spnDay = findViewById(R.id.spnDay)
        spnSubjectName = findViewById(R.id.spnSubjectName)
        spnStart = findViewById(R.id.spnStartLesson)
        spnEnd = findViewById(R.id.spnEndLesson)
        lv = findViewById(R.id.lvTimetable)
        btnAdd = findViewById(R.id.btnAddT)
        btnUpdate = findViewById(R.id.btnUpdateT)
        btnDelete = findViewById(R.id.btnDeleteT)
        btnExit = findViewById(R.id.btnExitT)

        // 1. Spinner chọn Thứ
        spnDay.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dsThu)

        // 2. Spinner chọn Tiết bắt đầu và Tiết kết thúc
        val adapterTiet = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dsTiet)
        spnStart.adapter = adapterTiet
        spnEnd.adapter = adapterTiet

        // 3. Spinner chọn Tên môn (Lấy dữ liệu thực tế từ bảng subjects trong Database)
        dsTenMon = db.subjectDao().getAll().map { it.subjectName }
        spnSubjectName.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dsTenMon)
    }

    private fun setEvent() {
        /**
         * SỰ KIỆN CLICK LISTVIEW:
         * Khi người dùng chọn một dòng, đổ ngược dữ liệu lên các Spinner để chỉnh sửa.
         */
        lv.setOnItemClickListener { _, _, i, _ ->
            val list = db.timetableDao().getAll()
            selectedTKB = list[i]
            selectedTKB?.let { tkb ->
                spnDay.setSelection(dsThu.indexOf(tkb.dayOfWeek))
                val posMon = dsTenMon.indexOf(tkb.subjectName)
                if (posMon >= 0) spnSubjectName.setSelection(posMon)

                try {
                    // Tách chuỗi "Tiết 1-3" để lấy số 1 và số 3
                    val range = tkb.lessonTime.replace("Tiết ", "").split("-")
                    spnStart.setSelection(range[0].toInt() - 1) // Trừ 1 vì Index của Spinner bắt đầu từ 0
                    spnEnd.setSelection(range[1].toInt() - 1)
                } catch (e: Exception) {}
            }
        }

        /**
         * NÚT THÊM: Có kiểm tra logic tiết học và kiểm tra trùng lịch.
         */
        btnAdd.setOnClickListener {
            val start = spnStart.selectedItemPosition + 1
            val end = spnEnd.selectedItemPosition + 1
            val thu = spnDay.selectedItem.toString()

            // Kiểm tra tính logic của thời gian
            if (start > end) {
                Toast.makeText(this, "Tiết bắt đầu phải nhỏ hơn hoặc bằng tiết kết thúc", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // KIỂM TRA TRÙNG LỊCH: Gọi hàm helper isOverlap
            if (isOverlap(thu, start, end, null)) {
                Toast.makeText(this, "TRÙNG LỊCH! $thu, tiết $start-$end đã có môn khác.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val newItem = Timetable(
                dayOfWeek = thu,
                subjectName = spnSubjectName.selectedItem.toString(),
                lessonTime = "Tiết $start-$end"
            )
            db.timetableDao().insert(newItem)
            loadList() // Cập nhật ListView
            Toast.makeText(this, "Thêm lịch học thành công", Toast.LENGTH_SHORT).show()
        }

        /**
         * NÚT CẬP NHẬT: Tương tự nút thêm nhưng truyền ID hiện tại để bỏ qua khi kiểm tra trùng.
         */
        btnUpdate.setOnClickListener {
            selectedTKB?.let { tkb ->
                val start = spnStart.selectedItemPosition + 1
                val end = spnEnd.selectedItemPosition + 1
                val thu = spnDay.selectedItem.toString()

                if (start > end) {
                    Toast.makeText(this, "Thời gian học không hợp lệ", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // KIỂM TRA TRÙNG: Truyền tkb.id để tránh so sánh trùng với chính bản ghi đang sửa
                if (isOverlap(thu, start, end, tkb.id)) {
                    Toast.makeText(this, "KHÔNG THỂ SỬA: Trùng lịch với môn khác đã có!", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                val updated = tkb.copy(
                    dayOfWeek = thu,
                    subjectName = spnSubjectName.selectedItem.toString(),
                    lessonTime = "Tiết $start-$end"
                )
                db.timetableDao().update(updated)
                loadList()
                Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
            }
        }

        /**
         * NÚT XÓA: Xóa bản ghi đang được chọn.
         */
        btnDelete.setOnClickListener {
            selectedTKB?.let {
                db.timetableDao().delete(it)
                loadList()
                selectedTKB = null
                Toast.makeText(this, "Đã xóa lịch học", Toast.LENGTH_SHORT).show()
            }
        }

        btnExit.setOnClickListener { finish() }
    }

    private fun loadList() {
        val list = db.timetableDao().getAll()
        lv.adapter = TimeTableAdapter(this, R.layout.item_timetable, list)
    }

    /**
     * HÀM QUAN TRỌNG: KIỂM TRA TRÙNG LỊCH (Overlap Detection)
     * Thuật toán: Hai khoảng thời gian (S1-E1) và (S2-E2) trùng nhau khi: (S1 <= E2) VÀ (S2 <= E1)
     *
     * @param thu: Thứ cần kiểm tra.
     * @param newStart: Tiết bắt đầu mới.
     * @param newEnd: Tiết kết thúc mới.
     * @param ignoreId: ID cần bỏ qua (dùng cho chức năng Sửa).
     */
    private fun isOverlap(thu: String, newStart: Int, newEnd: Int, ignoreId: Int?): Boolean {
        val listAll = db.timetableDao().getAll()
        for (item in listAll) {
            // Nếu là thao tác Sửa, không so sánh với chính bản thân nó trong DB
            if (ignoreId != null && item.id == ignoreId) continue

            // Chỉ kiểm tra trùng nếu cùng một Thứ trong tuần
            if (item.dayOfWeek == thu) {
                try {
                    // Phân tích chuỗi "Tiết X-Y" thành 2 số nguyên
                    val range = item.lessonTime.replace("Tiết ", "").split("-")
                    val existStart = range[0].toInt()
                    val existEnd = range[1].toInt()

                    // Áp dụng thuật toán kiểm tra giao thoa khoảng
                    if (newStart <= existEnd && existStart <= newEnd) {
                        return true // Phát hiện có sự chồng chéo thời gian
                    }
                } catch (e: Exception) {}
            }
        }
        return false // An toàn, không trùng
    }
}
