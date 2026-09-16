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

    // Bắt buộc nhập cho kỳ thi mới ở tầng Service (dữ liệu cũ có thể để trống) — xem
    // mục 3.3/5.1 ke-hoach-mo-rong-dot-2.md.
    @NotBlank(message = "Vui lòng nhập năm học")
    private String namHoc;

    @NotNull(message = "Vui lòng chọn học kỳ")
    private KyThi.HocKy hocKy;

    @NotNull(message = "Vui lòng chọn loại kỳ thi")
    private KyThi.LoaiKyThi loaiKyThi;

    @NotNull(message = "Vui lòng chọn đợt thi")
    private KyThi.Dot dot;
}