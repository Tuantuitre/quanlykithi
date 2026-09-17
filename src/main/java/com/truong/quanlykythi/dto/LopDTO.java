package com.truong.quanlykythi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LopDTO {

    private Long id;

    @NotNull(message = "Vui lòng chọn khoa.")
    private Long khoaId;

    @NotBlank(message = "Tên lớp không được để trống.")
    @Size(max = 50, message = "Tên lớp tối đa 50 ký tự.")
    private String tenLop;
}
