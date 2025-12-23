package com.example.baitap

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

/**
 * TimeTableAdapter: Bộ tùy chỉnh dữ liệu để hiển thị danh sách Thời khóa biểu lên ListView.
 *
 * @param context: Môi trường thực thi (Activity).
 * @param resource: ID của file layout cho từng dòng (R.layout.item_timetable).
 * @param objects: Danh sách các đối tượng Timetable lấy từ Database.
 */
class TimeTableAdapter(context: Context, val resource: Int, val objects: List<Timetable>) :
    ArrayAdapter<Timetable>(context, resource, objects) {

    /**
     * getView: Xây dựng giao diện cho từng mục trong lịch học.
     */
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // 1. TỐI ƯU HIỆU NĂNG: Tái sử dụng View cũ (convertView) nếu có để tránh nạp lại XML nhiều lần.
        val view = convertView ?: LayoutInflater.from(context).inflate(resource, parent, false)

        // 2. LẤY DỮ LIỆU: Lấy đối tượng Timetable tại vị trí hiện tại của danh sách.
        val item = objects[position]

        // 3. ÁNH XẠ VIEW: Tìm các TextView từ file layout item_timetable.xml
        val tvDay = view.findViewById<TextView>(R.id.tvDay)
        val tvName = view.findViewById<TextView>(R.id.tvName)
        val tvTime = view.findViewById<TextView>(R.id.tvTime)

        // 4. ĐỔ DỮ LIỆU: Hiển thị thông tin lịch học lên giao diện.
        tvDay.text = item.dayOfWeek            // Hiển thị Thứ (VD: Thứ 2)
        tvName.text = item.subjectName         // Hiển thị Tên môn học
        tvTime.text = "Tiết: ${item.lessonTime}" // Hiển thị khoảng tiết học (VD: Tiết: 1-3)

        /**
         * 5. TRẢI NGHIỆM NGƯỜI DÙNG:
         * Bạn có thể bổ sung logic đổi màu chữ dựa trên Thứ để dễ nhìn hơn.
         * Ví dụ: Thứ 7 và Chủ Nhật có màu khác biệt.
         */
        if (item.dayOfWeek == "Chủ Nhật") {
            tvDay.setTextColor(android.graphics.Color.RED)
        } else {
            tvDay.setTextColor(android.graphics.Color.parseColor("#3F51B5"))
        }

        // 6. Trả về View hoàn thiện để hiển thị lên màn hình.
        return view
    }
}
