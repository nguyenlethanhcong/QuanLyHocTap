package com.example.baitap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GradeReport : AppCompatActivity() {
    private lateinit var db: AppDB
    private lateinit var containerSemesters: LinearLayout // Layout chứa các khối học kỳ

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grade_report)

        // --- Cấu hình Toolbar ---
        val toolbar: androidx.appcompat.widget.Toolbar? = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Nút quay lại
        supportActionBar?.title = "Kết quả học tập"

        db = AppDB.get(this)
        containerSemesters = findViewById(R.id.containerSemesters)

        // 1. Tự động load và phân loại tất cả học kỳ có trong dữ liệu
        loadDynamicSemesters()

        // 2. Tính toán tổng kết tích lũy (GPA tổng) cho toàn bộ chương trình học
        calculateTotalAll()
    }

    /**
     * Hàm tự động tạo giao diện dựa trên số học kỳ có trong Database
     */
    private fun loadDynamicSemesters() {
        containerSemesters.removeAllViews() // Xóa dữ liệu cũ trên giao diện trước khi load mới

        // 1. Lấy toàn bộ điểm kèm thông tin môn học (tín chỉ, tên môn) từ database
        val allGrades = db.gradeDao().getFullGrades()

        // 2. Tìm danh sách các số học kỳ duy nhất và sắp xếp tăng dần (Ví dụ: [1, 2, 3])
        val listSemesters = allGrades.map { it.semester }.distinct().sorted()

        // 3. Với mỗi học kỳ, tạo một khối giao diện (Semester Block) và hiển thị
        for (semester in listSemesters) {
            // Lọc ra danh sách điểm thuộc riêng học kỳ này
            val gradesInSemester = allGrades.filter { it.semester == semester }
            addSemesterBlock(semester, gradesInSemester)
        }
    }

    /**
     * Hàm tạo một khối (Block) hiển thị cho một học kỳ cụ thể
     */
    private fun addSemesterBlock(semester: Int, list: List<GradeWithSubject>) {
        // Nạp file layout dành riêng cho nhóm học kỳ vào code
        val semesterView = LayoutInflater.from(this).inflate(R.layout.layout_semester_group, null)

        val tvHeader = semesterView.findViewById<TextView>(R.id.tvSemesterHeader)
        val lvGrade = semesterView.findViewById<ListView>(R.id.lvGradeSemester)
        val tvCredits = semesterView.findViewById<TextView>(R.id.tvTotalCreditsSemester)
        val tvGpa = semesterView.findViewById<TextView>(R.id.tvGPASemester)

        tvHeader.text = "Học kỳ $semester"

        // Đổ dữ liệu điểm của kỳ này vào ListView thông qua GradeAdapter
        val adapter = GradeAdapter(this, R.layout.item_grade, list)
        lvGrade.adapter = adapter

        // --- Tính toán GPA và Tổng tín chỉ riêng cho học kỳ này ---
        var totalWeightedScore = 0.0 // Tổng điểm nhân hệ số tín chỉ
        var totalCredits = 0         // Tổng số tín chỉ của kỳ
        for (item in list) {
            totalCredits += item.credits
            totalWeightedScore += (item.score * item.credits)
        }

        if (totalCredits > 0) {
            val gpa = totalWeightedScore / totalCredits
            tvGpa.text = "GPA: ${String.format("%.2f", gpa)}"
            tvCredits.text = "Tổng TC: $totalCredits"
        }

        // Thêm khối học kỳ vừa tạo vào container chính trong file XML
        containerSemesters.addView(semesterView)
    }

    /**
     * Hàm tính điểm trung bình tích lũy (GPA Tổng) cho toàn bộ quá trình học
     */
    private fun calculateTotalAll() {
        val tvGpaAll = findViewById<TextView>(R.id.tvGPAAll)
        val tvTotalCreditsAll = findViewById<TextView>(R.id.tvTotalCreditsAll)

        // Lấy tất cả điểm của mọi môn, mọi kỳ
        val allGrades = db.gradeDao().getFullGrades()

        if (allGrades.isNotEmpty()) {
            var totalWeightedScore = 0.0
            var totalCredits = 0
            for (item in allGrades) {
                totalCredits += item.credits
                totalWeightedScore += (item.score * item.credits)
            }
            // Công thức GPA = (Điểm_1 * TC_1 + Điểm_2 * TC_2 + ...) / Tổng_TC
            val gpaAll = totalWeightedScore / totalCredits

            tvGpaAll.text = "GPA Tổng: ${String.format("%.2f", gpaAll)}"
            tvTotalCreditsAll.text = "Tổng TC: $totalCredits"
        }
    }

    /**
     * Xử lý sự kiện khi nhấn nút mũi tên quay lại trên Toolbar
     */
    override fun onSupportNavigateUp(): Boolean {
        finish() // Đóng màn hình hiện tại để quay về màn hình trước đó
        return true
    }
}
