package com.truong.quanlykythi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class KhoaDTO {

    private Long id;

    @NotBlank(message = "Mã khoa không được để trống")
    @Size(max = 20, message = "Mã khoa tối đa 20 ký tự")
    private String maKhoa;

    @NotBlank(message = "Tên khoa không được để trống")
    @Size(max = 150, message = "Tên khoa tối đa 150 ký tự")
    private String tenKhoa;
}
