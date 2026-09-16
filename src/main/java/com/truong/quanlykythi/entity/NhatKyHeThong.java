package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Nhật ký hệ thống — ghi lại các hành động quan trọng trong ứng dụng, chia làm 3 loại
 * (xem {@link LoaiNhatKy}):
 *  - DANG_NHAP: đăng nhập / đăng xuất / đăng nhập thất bại của MỌI tài khoản (Admin, Giảng viên).
 *  - HANH_VI_GIANG_VIEN: các thao tác phía Giảng viên (xác nhận hoàn thành ca thi, báo cáo
 *    thất bại, đổi mật khẩu, ...).
 *  - HANH_VI_ADMIN: các thao tác CRUD của Admin (tạo/sửa/xóa kỳ thi, ca thi, phòng thi,
 *    giảng viên, thí sinh, import Excel, phân công giám thị, ...).
 *
 * Bảng này phục vụ riêng cho màn "Quản lý hệ thống" — khác với bảng thong_bao (chỉ là
 * thông báo/chuông nhắc việc cho người dùng, không phải nhật ký tra soát).
 */
@Entity
@Table(name = "nhat_ky_he_thong")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NhatKyHeThong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_nhat_ky", nullable = false, length = 30)
    private LoaiNhatKy loaiNhatKy;

    @Column(name = "tai_khoan", length = 150)
    private String taiKhoan;

    @Column(name = "ho_ten", length = 200)
    private String hoTen;

    @Column(name = "vai_tro", length = 30)
    private String vaiTro;

    @Column(name = "hanh_dong", nullable = false, length = 255)
    private String hanhDong;

    @Column(name = "mo_ta", columnDefinition = "TEXT")
    private String moTa;

    @Enumerated(EnumType.STRING)
    @Column(name = "ket_qua", length = 20)
    private KetQua ketQua;

    @Column(name = "ghi_chu_loi", columnDefinition = "TEXT")
    private String ghiChuLoi;

    @Column(name = "dia_chi_ip", length = 64)
    private String diaChiIp;

    @Column(name = "thoi_gian", nullable = false)
    private LocalDateTime thoiGian;

    @PrePersist
    protected void onCreate() {
        if (thoiGian == null) {
            thoiGian = LocalDateTime.now();
        }
    }

    public enum LoaiNhatKy {
        DANG_NHAP,
        HANH_VI_GIANG_VIEN,
        /** Chỉ còn dùng cho thao tác trong /admin/** (CRUD tài khoản, phân quyền, giám sát hệ thống). */
        HANH_VI_ADMIN,
        /** Thao tác nghiệp vụ kỳ thi của vai trò QUAN_LY (Trưởng khoa / Phó khoa) dưới /quan-ly/**. */
        HANH_VI_QUAN_LY,
        /** Một tài khoản đã đăng nhập cố truy cập khu vực không thuộc quyền (HTTP 403). */
        TRUY_CAP_TRAI_PHEP
    }

    public enum KetQua {
        THANH_CONG,
        THAT_BAI
    }
}
