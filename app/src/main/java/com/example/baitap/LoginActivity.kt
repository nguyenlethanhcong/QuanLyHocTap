package com.example.baitap

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {
    // --- Khai báo các thành phần giao diện ---
    private lateinit var tilEmail: TextInputLayout
    private lateinit var edtEmail: EditText
    private lateinit var tilPassword: TextInputLayout
    private lateinit var edtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView

    // --- Đối tượng kết nối Database Room ---
    private lateinit var dbUser: AppDB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Kích hoạt chế độ hiển thị tràn viền (Edge-to-Edge)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        setControl() // Ánh xạ View
        setEvent()   // Thiết lập sự kiện
    }

    /**
     * Ánh xạ các View từ file layout XML
     */
    private fun setControl() {
        tilEmail = findViewById(R.id.tilEmail)
        edtEmail = findViewById(R.id.edtEmail)
        tilPassword = findViewById(R.id.tilPassword)
        edtPassword = findViewById(R.id.edtPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)
    }

    /**
     * Cài đặt các sự kiện Click và khởi tạo Database
     */
    private fun setEvent() {
        // Khởi tạo instance của Database
        dbUser = AppDB.get(this)

        // Sự kiện khi nhấn nút Đăng nhập
        btnLogin.setOnClickListener {
            if (checkInput()) { // Nếu thông tin nhập vào hợp lệ về định dạng
                checkLogin()    // Thực hiện kiểm tra tài khoản trong DB
            }
        }

        // Sự kiện khi nhấn vào dòng "Đăng ký ngay"
        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish() // Kết thúc LoginActivity để người dùng không quay lại bằng nút Back
        }
    }

    /**
     * Kiểm tra tính hợp lệ của dữ liệu đầu vào (Email, Mật khẩu không trống, đúng định dạng)
     */
    private fun checkInput(): Boolean {
        val email = edtEmail.text.toString().trim()
        val password = edtPassword.text.toString().trim()

        clearError() // Xóa các thông báo lỗi cũ nếu có

        // 1. Kiểm tra định dạng Email
        if (email.isEmpty()) {
            tilEmail.error = "Vui lòng nhập email"
            return false
        }
        // Sử dụng Patterns có sẵn của Android để kiểm tra cấu trúc email (ví dụ: @gmail.com)
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Email không hợp lệ"
            return false
        }

        // 2. Kiểm tra Mật khẩu trống
        if (password.isEmpty()) {
            tilPassword.error = "Vui lòng nhập mật khẩu"
            return false
        }

        return true
    }

    /**
     * Thực hiện truy vấn Database để xác thực tài khoản
     */
    private fun checkLogin() {
        val email = edtEmail.text.toString().trim()
        val password = edtPassword.text.toString()

        // Sử dụng UserDao để tìm User dựa trên Email cung cấp
        val user = dbUser.dao().findByEmail(email)

        // 1. Nếu không tìm thấy Email trong hệ thống
        if (user == null) {
            tilEmail.error = "Email chưa được đăng ký"
            return
        }

        // 2. Nếu tìm thấy Email nhưng mật khẩu không khớp
        if (user.password != password) {
            tilPassword.error = "Mật khẩu không đúng"
            return
        }

        // --- ĐĂNG NHẬP THÀNH CÔNG ---
        Toast.makeText(this, "Chào ${user.username}!", Toast.LENGTH_LONG).show()

        // Chuyển hướng người dùng sang màn hình chính (MainScreen)
        startActivity(Intent(this, MainScreen::class.java))
        finish() // Hủy màn hình Login để không thể nhấn Back quay lại đây
    }

    /**
     * Tự động xóa thông báo lỗi khi người dùng nhấn vào ô nhập liệu để bắt đầu sửa lại
     */
    private fun clearError() {
        listOf(
            edtEmail to tilEmail,
            edtPassword to tilPassword
        ).forEach { (editText, textInputLayout) ->
            editText.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    textInputLayout.error = null // Ẩn thông báo lỗi khi ô nhập được tập trung (focus)
                }
            }
        }
    }
}
