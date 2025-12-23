package com.example.baitap

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView

/**
 * MainScreen: Màn hình chính của ứng dụng sau khi đăng nhập thành công.
 * Chứa Navigation Drawer (Menu vuốt) và các nút truy cập nhanh.
 */
class MainScreen : AppCompatActivity() {
    // --- Khai báo các thành phần giao diện (UI Components) ---
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toggle: ActionBarDrawerToggle

    // Nút bấm trên màn hình chính
    private lateinit var btnViewSubjects: Button
    private lateinit var btnViewGrades: Button
    private lateinit var btnTimeTables: Button
    private lateinit var btnViewAssignments: Button

    // Database
    private lateinit var db: AppDB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_screen)

        // 1. Khởi tạo Database
        db = AppDB.get(this)

        // 2. Ánh xạ các View (Phải gọi trước loadUserInfo để tránh lỗi Null)
        setControl()

        // 3. Hiển thị thông tin người dùng lên Header của Menu
        loadUserInfo()

        // 4. Thiết lập các sự kiện tương tác
        setEvent()
    }

    /**
     * Hàm ánh xạ các View từ XML vào biến code Kotlin
     */
    private fun setControl() {
        // Toolbar dùng để hỗ trợ nút mở Menu (Toggle)
        val toolbar: androidx.appcompat.widget.Toolbar? = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)

        // Ánh xạ các nút bấm chức năng nhanh
        btnViewSubjects = findViewById(R.id.btnViewSubjects)
        btnViewGrades = findViewById(R.id.btnViewGrades)
        btnTimeTables = findViewById(R.id.btnViewTimeTables)
        btnViewAssignments = findViewById(R.id.btnViewAssignments)

        // Khởi tạo Toggle (Nút 3 gạch ngang) để mở/đóng Drawer Menu
        toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState() // Đồng bộ trạng thái của nút với Drawer
    }

    /**
     * Hàm thiết lập các sự kiện Click cho nút và Menu
     */
    private fun setEvent() {
        // --- Xử lý các nút bấm chuyển màn hình nhanh ---
        btnViewSubjects.setOnClickListener {
            startActivity(Intent(this, SubjectList::class.java))
        }
        btnViewGrades.setOnClickListener {
            startActivity(Intent(this, GradeReport::class.java))
        }
        btnTimeTables.setOnClickListener {
            startActivity(Intent(this, ViewTimeTable::class.java))
        }
        btnViewAssignments.setOnClickListener {
            startActivity(Intent(this, ViewAssignment::class.java))
        }

        // --- Xử lý sự kiện khi chọn các mục trong Menu vuốt (Drawer) ---
        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.mn_TrangChu -> {
                    Toast.makeText(this, "Bạn đang ở Trang Chủ", Toast.LENGTH_SHORT).show()
                }
                R.id.mn_QLMH -> {
                    startActivity(Intent(this, SubjectManagement::class.java))
                }
                R.id.mn_QLDiem -> {
                    startActivity(Intent(this, AddGrade::class.java))
                }
                R.id.mn_QLThoiKhoaBieu -> {
                    startActivity(Intent(this, TimeTableActivity::class.java))
                }
                R.id.mn_GiaoBai -> {
                    startActivity(Intent(this, AssignmentActivity::class.java))
                }
                R.id.mn_ThongKe -> {
                    startActivity(Intent(this, MainActivity2::class.java))
                }
                R.id.mn_Thoat -> {
                    finish() // Thoát ứng dụng (Đóng Activity)
                }
            }
            // Đóng Menu sau khi đã chọn xong một mục
            drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    /**
     * Lấy dữ liệu người dùng từ Database và hiển thị lên Header của Navigation Drawer
     */
    private fun loadUserInfo() {
        try {
            // 1. Truy cập vào Header View của NavigationView (Vị trí 0)
            val headerView = navigationView.getHeaderView(0)
            val tvUsername = headerView.findViewById<TextView>(R.id.tvNavUsername)
            val tvEmail = headerView.findViewById<TextView>(R.id.tvNavEmail)

            // 2. Lấy danh sách user từ bảng User trong Database
            val userList = db.dao().getAll()

            // 3. Nếu có dữ liệu, hiển thị thông tin của user đầu tiên (Người dùng hiện tại)
            if (userList.isNotEmpty()) {
                val currentUser = userList[0]
                tvUsername.text = currentUser.username
                tvEmail.text = currentUser.email
            }
        } catch (e: Exception) {
            // Log lỗi nếu ID TextView trong nav_header không khớp hoặc gặp lỗi DB
            e.printStackTrace()
        }
    }
}
