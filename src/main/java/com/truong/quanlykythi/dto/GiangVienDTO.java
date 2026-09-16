package com.truong.quanlykythi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GiangVienDTO {

    private Long id;

    @NotBlank(message = "Mã giảng viên không được để trống")
    private String maGv;

    @NotBlank(message = "Họ tên không được để trống")
    private String hoTen;

    @jakarta.validation.constraints.NotNull(message = "Vui lòng chọn khoa")
    private Long khoaId;

    @NotBlank(message = "Môn giảng dạy chính không được để trống")
    private String monGiangDayChinh;
    
    // Add Email and MatKhau for account management
    @NotBlank(message = "Email không được để trống")
    private String email;
    
    // MatKhau is optional for update, required for create (handled in Service/Controller)
    private String matKhau;
    
    private Long nguoiDungId; 
}