package com.example.baitap

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import kotlin.random.Random

/**
 * SubjectManagement: Màn hình quản trị danh mục môn học.
 * Cho phép người dùng thực hiện các thao tác CRUD (Create, Read, Update, Delete).
 */
class SubjectManagement : AppCompatActivity() {
    private lateinit var db: AppDB
    private lateinit var adapter: SubjectAdapter
    private var listSubject = mutableListOf<Subject>()
    private var selectedSubject: Subject? = null // Lưu môn học đang được chọn để Sửa hoặc Xóa

    // --- Khai báo các thành phần giao diện (Views) ---
    private lateinit var tilSubName: TextInputLayout
    private lateinit var tilCredits: TextInputLayout
    private lateinit var edtCode: EditText
    private lateinit var edtName: EditText
    private lateinit var edtCredits: EditText
    private lateinit var edtSemester: EditText
    private lateinit var edtSearch: EditText
    private lateinit var lvSubjects: ListView

    // --- Khai báo các nút bấm (Buttons) ---
    private lateinit var btnAdd: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var btnExit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subject_management)

        setControl() // Ánh xạ View
        setEvent()   // Thiết lập sự kiện
    }

    /**
     * Hàm ánh xạ các thành phần từ XML vào code Kotlin
     */
    private fun setControl() {
        // Khởi tạo kết nối Database
        db = AppDB.get(this)

        // Ánh xạ các ô nhập liệu (Input)
        tilSubName = findViewById(R.id.tilSubName)
        tilCredits = findViewById(R.id.tilCredits)
        edtCode = findViewById(R.id.edtSubCode)
        edtName = findViewById(R.id.edtSubName)
        edtCredits = findViewById(R.id.edtCredits)
        edtSemester = findViewById(R.id.edtSemester)
        edtSearch = findViewById(R.id.edtSearch)
        lvSubjects = findViewById(R.id.lvSubjects)

        // Ánh xạ các nút bấm điều khiển
        btnAdd = findViewById(R.id.btnAddSub)
        btnUpdate = findViewById(R.id.btnUpdateSub)
        btnDelete = findViewById(R.id.btnDeleteSub)
        btnExit = findViewById(R.id.btnExit)
    }

    /**
     * Thiết lập các sự kiện tương tác người dùng
     */
    private fun setEvent() {
        // 1. Trạng thái mặc định khi mở màn hình
        edtCode.setText(generateRandomSubjectCode()) // Tạo mã môn ngẫu nhiên (MHxxxx)
        loadData() // Tải danh sách môn từ DB
        setupFocusChangeListeners() // Thiết lập ẩn lỗi khi người dùng bắt đầu nhập lại

        // 2. --- XỬ LÝ TÌM KIẾM MÔN HỌC (Real-time Search) ---
        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterSearch(s.toString()) // Lọc danh sách mỗi khi gõ phím
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // 3. --- CHỌN MỘT MÔN TRÊN DANH SÁCH (ListView Item Click) ---
        lvSubjects.setOnItemClickListener { _, _, position, _ ->
            selectedSubject = adapter.getItem(position) // Lấy object môn học tại dòng được nhấn
            selectedSubject?.let {
                // Đổ dữ liệu từ Object lên các ô nhập để người dùng chỉnh sửa
                edtCode.setText(it.subjectCode)
                edtName.setText(it.subjectName)
                edtCredits.setText(it.credits.toString())
                edtSemester.setText(it.semester.toString())
                resetErrors() // Xóa các thông báo lỗi cũ
            }
        }

        // 4. --- SỰ KIỆN NÚT THÊM (ADD) ---
        btnAdd.setOnClickListener {
            if (checkInput()) { // Kiểm tra tính hợp lệ của dữ liệu
                val sub = Subject(
                    subjectCode = edtCode.text.toString(),
                    subjectName = edtName.text.toString().trim(),
                    credits = edtCredits.text.toString().toInt(),
                    semester = edtSemester.text.toString().toIntOrNull() ?: 1,
                )
                db.subjectDao().insert(sub) // Lưu vào Room Database
                Toast.makeText(this, "Thêm môn học thành công!", Toast.LENGTH_SHORT).show()
                refreshUI() // Làm mới giao diện
            }
        }

        // 5. --- SỰ KIỆN NÚT CẬP NHẬT (UPDATE) ---
        btnUpdate.setOnClickListener {
            selectedSubject?.let {
                if (checkInput()) {
                    // Tạo bản sao đã cập nhật dữ liệu mới (Sử dụng 'copy' của Data Class)
                    val updatedSub = it.copy(
                        subjectName = edtName.text.toString().trim(),
                        credits = edtCredits.text.toString().toInt(),
                        semester = edtSemester.text.toString().toIntOrNull() ?: 1
                    )
                    db.subjectDao().update(updatedSub) // Cập nhật vào Database
                    Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                    refreshUI()
                }
            } ?: Toast.makeText(this, "Vui lòng chọn môn học từ danh sách trước", Toast.LENGTH_SHORT).show()
        }

        // 6. --- SỰ KIỆN NÚT XÓA (DELETE) ---
        btnDelete.setOnClickListener {
            selectedSubject?.let { subject ->
                // Hiển thị hộp thoại AlertDialog để yêu cầu người dùng xác nhận
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc chắn muốn xóa môn [${subject.subjectName}] không? \nLưu ý: Thao tác này có thể ảnh hưởng đến dữ liệu điểm liên quan.")
                    .setPositiveButton("Có, xóa") { _, _ ->
                        db.subjectDao().delete(subject) // Thực hiện xóa khỏi Database
                        Toast.makeText(this, "Đã xóa môn học", Toast.LENGTH_SHORT).show()
                        refreshUI()
                    }
                    .setNegativeButton("Hủy", null) // Không làm gì nếu người dùng nhấn Hủy
                    .show()
            } ?: Toast.makeText(this, "Vui lòng chọn môn học cần xóa", Toast.LENGTH_SHORT).show()
        }

        // 7. --- NÚT THOÁT ---
        btnExit.setOnClickListener { finish() }
    }

    /**
     * Hàm lọc danh sách môn học dựa trên từ khóa tìm kiếm
     */
    private fun filterSearch(query: String) {
        val fullList = db.subjectDao().getAll() // Lấy danh sách gốc từ DB
        val filteredList = fullList.filter {
            it.subjectName.contains(query, ignoreCase = true) // Lọc không phân biệt hoa thường
        }
        listSubject.clear()
        listSubject.addAll(filteredList)
        adapter.notifyDataSetChanged() // Cập nhật lại ListView
    }

    /**
     * Tải dữ liệu từ DB và khởi tạo Adapter
     */
    private fun loadData() {
        listSubject = db.subjectDao().getAll().toMutableList()
        adapter = SubjectAdapter(this, R.layout.item_subject, listSubject)
        lvSubjects.adapter = adapter
    }

    /**
     * Làm mới toàn bộ UI sau khi thực hiện thao tác (Thêm/Sửa/Xóa)
     */
    private fun refreshUI() {
        edtSearch.text.clear()
        loadData()
        clearFields() // Xóa trắng các ô nhập liệu
        currentFocus?.clearFocus() // Bỏ tập trung khỏi ô nhập hiện tại
    }

    /**
     * Kiểm tra tính hợp lệ của dữ liệu trước khi lưu (Validation)
     */
    private fun checkInput(): Boolean {
        if (edtName.text.toString().trim().isEmpty()) {
            tilSubName.error = "Tên môn học không được để trống"
            return false
        }
        if (edtCredits.text.toString().trim().isEmpty()) {
            tilCredits.error = "Vui lòng nhập số tín chỉ"
            return false
        }
        return true
    }

    /**
     * Thiết lập ẩn thông báo lỗi đỏ ngay khi người dùng nhấn vào ô nhập để sửa
     */
    private fun setupFocusChangeListeners() {
        listOf(edtName to tilSubName, edtCredits to tilCredits).forEach { (edit, til) ->
            edit.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) til.error = null }
        }
    }

    /**
     * Xóa sạch các nội dung trên Form để chuẩn bị cho lượt nhập tiếp theo
     */
    private fun clearFields() {
        edtName.text?.clear()
        edtCredits.text?.clear()
        edtSemester.text?.clear()
        edtCode.setText(generateRandomSubjectCode()) // Tạo mã mới cho lượt sau
        selectedSubject = null
        resetErrors()
    }

    /**
     * Ẩn tất cả thông báo lỗi trên các TextInputLayout
     */
    private fun resetErrors() {
        tilSubName.error = null
        tilCredits.error = null
    }

    /**
     * Hàm bổ trợ: Tạo mã môn học tự động theo định dạng MH + 4 số ngẫu nhiên
     */
    private fun generateRandomSubjectCode() = "MH${Random.nextInt(1000, 9999)}"
}
