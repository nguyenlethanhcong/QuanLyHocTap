package com.example.baitap

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/**
 * UserDao: Quản lý các thao tác với bảng Người dùng (User)
 */
@Dao
interface UserDao {
    @Insert
    fun insert(us: User) // Thêm một người dùng mới (đăng ký)

    @Update
    fun update(us: User) // Cập nhật thông tin người dùng

    @Query("SELECT * FROM User")
    fun getAll(): List<User> // Lấy toàn bộ danh sách người dùng

    // Tìm kiếm người dùng qua email (Dùng cho chức năng Đăng nhập)
    @Query("SELECT * FROM User WHERE email = :email LIMIT 1")
    fun findByEmail(email: String): User?
}

/**
 * SubjectDao: Quản lý các thao tác với bảng Môn học (Subject)
 */
@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects")
    fun getAll(): List<Subject> // Lấy danh sách tất cả các môn học hiện có

    @Insert
    fun insert(subject: Subject) // Thêm môn học mới

    @Update
    fun update(subject: Subject) // Sửa thông tin môn học (tên, tín chỉ, học kỳ)

    @Delete
    fun delete(subject: Subject) // Xóa môn học
}

/**
 * GradeDao: Quản lý các thao tác với bảng Điểm số (Grade)
 */
@Dao
interface GradeDao {
    @Insert
    fun insert(grade: Grade) // Lưu điểm mới

    @Update
    fun update(grade: Grade) // Cập nhật điểm đã có

    @Delete
    fun delete(grade: Grade) // Xóa bản ghi điểm

    @Query("SELECT * FROM grades")
    fun getAll(): List<Grade> // Lấy danh sách điểm gốc (chỉ có ID môn học)

    /**
     * getFullGrades: Truy vấn nâng cao kết hợp (Join) 2 bảng.
     * Dùng để lấy tên môn học và số tín chỉ từ bảng 'subjects' dựa trên subjectId trong bảng 'grades'.
     * Kết quả trả về là một danh sách các Object 'GradeWithSubject' để hiển thị lên bảng điểm.
     */
    @Query("""
        SELECT subjects.subjectName, subjects.credits, grades.score, grades.semester 
        FROM grades 
        INNER JOIN subjects ON grades.subjectId = subjects.id
    """)
    fun getFullGrades(): List<GradeWithSubject>
}

/**
 * GradeWithSubject: Class phụ trợ (POJO) để hứng dữ liệu từ câu lệnh INNER JOIN.
 * Nó không phải là một bảng trong DB mà chỉ dùng để hiển thị thông tin gộp.
 */
data class GradeWithSubject(
    val subjectName: String, // Tên môn lấy từ bảng subjects
    val credits: Int,       // Số tín chỉ lấy từ bảng subjects
    val score: Double,      // Điểm lấy từ bảng grades
    val semester: Int       // Học kỳ lấy từ bảng grades
)

/**
 * TimetableDao: Quản lý lịch học/thời khóa biểu
 */
@Dao
interface TimetableDao {
    @Insert
    fun insert(item: Timetable)

    @Update
    fun update(item: Timetable)

    @Delete
    fun delete(item: Timetable)

    // Lấy toàn bộ thời khóa biểu và sắp xếp theo thứ tự thứ trong tuần (Thứ 2 -> CN)
    @Query("SELECT * FROM timetable ORDER BY dayOfWeek ASC")
    fun getAll(): List<Timetable>
}

/**
 * AssignmentDao: Quản lý các bài tập được giao (Assignment)
 */
@Dao
interface AssignmentDao {
    // Lấy danh sách bài tập và sắp xếp theo thời hạn (Deadline) sớm nhất lên đầu
    @Query("SELECT * FROM assignments ORDER BY deadline ASC")
    fun getAll(): List<Assignment>

    @Insert
    fun insert(assignment: Assignment)

    @Update
    fun update(assignment: Assignment)

    @Delete
    fun delete(assignment: Assignment)
}
