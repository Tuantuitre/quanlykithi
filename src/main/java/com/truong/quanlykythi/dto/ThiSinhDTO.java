package com.truong.quanlykythi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class ThiSinhDTO {

    private Long id;

    @NotBlank(message = "Mã sinh viên không được để trống.")
    @Size(max = 20, message = "Mã sinh viên tối đa 20 ký tự.")
    private String maSv;

    private String hoTen;

    private LocalDate ngaySinh;

    @Size(max = 50, message = "Lớp tối đa 50 ký tự.")
    private String lop;

    private Long khoaId;

    private Long khoaHocId;

    private String trangThai;

    private String lyDoCamThi;

    // Phòng thi (không bắt buộc khi thêm thủ công — có thể xếp sau)
    private Long phongThiId;
}
