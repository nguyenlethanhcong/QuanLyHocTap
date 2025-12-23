package com.example.baitap

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

/**
 * SubjectList: Màn hình hiển thị danh sách môn học dưới dạng bảng tra cứu.
 * Hỗ trợ lọc dữ liệu thời gian thực (Real-time search) theo Tên môn và Học kỳ.
 */
class SubjectList : AppCompatActivity() {
    // --- Khai báo View ---
    private lateinit var lvSubjectTable: ListView
    private lateinit var edtSearchName: EditText
    private lateinit var edtSearchSemester: EditText
    private lateinit var db: AppDB

    // --- Khai báo Adapter và List dữ liệu ---
    private lateinit var adapter: SubjectTableAdapter
    private var listAll = mutableListOf<Subject>()      // Danh sách gốc lấy từ DB
    private var listFilter = mutableListOf<Subject>()   // Danh sách sau khi đã lọc để hiển thị lên giao diện

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subject_list)

        // --- Cấu hình Toolbar (Thanh tiêu đề) ---
        val toolbar: androidx.appcompat.widget.Toolbar? = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Hiện nút quay lại (Back)
        supportActionBar?.title = "Tra cứu môn học"

        setControl() // Ánh xạ View
        setEvent()   // Thiết lập dữ liệu và sự kiện
    }

    /**
     * Ánh xạ các thành phần giao diện từ XML
     */
    private fun setControl() {
        lvSubjectTable = findViewById(R.id.lvSubjectTable)
        edtSearchName = findViewById(R.id.edtSearchName)
        edtSearchSemester = findViewById(R.id.edtSearchSemester)
    }

    /**
     * Khởi tạo dữ liệu và gắn bộ lắng nghe thay đổi văn bản (Search)
     */
    private fun setEvent() {
        db = AppDB.get(this)

        // 1. Lấy toàn bộ môn học từ Database
        listAll = db.subjectDao().getAll().toMutableList()

        // 2. Ban đầu danh sách lọc sẽ chứa toàn bộ dữ liệu
        listFilter.addAll(listAll)

        // 3. Khởi tạo Adapter riêng cho dạng bảng (Row) và gắn vào ListView
        adapter = SubjectTableAdapter(this, R.layout.item_subject_row, listFilter)
        lvSubjectTable.adapter = adapter

        // 4. Lắng nghe thay đổi trên ô nhập Tên môn học
        edtSearchName.addTextChangedListener(watcher)

        // 5. Lắng nghe thay đổi trên ô nhập Học kỳ
        edtSearchSemester.addTextChangedListener(watcher)
    }

    /**
     * watcher: Bộ theo dõi thay đổi văn bản dùng chung cho cả 2 ô tìm kiếm.
     * Khi người dùng gõ vào bất kỳ ô nào, hàm filterData() sẽ được gọi.
     */
    private val watcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            filterData() // Gọi hàm lọc dữ liệu ngay khi văn bản thay đổi
        }

        override fun afterTextChanged(s: Editable?) {}
    }

    /**
     * Logic lọc dữ liệu kép (Multi-criteria filtering)
     */
    private fun filterData() {
        val nameQuery = edtSearchName.text.toString().trim()
        val semesterQuery = edtSearchSemester.text.toString().trim()

        // Xóa danh sách hiển thị cũ
        listFilter.clear()

        // Lọc danh sách gốc dựa trên 2 điều kiện
        val result = listAll.filter { subject ->
            // Điều kiện 1: Tên môn học có chứa từ khóa tìm kiếm (không phân biệt hoa thường)
            val matchesName = subject.subjectName.contains(nameQuery, ignoreCase = true)

            // Điều kiện 2: Học kỳ (nếu ô nhập trống thì bỏ qua điều kiện này - mặc định đúng)
            val matchesSemester = if (semesterQuery.isEmpty()) {
                true
            } else {
                subject.semester.toString() == semesterQuery
            }

            // Trả về true nếu thỏa mãn cả 2 điều kiện
            matchesName && matchesSemester
        }

        // Cập nhật lại danh sách hiển thị và thông báo cho Adapter vẽ lại giao diện
        listFilter.addAll(result)
        adapter.notifyDataSetChanged()
    }

    /**
     * Xử lý nút Back trên Toolbar
     */
    override fun onSupportNavigateUp(): Boolean {
        finish() // Đóng Activity hiện tại
        return true
    }
}
