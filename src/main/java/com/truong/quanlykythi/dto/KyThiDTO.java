package com.truong.quanlykythi.dto;

import com.truong.quanlykythi.entity.KyThi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class KyThiDTO {

    private Long id;

    @NotBlank(message = "Tên kỳ thi không được để trống")
    private String tenKyThi;

    @NotNull(message = "Ngày bắt đầu không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate ngayBatDau;

    @NotNull(message = "Ngày kết thúc không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate ngayKetThuc;

    private String moTa;

    private KyThi.TrangThai trangThai;
}
