package com.example.baitap

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout

class AddGrade : AppCompatActivity() {
    private lateinit var db: AppDB
    private lateinit var spinnerSemester: AutoCompleteTextView
    private lateinit var spinnerSubject: AutoCompleteTextView
    private lateinit var tilScore: TextInputLayout
    private lateinit var edtScore: EditText
    private lateinit var lvGrades: ListView
    private lateinit var btnSaveGrade: Button
    private lateinit var btnDeleteGrade: Button
    private lateinit var btnExit: Button

    private var listSubject = listOf<Subject>()
    private var selectedSubject: Subject? = null
    private var selectedSemester: Int = 1
    private var selectedGradeId: Int = -1 // -1 là chế độ Thêm mới
    private var listFullGrades = listOf<GradeWithSubject>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_grade)

        db = AppDB.get(this)
        setControl()
        setEvent()
        loadGradeHistory()
    }

    private fun setControl() {
        spinnerSemester = findViewById(R.id.spinnerSemester)
        spinnerSubject = findViewById(R.id.spinnerSubject)
        tilScore = findViewById(R.id.tilScore)
        edtScore = findViewById(R.id.edtScore)
        lvGrades = findViewById(R.id.lvGrades)
        btnSaveGrade = findViewById(R.id.btnSaveGrade)
        btnDeleteGrade = findViewById(R.id.btnDeleteGrade)
        btnExit = findViewById(R.id.btnExit)
    }

    private fun setEvent() {
        // 1. Cài đặt Học kỳ
        val semesters = listOf("Học kỳ 1", "Học kỳ 2", "Học kỳ 3", "Học kỳ 4")
        val semesterAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, semesters)
        spinnerSemester.setAdapter(semesterAdapter)

        spinnerSemester.setOnItemClickListener { _, _, position, _ ->
            selectedSemester = position + 1
            loadSubjectsBySemester(selectedSemester)
        }

        // 2. Nút Lưu/Cập nhật
        btnSaveGrade.setOnClickListener {
            if (validateInput()) {
                saveOrUpdateGrade()
            }
        }

        // 3. Nút Xóa
        btnDeleteGrade.setOnClickListener {
            deleteGrade()
        }

        // 4. Nút Thoát
        btnExit.setOnClickListener { finish() }

        // 5. Sự kiện click vào ListView
        lvGrades.setOnItemClickListener { _, _, position, _ ->
            val item = listFullGrades[position]
            fillDataToInput(item)
        }
    }

    // KIỂM TRA ĐIỀU KIỆN NHẬP
    private fun validateInput(): Boolean {
        val semesterStr = spinnerSemester.text.toString().trim()
        val subjectStr = spinnerSubject.text.toString().trim()
        val scoreStr = edtScore.text.toString().trim()

        // Reset lỗi trước khi kiểm tra
        tilScore.error = null

        // 1. Kiểm tra đã chọn Học kỳ chưa
        if (semesterStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn Học kỳ", Toast.LENGTH_SHORT).show()
            spinnerSemester.requestFocus()
            return false
        }

        // 2. Kiểm tra đã chọn Môn học chưa
        if (subjectStr.isEmpty() || selectedSubject == null) {
            Toast.makeText(this, "Vui lòng chọn Môn học", Toast.LENGTH_SHORT).show()
            spinnerSubject.requestFocus()
            return false
        }

        // 3. Kiểm tra ô điểm không được để trống
        if (scoreStr.isEmpty()) {
            tilScore.error = "Điểm không được để trống"
            edtScore.requestFocus()
            return false
        }

        // 4. Kiểm tra điểm phải là số và trong khoảng 0 - 10
        val score = scoreStr.toDoubleOrNull()
        if (score == null || score < 0 || score > 10) {
            tilScore.error = "Điểm phải nằm trong khoảng từ 0 đến 10"
            edtScore.requestFocus()
            return false
        }

        return true
    }

    private fun saveOrUpdateGrade() {
        val score = edtScore.text.toString().toDouble()

        if (selectedGradeId == -1) {
            // THÊM MỚI
            val grade = Grade(subjectId = selectedSubject!!.id, semester = selectedSemester, score = score)
            db.gradeDao().insert(grade)
            Toast.makeText(this, "Đã thêm điểm thành công", Toast.LENGTH_SHORT).show()
        } else {
            // CẬP NHẬT
            val grade = Grade(id = selectedGradeId, subjectId = selectedSubject!!.id, semester = selectedSemester, score = score)
            db.gradeDao().update(grade)
            Toast.makeText(this, "Đã cập nhật điểm thành công", Toast.LENGTH_SHORT).show()
        }

        resetForm()
        loadGradeHistory()
    }

    private fun deleteGrade() {
        if (selectedGradeId == -1) {
            Toast.makeText(this, "Vui lòng chọn một mục để xóa", Toast.LENGTH_SHORT).show()
            return
        }

        // Hiển thị hộp thoại xác nhận
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa điểm của môn học này không?")
            .setPositiveButton("Có, xóa") { _, _ ->
                // Thực hiện xóa nếu người dùng chọn "Có"
                val grade = Grade(id = selectedGradeId, subjectId = 0, semester = 0, score = 0.0)
                db.gradeDao().delete(grade)

                Toast.makeText(this, "Đã xóa điểm", Toast.LENGTH_SHORT).show()
                resetForm()
                loadGradeHistory()
            }
            .setNegativeButton("Hủy", null) // Không làm gì nếu chọn "Hủy"
            .show()
    }


    private fun fillDataToInput(item: GradeWithSubject) {
        // Tìm ID thực của Grade từ Database
        val allGrades = db.gradeDao().getAll()
        val gradeEntity = allGrades.find { it.semester == item.semester && it.score == item.score }

        if (gradeEntity != null) {
            selectedGradeId = gradeEntity.id
            edtScore.setText(item.score.toString())
            spinnerSemester.setText("Học kỳ ${item.semester}", false)
            selectedSemester = item.semester

            loadSubjectsBySemester(selectedSemester)
            spinnerSubject.setText(item.subjectName, false)
            selectedSubject = listSubject.find { it.subjectName == item.subjectName }

            btnSaveGrade.text = "CẬP NHẬT"
            tilScore.error = null
        }
    }

    private fun loadSubjectsBySemester(semester: Int) {
        listSubject = db.subjectDao().getAll().filter { it.semester == semester }
        val names = listSubject.map { it.subjectName }
        spinnerSubject.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, names))

        spinnerSubject.setOnItemClickListener { _, _, position, _ ->
            selectedSubject = listSubject[position]
        }
    }

    private fun loadGradeHistory() {
        listFullGrades = db.gradeDao().getFullGrades()
        val adapter = GradeAdapter(this, R.layout.item_grade, listFullGrades)
        lvGrades.adapter = adapter
    }

    private fun resetForm() {
        selectedGradeId = -1
        edtScore.text.clear()
        spinnerSubject.text.clear()
        selectedSubject = null
        btnSaveGrade.text = "LƯU ĐIỂM"
        tilScore.error = null
    }
}
