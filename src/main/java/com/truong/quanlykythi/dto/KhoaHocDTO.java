package com.truong.quanlykythi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class KhoaHocDTO {

    private Long id;

    @NotBlank(message = "Tên khóa học không được để trống")
    @Size(max = 50, message = "Tên khóa học tối đa 50 ký tự")
    private String tenKhoaHoc;

    private Integer namBatDau;
}
