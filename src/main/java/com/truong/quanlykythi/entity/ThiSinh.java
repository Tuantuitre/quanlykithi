package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "thi_sinh")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ThiSinh {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_sv", nullable = false, length = 20)
    private String maSv;

    @Column(name = "ho_ten", nullable = false, length = 200)
    private String hoTen;

    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

    @Column(name = "lop", length = 50)
    private String lop;

    // Nullable: dữ liệu thí sinh cũ (trước đợt mở rộng) không đủ căn cứ suy ra Khoa/Khóa
    // học chính xác nên để trống; bắt buộc nhập ở tầng ứng dụng cho thí sinh mới (Service).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoa_id")
    private Khoa khoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoa_hoc_id")
    private KhoaHoc khoaHoc;

    @Column(name = "sbd", length = 20)
    private String sbd;

    @Column(name = "so_thu_tu_phong")
    private Integer soThuTuPhong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ca_thi_id", nullable = false)
    private CaThi caThi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phong_thi_id")
    private PhongThi phongThi;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiThiSinh trangThai = TrangThaiThiSinh.BINH_THUONG;

    @Column(name = "ly_do_cam_thi")
    private String lyDoCamThi;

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

    public enum TrangThaiThiSinh {
        BINH_THUONG, CAM_THI
    }
}
