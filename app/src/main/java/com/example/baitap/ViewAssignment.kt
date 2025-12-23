package com.example.baitap

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

/**
 * ViewAssignment: Màn hình dành cho sinh viên để xem danh sách bài tập được giao.
 * Khác với AssignmentActivity (màn hình quản lý), màn hình này tập trung vào việc
 * theo dõi hạn chót và thực hiện nộp bài.
 */
class ViewAssignment : AppCompatActivity() {
    private lateinit var db: AppDB
    private lateinit var lv: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_assignment)

        // --- Cấu hình Toolbar ---
        val toolbar: androidx.appcompat.widget.Toolbar? = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Nút quay lại (Back)
        supportActionBar?.title = "Danh sách bài tập được giao"

        db = AppDB.get(this)
        lv = findViewById(R.id.lvViewAssignments)

        // Tải dữ liệu lần đầu khi mở màn hình
        loadData()

        /**
         * Sự kiện Click vào một bài tập:
         * Mở màn hình SubmitWork (Nộp bài) và truyền ID của bài tập được chọn.
         */
        lv.setOnItemClickListener { _, _, position, _ ->
            val list = db.assignmentDao().getAll()
            val intent = Intent(this, SubmitWork::class.java)
            // Truyền ID để màn hình sau biết cần nộp bài cho môn nào
            intent.putExtra("ASG_ID", list[position].id)
            startActivity(intent)
        }
    }

    /**
     * Xử lý khi nhấn nút Back trên Toolbar
     */
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    /**
     * onResume: Một hàm vòng đời quan trọng.
     * Khi người dùng nộp bài xong ở SubmitWork và quay lại đây,
     * loadData() sẽ được gọi để cập nhật ngay trạng thái "ĐÃ NỘP BÀI".
     */
    override fun onResume() {
        super.onResume()
        loadData()
    }

    /**
     * loadData: Lấy dữ liệu từ DB và sử dụng Anonymous Adapter để tùy biến giao diện dòng.
     */
    private fun loadData() {
        val list = db.assignmentDao().getAll() // Danh sách bài tập sắp xếp theo Deadline

        // Sử dụng ArrayAdapter trực tiếp và ghi đè hàm getView để tùy chỉnh màu sắc
        val adapter = object : ArrayAdapter<Assignment>(this, R.layout.item_assignment, list) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                // 1. Nạp layout cho từng dòng
                val v = convertView ?: layoutInflater.inflate(R.layout.item_assignment, parent, false)
                val item = getItem(position)

                // 2. Ánh xạ các TextView trong item_assignment.xml
                val tvSubject = v.findViewById<TextView>(R.id.tvItAsgSubject)
                val tvTitle = v.findViewById<TextView>(R.id.tvItAsgTitle)
                val tvDeadline = v.findViewById<TextView>(R.id.tvItAsgDeadline)

                // 3. Đổ dữ liệu cơ bản
                tvSubject.text = item?.subjectName
                tvTitle.text = item?.title

                /**
                 * 4. LOGIC HIỂN THỊ TRẠNG THÁI:
                 * - Nếu ĐÃ NỘP: Chữ màu xanh lá, nền xanh nhạt, hiện thông báo thành công.
                 * - Nếu CHƯA NỘP: Hiện ngày hạn chót và để chữ màu đỏ để cảnh báo.
                 */
                if (item?.isSubmitted == true) {
                    tvDeadline.text = "TRẠNG THÁI: ĐÃ NỘP BÀI ✓"
                    tvDeadline.setTextColor(Color.parseColor("#27AE60")) // Màu xanh lá (Safe)
                    v.setBackgroundColor(Color.parseColor("#E8F5E9"))    // Nền xanh cực nhạt
                } else {
                    tvDeadline.text = "Hạn: ${item?.deadline}"
                    tvDeadline.setTextColor(Color.RED)                 // Màu đỏ (Urgent)
                    v.setBackgroundColor(Color.WHITE)                  // Nền trắng mặc định
                }

                return v
            }
        }

        // Gán adapter đã tùy biến vào ListView
        lv.adapter = adapter
    }
}
