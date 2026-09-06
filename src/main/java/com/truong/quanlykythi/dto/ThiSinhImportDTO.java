package com.truong.quanlykythi.dto;

import lombok.Data;

@Data
public class ThiSinhImportDTO {
    private String stt;
    private String maSv;
    private String hoTen;
    private String ngaySinh;
    private String lop;
    private String monThi;

    private boolean loi = false;
    private String chiTietLoi = "";
    
    // Thuộc tính để xử lý sau khi import
    private String firstName; // Tên (từ cuối cùng của họ tên) để sort
}
