package com.example.baitap

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

/**
 * GradeAdapter: Bộ tùy chỉnh dữ liệu để hiển thị danh sách điểm kèm tên môn học lên ListView.
 *
 * @param context: Môi trường thực thi (thường là Activity gọi Adapter này).
 * @param resource: ID của file layout thiết kế cho từng dòng (Ví dụ: R.layout.item_grade).
 * @param items: Danh sách dữ liệu kiểu GradeWithSubject (chứa gộp thông tin môn học và điểm số).
 */
class GradeAdapter(context: Context, private val resource: Int, private val items: List<GradeWithSubject>) :
    ArrayAdapter<GradeWithSubject>(context, resource, items) {

    /**
     * getView: Hàm quan trọng nhất, được hệ thống tự động gọi để tạo ra giao diện cho mỗi dòng.
     *
     * @param position: Vị trí của mục dữ liệu hiện tại trong danh sách.
     * @param convertView: View cũ có thể tái sử dụng (để tiết kiệm bộ nhớ).
     * @param parent: View cha (thường là ListView) chứa dòng này.
     */
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // 1. Tận dụng lại view cũ (convertView) nếu có để tăng hiệu năng lướt danh sách.
        // Nếu convertView null, ta mới nạp (inflate) layout từ file XML vào code.
        val view = convertView ?: LayoutInflater.from(context).inflate(resource, parent, false)

        // 2. Lấy đối tượng dữ liệu tại vị trí hiện tại dựa trên biến position
        val item = items[position]

        // 3. Thực hiện ánh xạ (findViewById) và đổ dữ liệu vào các TextView trong item_grade.xml

        // Hiển thị tên môn học (lấy từ bảng subjects qua câu lệnh Join trong Room)
        view.findViewById<TextView>(R.id.tvGradeSubject).text = item.subjectName

        // Hiển thị số học kỳ
        view.findViewById<TextView>(R.id.tvGradeSemester).text = "Kỳ ${item.semester}"

        // Hiển thị số tín chỉ của môn đó
        view.findViewById<TextView>(R.id.tvGradeCredits).text = "${item.credits} TC"

        // Hiển thị điểm số (Định dạng kiểu String)
        view.findViewById<TextView>(R.id.tvGradeScore).text = item.score.toString()

        /**
         * 4. Tùy chỉnh giao diện: Tạo hiệu ứng sọc (Zebra Stripes) cho danh sách.
         * Giúp người dùng phân biệt các dòng rõ ràng hơn khi danh sách dài.
         * - Vị trí chẵn (0, 2, 4...): Đặt nền màu trắng (#FFFFFF)
         * - Vị trí lẻ (1, 3, 5...): Đặt nền màu xám nhạt (#F2F3F4)
         */
        if (position % 2 == 0) {
            view.setBackgroundColor(android.graphics.Color.parseColor("#FFFFFF"))
        } else {
            view.setBackgroundColor(android.graphics.Color.parseColor("#F2F3F4"))
        }

        // 5. Trả về view đã được đổ đầy đủ dữ liệu để ListView hiển thị lên màn hình
        return view
    }
}
