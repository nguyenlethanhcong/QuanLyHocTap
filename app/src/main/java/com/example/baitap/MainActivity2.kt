package com.example.baitap

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate

class MainActivity2 : AppCompatActivity() {
    private lateinit var db: AppDB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        // Khởi tạo kết nối Database
        db = AppDB.get(this)

        // Gọi các hàm thiết lập biểu đồ
        setupBarChart()
        setupPieChart()
    }

    /**
     * Thiết lập biểu đồ cột (BarChart) hiển thị GPA theo từng học kỳ
     */
    private fun setupBarChart() {
        val barChart = findViewById<BarChart>(R.id.barChartGPA)

        // 1. Lấy toàn bộ dữ liệu điểm từ Database
        val allGrades = db.gradeDao().getFullGrades()

        // 2. Logic tính toán GPA trung bình cho mỗi học kỳ
        // - groupBy: Nhóm các môn học theo số học kỳ (kỳ 1, kỳ 2...)
        // - mapValues: Tính trung bình có trọng số (Điểm * Tín chỉ) / Tổng tín chỉ cho từng nhóm
        val semesterGpa = allGrades.groupBy { it.semester }
            .mapValues { entry ->
                val totalWeightedScore = entry.value.sumOf { it.score * it.credits }
                val totalCredits = entry.value.sumOf { it.credits }
                if (totalCredits > 0) totalWeightedScore / totalCredits else 0.0
            }

        // 3. Tạo danh sách các cột (Entries) cho biểu đồ
        val entries = ArrayList<BarEntry>()
        // Sắp xếp theo thứ tự học kỳ tăng dần trước khi đưa vào biểu đồ
        semesterGpa.toSortedMap().forEach { (semester, gpa) ->
            entries.add(BarEntry(semester.toFloat(), gpa.toFloat()))
        }

        // 4. Cấu hình giao diện cho tập dữ liệu (DataSet)
        val dataSet = BarDataSet(entries, "Điểm GPA trung bình")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList() // Sử dụng bộ màu có sẵn
        dataSet.valueTextSize = 12f // Kích thước chữ hiển thị trên đầu mỗi cột
        dataSet.valueTextColor = Color.BLACK

        // 5. Đổ dữ liệu vào biểu đồ và tùy chỉnh hiển thị
        val data = BarData(dataSet)
        barChart.data = data
        barChart.description.isEnabled = false // Ẩn dòng mô tả nhỏ ở góc dưới
        barChart.animateY(1000)                // Hiệu ứng cột mọc từ dưới lên trong 1 giây
        barChart.invalidate()                  // Làm mới biểu đồ
    }

    /**
     * Thiết lập biểu đồ tròn (PieChart) hiển thị tỷ lệ hoàn thành bài tập
     */
    private fun setupPieChart() {
        val pieChart = findViewById<PieChart>(R.id.pieChartAssignment)

        // 1. Lấy toàn bộ danh sách bài tập từ Database
        val allAsg = db.assignmentDao().getAll()

        // 2. Thống kê số lượng bài đã nộp và chưa nộp
        val countSubmitted = allAsg.count { it.isSubmitted }.toFloat()
        val countNotSubmitted = allAsg.size.toFloat() - countSubmitted

        // 3. Tạo dữ liệu cho các miếng của hình tròn
        val entries = ArrayList<PieEntry>()
        if (allAsg.isNotEmpty()) {
            entries.add(PieEntry(countSubmitted, "Đã nộp"))
            entries.add(PieEntry(countNotSubmitted, "Chưa nộp"))
        } else {
            // Nếu chưa có bài tập nào, hiển thị một miếng mặc định
            entries.add(PieEntry(1f, "Chưa có dữ liệu"))
        }

        // 4. Cấu hình màu sắc và kích thước chữ cho biểu đồ tròn
        val dataSet = PieDataSet(entries, "")
        // Màu xanh cho "Đã nộp", màu đỏ cho "Chưa nộp"
        dataSet.colors = listOf(Color.parseColor("#27AE60"), Color.parseColor("#E74C3C"))
        dataSet.valueTextSize = 14f
        dataSet.valueTextColor = Color.WHITE

        // 5. Cấu hình hiển thị tổng quát cho PieChart
        val data = PieData(dataSet)
        pieChart.data = data
        pieChart.description.isEnabled = false
        pieChart.centerText = "Tình trạng\nBài tập" // Chữ hiển thị ở giữa vòng tròn
        pieChart.setCenterTextSize(16f)
        pieChart.holeRadius = 40f        // Độ rộng lỗ hổng ở giữa (tạo hình bánh Donut)
        pieChart.animateXY(1000, 1000)   // Hiệu ứng xoay và nở ra
        pieChart.invalidate()
    }
}
