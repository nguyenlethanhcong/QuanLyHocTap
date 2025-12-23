package com.example.baitap

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

/**
 * SubjectTableAdapter: Bộ tùy chỉnh dữ liệu dùng để hiển thị danh sách môn học dưới dạng Bảng.
 * Thường được sử dụng trong các màn hình tra cứu để người dùng dễ dàng so sánh thông tin theo hàng ngang.
 *
 * @param context: Môi trường thực thi (Activity).
 * @param resource: ID của file layout cho từng dòng (item_subject_row.xml).
 * @param items: Danh sách các đối tượng môn học (Subject).
 */
class SubjectTableAdapter(context: Context, private val resource: Int, private val items: List<Subject>) :
    ArrayAdapter<Subject>(context, resource, items) {

    /**
     * getView: Thiết lập giao diện và đổ dữ liệu cho từng hàng của bảng.
     */
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // 1. TỐI ƯU HIỆU NĂNG: Tái sử dụng View cũ (convertView) để tiết kiệm bộ nhớ khi cuộn danh sách.
        val view = convertView ?: LayoutInflater.from(context).inflate(resource, parent, false)

        // 2. LẤY DỮ LIỆU: Xác định đối tượng môn học tại vị trí hiện tại trong danh sách.
        val item = items[position]

        // 3. ĐỔ DỮ LIỆU VÀO CÁC CỘT: Ánh xạ và gán giá trị cho các TextView trong hàng.
        // Cột Mã môn học
        view.findViewById<TextView>(R.id.tvColCode).text = item.subjectCode

        // Cột Tên môn học
        view.findViewById<TextView>(R.id.tvColName).text = item.subjectName

        // Cột Học kỳ (Chuyển kiểu Int sang String)
        view.findViewById<TextView>(R.id.tvColSemester).text = item.semester.toString()

        // Cột Số tín chỉ (Chuyển kiểu Int sang String)
        view.findViewById<TextView>(R.id.tvColCredits).text = item.credits.toString()

        /**
         * 4. HIỆU ỨNG MÀU NỀN XEN KẼ (Zebra Stripes):
         * Tạo màu nền khác nhau cho hàng chẵn và hàng lẻ để giao diện giống bảng Excel,
         * giúp người dùng không bị nhìn nhầm dòng khi tra cứu dữ liệu dài.
         *
         * - Vị trí chẵn (0, 2, 4...): Màu trắng (#FFFFFF)
         * - Vị trí lẻ (1, 3, 5...): Màu xám nhạt (#F2F3F4)
         */
        if (position % 2 == 0) {
            view.setBackgroundColor(android.graphics.Color.parseColor("#FFFFFF"))
        } else {
            view.setBackgroundColor(android.graphics.Color.parseColor("#F2F3F4"))
        }

        // 5. Trả về hàng đã hoàn thiện để hiển thị lên màn hình.
        return view
    }
}
