package com.example.baitap

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class AssignmentActivity : AppCompatActivity() {
    private lateinit var db: AppDB
    private var selectedAsg: Assignment? = null // Lưu bài tập đang được chọn từ danh sách

    // --- Khai báo các View ---
    private lateinit var spnSubject: Spinner
    private lateinit var edtTitle: EditText
    private lateinit var edtDeadline: EditText
    private lateinit var lvAsg: ListView
    private lateinit var btnAdd: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var btnExit: Button
    private lateinit var dsTenMon: List<String> // Danh sách tên môn học để đưa vào Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assignment)

        db = AppDB.get(this)
        setControl()
        setEvent()
        loadData()
    }

    /**
     * Ánh xạ View và đổ danh sách môn học vào Spinner
     */
    private fun setControl() {
        spnSubject = findViewById(R.id.spnAsgSubject)
        edtTitle = findViewById(R.id.edtAsgTitle)
        edtDeadline = findViewById(R.id.edtAsgDeadline)
        lvAsg = findViewById(R.id.lvAssignments)
        btnAdd = findViewById(R.id.btnAddAsg)
        btnUpdate = findViewById(R.id.btnUpdateAsg)
        btnDelete = findViewById(R.id.btnDeleteAsg)
        btnExit = findViewById(R.id.btnExitAsg)

        // Lấy danh sách tên môn học hiện có trong DB để làm bài tập
        dsTenMon = db.subjectDao().getAll().map { it.subjectName }
        spnSubject.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dsTenMon)
    }

    private fun setEvent() {
        // Mở hộp thoại chọn Ngày & Giờ cho Deadline
        findViewById<Button>(R.id.btnPickDateTime).setOnClickListener { pickDateTime() }

        // Sự kiện khi nhấn vào một bài tập trong ListView
        lvAsg.setOnItemClickListener { _, _, i, _ ->
            val list = db.assignmentDao().getAll()
            selectedAsg = list[i]
            selectedAsg?.let {
                edtTitle.setText(it.title)
                edtDeadline.setText(it.deadline)
                val pos = dsTenMon.indexOf(it.subjectName)
                if (pos >= 0) spnSubject.setSelection(pos)
            }
        }

        // --- Nút Thêm mới bài tập ---
        btnAdd.setOnClickListener {
            if (edtTitle.text.isEmpty() || edtDeadline.text.isEmpty()) {
                Toast.makeText(this, "Hãy nhập đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val asg = Assignment(
                subjectName = spnSubject.selectedItem.toString(),
                title = edtTitle.text.toString(),
                deadline = edtDeadline.text.toString(),
                note = ""
            )
            db.assignmentDao().insert(asg)
            refreshUI()
        }

        // --- Nút Cập nhật bài tập ---
        btnUpdate.setOnClickListener {
            selectedAsg?.let {
                val updated = it.copy(
                    subjectName = spnSubject.selectedItem.toString(),
                    title = edtTitle.text.toString(),
                    deadline = edtDeadline.text.toString()
                )
                db.assignmentDao().update(updated)
                refreshUI()
            }
        }

        // --- Nút Xóa kèm hộp thoại xác nhận ---
        btnDelete.setOnClickListener {
            selectedAsg?.let { assignment ->
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc chắn muốn xóa bài tập [${assignment.title}] không?")
                    .setPositiveButton("Có, xóa") { _, _ ->
                        db.assignmentDao().delete(assignment)
                        Toast.makeText(this, "Đã xóa bài tập", Toast.LENGTH_SHORT).show()
                        refreshUI()
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            } ?: Toast.makeText(this, "Vui lòng chọn một bài tập để xóa", Toast.LENGTH_SHORT).show()
        }

        btnExit.setOnClickListener { finish() }
    }

    /**
     * Tải dữ liệu và hiển thị lên ListView kèm xử lý màu sắc theo Deadline
     */
    private fun loadData() {
        val list = db.assignmentDao().getAll()

        val adapter = object : ArrayAdapter<Assignment>(this, R.layout.item_assignment, list) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = convertView ?: layoutInflater.inflate(R.layout.item_assignment, parent, false)
                val item = getItem(position)

                val tvSubject = v.findViewById<TextView>(R.id.tvItAsgSubject)
                val tvTitle = v.findViewById<TextView>(R.id.tvItAsgTitle)
                val tvDeadline = v.findViewById<TextView>(R.id.tvItAsgDeadline)

                tvSubject.text = item?.subjectName
                tvTitle.text = item?.title

                // --- 1. KIỂM TRA TRẠNG THÁI ĐÃ NỘP BÀI (ƯU TIÊN) ---
                if (item?.isSubmitted == true) {
                    v.setBackgroundResource(R.drawable.bg_item_safe) // Nền xanh an toàn
                    tvDeadline.setTextColor(android.graphics.Color.parseColor("#27AE60"))
                    tvDeadline.text = "TRẠNG THÁI: ĐÃ NỘP BÀI ✓"

                    // Nếu đã nộp, click vào dòng đó để mở file bài làm
                    v.setOnClickListener { openFile(item.filePath) }
                }
                // --- 2. NẾU CHƯA NỘP: XỬ LÝ MÀU THEO THỜI GIAN CÒN LẠI ---
                else {
                    try {
                        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                        val deadlineDate = sdf.parse(item?.deadline ?: "")
                        val now = Date()

                        if (deadlineDate != null) {
                            val diff = deadlineDate.time - now.time
                            val diffInHours = diff / (1000 * 60 * 60)

                            when {
                                diff < 0 -> { // Đã quá hạn -> Đỏ rực
                                    v.setBackgroundResource(R.drawable.bg_item_urgent)
                                    tvDeadline.setTextColor(android.graphics.Color.RED)
                                    tvDeadline.text = "QUÁ HẠN !!!"
                                }
                                diffInHours <= 24 -> { // Gấp (Dưới 24h) -> Đỏ
                                    v.setBackgroundResource(R.drawable.bg_item_urgent)
                                    tvDeadline.setTextColor(android.graphics.Color.RED)
                                    tvDeadline.text = "GẤP: ${item?.deadline}"
                                }
                                diffInHours <= 72 -> { // Cảnh báo (Dưới 3 ngày) -> Vàng/Cam
                                    v.setBackgroundResource(R.drawable.bg_item_warning)
                                    tvDeadline.setTextColor(android.graphics.Color.parseColor("#F39C12"))
                                    tvDeadline.text = "Hạn: ${item?.deadline}"
                                }
                                else -> { // Còn lâu -> Xanh
                                    v.setBackgroundResource(R.drawable.bg_item_safe)
                                    tvDeadline.setTextColor(android.graphics.Color.parseColor("#27AE60"))
                                    tvDeadline.text = "Hạn: ${item?.deadline}"
                                }
                            }
                        }
                    } catch (e: Exception) {
                        v.setBackgroundResource(android.R.color.white)
                        tvDeadline.text = "Hạn: ${item?.deadline}"
                    }

                    // Nếu chưa nộp, click vào để đổ dữ liệu lên Form sửa/xóa
                    v.setOnClickListener {
                        selectedAsg = item
                        edtTitle.setText(item?.title)
                        edtDeadline.setText(item?.deadline)
                        val pos = dsTenMon.indexOf(item?.subjectName)
                        if (pos >= 0) spnSubject.setSelection(pos)
                    }
                }
                return v
            }
        }
        lvAsg.adapter = adapter
    }

    /**
     * Mở file đính kèm (dành cho bài tập đã nộp)
     */
    private fun openFile(path: String?) {
        if (path.isNullOrEmpty()) {
            Toast.makeText(this, "Không có file đính kèm", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val uri = android.net.Uri.parse(path)
            val intent = Intent(Intent.ACTION_VIEW)

            // Xác định loại file để hệ thống đề xuất ứng dụng mở phù hợp
            val mimeType = if (path.lowercase().endsWith(".docx")) {
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            } else if (path.lowercase().endsWith(".doc")) {
                "application/msword"
            } else {
                "*/*"
            }

            intent.setDataAndType(uri, mimeType)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Máy chưa cài ứng dụng đọc file Word", Toast.LENGTH_LONG).show()
        }
    }

    private fun refreshUI() {
        loadData()
        edtTitle.text.clear()
        edtDeadline.text.clear()
        selectedAsg = null
    }

    /**
     * Hộp thoại chọn Ngày và Giờ (Date & Time Picker)
     */
    private fun pickDateTime() {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            TimePickerDialog(this, { _, h, min ->
                edtDeadline.setText(String.format("%02d/%02d/%d %02d:%02d", d, m + 1, y, h, min))
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }
}
