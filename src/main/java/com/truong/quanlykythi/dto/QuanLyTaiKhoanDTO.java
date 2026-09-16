package com.truong.quanlykythi.dto;

import com.truong.quanlykythi.entity.NguoiDung;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Form tạo/sửa tài khoản vai trò QUAN_LY (Trưởng khoa / Phó khoa) ở màn
 * "Phân quyền tài khoản" (/admin/tai-khoan). Mật khẩu bắt buộc khi tạo mới, tuỳ chọn
 * khi sửa (bỏ trống = giữ nguyên mật khẩu cũ) — cùng quy ước với GiangVienDTO.
 */
@Data
public class QuanLyTaiKhoanDTO {

    private Long id;

    @NotBlank(message = "Họ tên không được để trống")
    private String hoTen;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    private String email;

    private String matKhau;

    @NotNull(message = "Vui lòng chọn chức vụ")
    private NguoiDung.ChucVuQuanLy chucVuQuanLy;

    @NotNull(message = "Vui lòng chọn khoa phụ trách")
    private Long khoaId;
}
