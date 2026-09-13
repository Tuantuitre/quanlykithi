package com.truong.quanlykythi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Dùng cho biểu đồ so sánh quy mô (số thí sinh) giữa các kỳ thi trên trang Thống kê. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KyThiSoSanhDTO {
    private Long kyThiId;
    private String tenKyThi;
    private long tongThiSinh;
}
