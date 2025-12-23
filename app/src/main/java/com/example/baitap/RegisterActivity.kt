package com.example.baitap

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : AppCompatActivity() {
    // --- Khai báo các thành phần giao diện (UI) ---
    private lateinit var tilFullName: TextInputLayout
    private lateinit var edtFullName: EditText
    private lateinit var tilEmail: TextInputLayout
    private lateinit var edtEmail: EditText
    private lateinit var tilPhone: TextInputLayout
    private lateinit var edtPhone: EditText
    private lateinit var tilPassword: TextInputLayout
    private lateinit var edtPassword: EditText
    private lateinit var tilConfirmPassword: TextInputLayout
    private lateinit var edtConfirmPassword: EditText
    private lateinit var btnRegister: MaterialButton
    private lateinit var tvLogin: TextView
    private lateinit var listViewUS: ListView // Dùng để hiển thị danh sách user (thường dùng khi dev/test)

    // --- Khai báo Room Database ---
    private lateinit var dbUser: AppDB
    lateinit var dsUser: MutableList<User>
    var select_id = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Kích hoạt giao diện tràn viền
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        setControl() // Ánh xạ View
        setEvent()   // Thiết lập sự kiện
    }

    /**
     * Ánh xạ các thành phần từ layout XML vào mã nguồn Kotlin
     */
    private fun setControl() {
        tilFullName = findViewById(R.id.tilFullName)
        edtFullName = findViewById(R.id.edtFullName)
        tilEmail = findViewById(R.id.tilEmail)
        edtEmail = findViewById(R.id.edtEmail)
        tilPhone = findViewById(R.id.tilPhone)
        edtPhone = findViewById(R.id.edtPhone)
        tilPassword = findViewById(R.id.tilPassword)
        edtPassword = findViewById(R.id.edtPassword)
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword)
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)
        tvLogin = findViewById(R.id.tvLogin)
        listViewUS = findViewById(R.id.listViewUS)
    }

    /**
     * Thiết lập các sự kiện tương tác cho màn hình
     */
    private fun setEvent() {
        dbUser = AppDB.get(this) // Khởi tạo Database
        layDL() // Tải danh sách user hiện có lên ListView

        // Xử lý sự kiện nhấn nút ĐĂNG KÝ
        btnRegister.setOnClickListener {
            checkRegister()
        }

        // Xử lý sự kiện nhấn vào text "Đã có tài khoản? Đăng nhập"
        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish() // Đóng màn hình đăng ký để giải phóng bộ nhớ
        }
    }

    /**
     * Kiểm tra và thực hiện đăng ký tài khoản
     */
    private fun checkRegister() {
        // Lấy giá trị từ các ô nhập liệu
        val username = edtFullName.text.toString().trim()
        val email = edtEmail.text.toString().trim()
        val phone = edtPhone.text.toString().trim()
        val password = edtPassword.text.toString()
        val confirmPassword = edtConfirmPassword.text.toString()

        // Xóa các thông báo lỗi cũ
        clearErrors()

        // 1. Kiểm tra Họ tên không được trống
        if (username.isEmpty()) {
            tilFullName.error = "Vui lòng nhập họ tên"
            return
        }

        // 2. Kiểm tra định dạng Email hợp lệ
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = "Email không hợp lệ"
            return
        }

        // 3. Kiểm tra Số điện thoại: Phải là 10 số và bắt đầu bằng số 0
        if (phone.length != 10 || !phone.matches(Regex("^0[0-9]{9}\$"))) {
            tilPhone.error = "SĐT phải 10 số, bắt đầu bằng 0"
            return
        }

        // 4. Kiểm tra độ dài Mật khẩu (tối thiểu 6 ký tự)
        if (password.length < 6) {
            tilPassword.error = "Mật khẩu ≥ 6 ký tự"
            return
        }

        // 5. Kiểm tra Mật khẩu nhập lại phải khớp
        if (password != confirmPassword) {
            tilConfirmPassword.error = "Mật khẩu không khớp"
            return
        }

        // 6. KIỂM TRA TRÙNG EMAIL: Truy vấn database xem email này đã tồn tại chưa
        if (dbUser.dao().findByEmail(email) != null) {
            tilEmail.error = "Email đã tồn tại"
            return
        }

        // --- NẾU TẤT CẢ HỢP LỆ: THỰC HIỆN LƯU VÀO DATABASE ---
        val newUser = User(
            username = username,
            email = email,
            phone = phone,
            password = password
        )
        dbUser.dao().insert(newUser)

        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()

        // Cập nhật lại danh sách hiển thị trên ListView ngay lập tức
        layDL()

        // Chuyển sang màn hình Đăng nhập sau khi đăng ký xong
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    /**
     * Tự động xóa thông báo lỗi khi người dùng bắt đầu nhấn vào ô nhập liệu
     */
    private fun clearErrors() {
        listOf(
            edtFullName to tilFullName,
            edtEmail to tilEmail,
            edtPhone to tilPhone,
            edtPassword to tilPassword,
            edtConfirmPassword to tilConfirmPassword
        ).forEach { (editText, textInputLayout) ->
            editText.setOnFocusChangeListener { _, hasFocus ->
                if (hasFocus) {
                    textInputLayout.error = null
                }
            }
        }
    }

    /**
     * Hàm lấy toàn bộ danh sách User từ Room và đổ vào ListView
     */
    private fun layDL() {
        dsUser = dbUser.dao().getAll().toMutableList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, dsUser)
        listViewUS.adapter = adapter
        select_id = -1
    }
}
