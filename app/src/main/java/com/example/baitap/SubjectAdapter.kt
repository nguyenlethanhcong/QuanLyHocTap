package com.example.baitap

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

/**
 * SubjectAdapter: Bộ tùy chỉnh dữ liệu để hiển thị danh sách môn học lên ListView.
 * @param context: Môi trường thực thi (Activity).
 * @param resource: ID của file layout cho từng dòng (R.layout.item_subject).
 * @param items: Danh sách các đối tượng môn học (Subject).
 */
class SubjectAdapter(context: Context, private val resource: Int, private val items: List<Subject>) :
    ArrayAdapter<Subject>(context, resource, items) {

    /**
     * getView: Xây dựng giao diện cho từng dòng môn học khi ListView yêu cầu hiển thị.
     */
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // 1. Tái sử dụng View cũ (convertView) để tối ưu hiệu năng, nếu chưa có thì nạp layout mới
        val view = convertView ?: LayoutInflater.from(context).inflate(resource, parent, false)

        // 2. Lấy dữ liệu môn học tại vị trí hiện tại trong danh sách
        val subject = items[position]

        // 3. Ánh xạ các thành phần giao diện từ file XML
        val tvIcon = view.findViewById<TextView>(R.id.tvIcon)
        val tvName = view.findViewById<TextView>(R.id.tvItemName)
        val tvCode = view.findViewById<TextView>(R.id.tvItemCode)
        val tvCredits = view.findViewById<TextView>(R.id.tvItemCredits)

        // 4. Đổ dữ liệu của môn học vào các TextView tương ứng
        tvName.text = subject.subjectName             // Hiển thị tên môn (ví dụ: Lập trình Java)
        tvCode.text = "Mã: ${subject.subjectCode}"     // Hiển thị mã môn (ví dụ: Mã: MH1234)
        tvCredits.text = "${subject.credits} TC"       // Hiển thị số tín chỉ (ví dụ: 3 TC)

        /**
         * 5. Xử lý Icon chữ cái đầu:
         * - Lấy ký tự đầu tiên của tên môn học.
         * - Chuyển thành chữ hoa (Uppercase).
         * Điều này giúp danh sách trông sinh động hơn mà không cần ảnh thật.
         */
        tvIcon.text = subject.subjectName.take(1).uppercase()

        // 6. Trả về view hoàn chỉnh cho ListView hiển thị
        return view
    }
}
