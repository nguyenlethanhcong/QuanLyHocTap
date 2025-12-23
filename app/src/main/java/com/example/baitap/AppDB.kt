package com.example.baitap

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Lớp AppDB: Quản lý Database Room chính của ứng dụng.
 * @entities: Khai báo tất cả các bảng (Table) có trong Database.
 * @version: Số phiên bản của Database. Cần tăng số này mỗi khi thay đổi cấu trúc bảng.
 */
@Database(
    entities = [
        User::class,         // Bảng thông tin người dùng
        Subject::class,      // Bảng thông tin môn học
        Grade::class,        // Bảng lưu điểm số
        Timetable::class,    // Bảng lưu thời khóa biểu
        Assignment::class    // Bảng lưu bài tập/giao bài
    ],
    version = 8 // Phiên bản hiện tại là 8
)
abstract class AppDB: RoomDatabase() {

    // --- Khai báo các hàm để truy cập vào các Data Access Object (DAO) ---
    // Mỗi DAO chứa các câu lệnh SQL (Insert, Update, Delete, Query) cho bảng tương ứng
    abstract fun dao(): UserDao
    abstract fun subjectDao(): SubjectDao
    abstract fun gradeDao(): GradeDao
    abstract fun timetableDao(): TimetableDao
    abstract fun assignmentDao(): AssignmentDao

    companion object {
        /**
         * Hàm get: Khởi tạo và trả về đối tượng Database (Singleton Pattern)
         * Đảm bảo chỉ có một instance duy nhất của Database được chạy trong ứng dụng.
         */
        fun get(context: Context) =
            Room.databaseBuilder(context, AppDB::class.java, "usdb.db")
                // Cho phép thực hiện truy vấn trên Main Thread (Chỉ nên dùng cho App nhỏ/học tập)
                .allowMainThreadQueries()

                /**
                 * fallbackToDestructiveMigration:
                 * Khi bạn tăng 'version' lên, Room sẽ xóa sạch dữ liệu cũ và tạo lại bảng mới.
                 * Rất hữu ích trong quá trình phát triển (Dev) để tránh lỗi không khớp schema.
                 */
                .fallbackToDestructiveMigration()
                .build()
    }
}
