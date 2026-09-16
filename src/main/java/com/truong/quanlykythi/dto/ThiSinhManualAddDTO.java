package com.truong.quanlykythi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

/**
 * Form "Thêm sinh viên" thủ công ở màn Quản lý thí sinh (danh sách tổng hợp).
 * Khác với ThiSinhDTO (thêm vào 1 ca thi cụ thể), form này cho phép nhập tay thông tin
 * thí sinh (không cần có sẵn tài khoản Người dùng) và chọn NHIỀU môn thi/ca thi cùng lúc
 * trong 1 kỳ thi — mỗi ca thi được chọn sẽ tạo 1 dòng thí sinh, miễn không trùng giờ.
 */
@Getter
@Setter
@NoArgsConstructor
public class ThiSinhManualAddDTO {

    @NotBlank(message = "Mã sinh viên không được để trống.")
    @Size(max = 20, message = "Mã sinh viên tối đa 20 ký tự.")
    private String maSv;

    @NotBlank(message = "Họ và tên không được để trống.")
    @Size(max = 200, message = "Họ và tên tối đa 200 ký tự.")
    private String hoTen;

    private LocalDate ngaySinh;

    @Size(max = 50, message = "Lớp tối đa 50 ký tự.")
    private String lop;

    private Long khoaId;

    private Long khoaHocId;

    @NotBlank(message = "Vui lòng chọn kỳ thi.")
    private String kyThiId;

    @NotEmpty(message = "Vui lòng chọn ít nhất 1 môn thi/ca thi.")
    private List<Long> caThiIds;
}
