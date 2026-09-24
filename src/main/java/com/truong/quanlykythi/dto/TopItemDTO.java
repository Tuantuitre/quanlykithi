package com.truong.quanlykythi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Một dòng xếp hạng (giảng viên / môn thi / phòng thi) trong báo cáo nhiều năm. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopItemDTO {
    /** Mã hiển thị (mã GV, mã môn...), có thể null. */
    private String ma;
    private String ten;
    private long soLuong;
}
