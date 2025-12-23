package com.example.baitap

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Bảng User: Lưu trữ thông tin tài khoản người dùng để đăng nhập
 */
@Entity
data class User(
    @PrimaryKey(autoGenerate = true) var id: Int = 0, // ID tự động tăng
    var username: String, // Tên hiển thị của người dùng
    var email: String,    // Email dùng để đăng nhập
    var phone: String,    // Số điện thoại liên lạc
    var password: String  // Mật khẩu đã mã hóa hoặc nguyên bản
)

/**
 * Bảng Subject: Lưu trữ danh mục các môn học trong chương trình đào tạo
 */
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectCode: String,    // Mã số môn học (ví dụ: PRO101)
    val subjectName: String,    // Tên đầy đủ của môn học
    val credits: Int,           // Số tín chỉ (dùng để tính điểm GPA hệ 4)
    val semester: Int           // Môn học này thuộc học kỳ mấy
) {
    // Hàm toString giúp hiển thị thông tin môn học nhanh chóng trên Spinner hoặc ListView
    override fun toString(): String {
        return "$subjectCode - $subjectName ($credits TC)"
    }
}

/**
 * Bảng Grade: Lưu trữ điểm số của sinh viên
 * Bảng này có mối quan hệ (Foreign Key logic) với bảng Subject qua trường subjectId
 */
@Entity(tableName = "grades")
data class Grade(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int,    // ID liên kết với bảng Subject
    val semester: Int,     // Học kỳ thực tế mà sinh viên học môn này
    val score: Double      // Điểm số hệ 10
)

/**
 * Bảng Timetable: Lưu trữ lịch học hàng tuần
 */
@Entity(tableName = "timetable")
data class Timetable(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String,  // Thứ trong tuần (Thứ 2, Thứ 3...)
    val subjectName: String, // Tên môn học hiển thị trên lịch
    val lessonTime: String   // Thời gian tiết học (Ví dụ: Tiết 1-3)
)

/**
 * Bảng Assignment: Lưu trữ thông tin bài tập về nhà và trạng thái nộp bài
 */
@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String, // Tên môn học có bài tập
    val title: String,       // Tiêu đề/Tên bài tập
    val deadline: String,    // Thời hạn nộp (Định dạng: dd/MM/yyyy HH:mm)
    val note: String,        // Ghi chú thêm cho bài tập
    var isCompleted: Boolean = false, // Trạng thái đã làm xong hay chưa
    var filePath: String? = null,     // Đường dẫn (URI) đến file bài làm trong máy
    var isSubmitted: Boolean = false  // Trạng thái đã nhấn nút "Nộp bài" hay chưa
)
