package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "nguoi_dung")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_nd", unique = true, length = 50)
    private String maNd;

    @Column(name = "ho_ten", nullable = false, length = 200)
    private String hoTen;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "mat_khau", nullable = false, length = 255)
    private String matKhau;

    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

    @Column(name = "lop", length = 50)
    private String lop;

    @Enumerated(EnumType.STRING)
    @Column(name = "vai_tro", nullable = false)
    private VaiTro vaiTro;

    // Chỉ có ý nghĩa khi vaiTro = QUAN_LY (Trưởng khoa / Phó khoa). Ràng buộc này là
    // ràng buộc mức ỨNG DỤNG (validate ở Service), không phải vi phạm 3NF — xem mục 5.2
    // ke-hoach-mo-rong-dot-2.md.
    @Enumerated(EnumType.STRING)
    @Column(name = "chuc_vu_quan_ly", length = 20)
    private ChucVuQuanLy chucVuQuanLy;

    // Khoa mà tài khoản QUAN_LY phụ trách — chỉ dùng để hiển thị/ghi log (vd "Trưởng
    // khoa CNTT vừa..."), KHÔNG dùng để lọc dữ liệu theo khoa (xem giả định G1).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoa_id")
    private Khoa khoa;

    @Column(name = "kich_hoat", nullable = false)
    private boolean kichHoat = true;

    // Chống dò mật khẩu tự động (brute-force): đếm số lần đăng nhập sai liên tiếp gần
    // nhất và thời điểm tài khoản được mở khoá trở lại nếu đang bị khoá tạm thời.
    // Xem CustomAuthenticationFailureHandler / CustomAuthenticationSuccessHandler.
    // nullable=false + columnDefinition mặc định 0: đảm bảo khi Hibernate tự thêm cột
    // này vào bảng đã có dữ liệu (ddl-auto=update), các dòng cũ có sẵn giá trị 0 thay vì
    // NULL (NULL sẽ vỡ khi map vào kiểu nguyên thủy int).
    @Column(name = "so_lan_dang_nhap_sai", nullable = false, columnDefinition = "INT DEFAULT 0")
    @Builder.Default
    private int soLanDangNhapSai = 0;

    @Column(name = "khoa_den_thoi_diem")
    private LocalDateTime khoaDenThoiDiem;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum VaiTro {
        ADMIN, QUAN_LY, GIANG_VIEN, SINH_VIEN
    }

    public enum ChucVuQuanLy {
        TRUONG_KHOA, PHO_KHOA
    }
}
