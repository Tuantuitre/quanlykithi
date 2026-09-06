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

    @NotBlank(message = "Khoa không được để trống")
    private String khoa;

    @NotBlank(message = "Môn giảng dạy chính không được để trống")
    private String monGiangDayChinh;
    
    private Long nguoiDungId;
}
