package com.truong.quanlykythi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Lượt thí sinh của một khoa qua từng năm học (mảng {@code theoNam} cùng thứ tự với danh sách năm học). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KhoaNamDTO {
    private String tenKhoa;
    private List<Long> theoNam;
    private long tong;
    /** true cho nhóm "Chưa xác định khoa" (thí sinh không có khoa_id). */
    private boolean chuaXacDinh;
}
