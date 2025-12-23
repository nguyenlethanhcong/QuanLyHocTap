package com.example.baitap

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

/**
 * SubmitWork: Màn hình xử lý nộp bài tập cụ thể.
 * Cho phép người dùng chọn file từ điện thoại và xác nhận nộp bài.
 */
class SubmitWork : AppCompatActivity() {
    private lateinit var db: AppDB
    private var currentAsg: Assignment? = null
    private lateinit var tvFile: TextView
    private lateinit var btnSubmit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_submit_work)

        // 1. Khởi tạo Database và lấy ID bài tập được truyền từ màn hình danh sách
        db = AppDB.get(this)
        val id = intent.getIntExtra("ASG_ID", -1)

        // Truy vấn thông tin bài tập hiện tại dựa trên ID
        currentAsg = db.assignmentDao().getAll().find { it.id == id }

        // 2. Ánh xạ các thành phần giao diện
        tvFile = findViewById(R.id.tvFileName)
        btnSubmit = findViewById(R.id.btnSubmitWork)

        // 3. Hiển thị thông tin bài tập lên Form
        displayInfo()

        /**
         * 4. XỬ LÝ CHỌN FILE (ActivityResultLauncher):
         * Sử dụng API mới của Android để mở trình quản lý tệp tin và nhận kết quả trả về.
         */
        val pickFile = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // Lấy đường dẫn (URI) của file mà người dùng đã chọn
                val uri = result.data?.data

                // Hiển thị tên file lên giao diện (cắt chuỗi để lấy phần cuối của đường dẫn)
                tvFile.text = "Đã chọn: ${uri?.path?.substringAfterLast("/")}"

                // Sau khi chọn file xong mới hiện nút "Nộp bài"
                btnSubmit.visibility = View.VISIBLE
            }
        }

        // Sự kiện khi nhấn nút "Chọn file từ máy"
        findViewById<Button>(R.id.btnChooseFile).setOnClickListener {
            // Tạo Intent để mở trình chọn tệp của hệ thống
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*" // Cho phép chọn mọi loại định dạng file
            }
            pickFile.launch(intent)
        }

        /**
         * 5. SỰ KIỆN NÚT NỘP BÀI:
         * Cập nhật trạng thái 'isSubmitted' và đường dẫn file vào Database.
         */
        btnSubmit.setOnClickListener {
            currentAsg?.let {
                it.isSubmitted = true
                it.filePath = tvFile.text.toString() // Lưu tên/đường dẫn file đã chọn

                // Cập nhật vào bảng assignments qua Room
                db.assignmentDao().update(it)

                Toast.makeText(this, "Nộp bài thành công!", Toast.LENGTH_SHORT).show()
                finish() // Đóng màn hình này để quay về danh sách bài tập
            }
        }
    }

    /**
     * Hàm hiển thị thông tin chi tiết bài tập và kiểm tra trạng thái đã nộp hay chưa
     */
    private fun displayInfo() {
        currentAsg?.let {
            // Đổ dữ liệu vào các TextView
            findViewById<TextView>(R.id.tvSubmitSubName).text = it.subjectName
            findViewById<TextView>(R.id.tvSubmitTitle).text = it.title

            val tvDeadline = findViewById<TextView>(R.id.tvSubmitDeadline)
            tvDeadline.text = "Hạn chót: ${it.deadline}"

            /**
             * 6. KIỂM TRA TRẠNG THÁI:
             * Nếu bài tập này đã được nộp trước đó, ta sẽ khóa các tính năng và hiển thị trạng thái cũ.
             */
            if (it.isSubmitted) {
                findViewById<TextView>(R.id.tvStatus).visibility = View.VISIBLE
                findViewById<Button>(R.id.btnSubmitWork).visibility = View.GONE // Ẩn nút nộp
                findViewById<Button>(R.id.btnChooseFile).isEnabled = false    // Khóa nút chọn file
                findViewById<TextView>(R.id.tvFileName).text = "File: ${it.filePath}"

                // Đổi màu chữ thông báo hạn chót sang màu xanh lá (Đã hoàn thành)
                tvDeadline.setTextColor(android.graphics.Color.parseColor("#27AE60"))
            }
        }
    }
}
