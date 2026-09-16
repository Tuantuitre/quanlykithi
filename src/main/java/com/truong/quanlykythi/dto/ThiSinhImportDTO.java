package com.truong.quanlykythi.dto;

import lombok.Data;

@Data
public class ThiSinhImportDTO {
    private String stt;
    private String maSv;
    private String hoTen;
    private String ngaySinh;
    private String lop;
    private String monThi;

    // Giá trị thô đọc từ file Excel (tên/mã khoa, tên khóa học) — được đối chiếu với
    // bảng khoa/khoa_hoc ở ExcelImportService#readAndValidate; để trống thì bỏ qua
    // (không lỗi), không tìm thấy giá trị khớp thì cũng bỏ qua (không chặn import,
    // vì khoa_id/khoa_hoc_id của thi_sinh là cột nullable).
    private String khoa;
    private String khoaHoc;

    // Đã đối chiếu được với bảng khoa/khoa_hoc hay chưa — dùng ở bước lưu (Orchestrator).
    private Long khoaId;
    private Long khoaHocId;

    private boolean loi = false;
    private String chiTietLoi = "";

    // Dùng nội bộ bởi VietnameseNameSortUtil để sắp xếp theo tên (không phải tên đệm/họ).
    private String firstName;
}
