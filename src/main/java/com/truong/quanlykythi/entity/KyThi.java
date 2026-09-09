package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ky_thi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KyThi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_ky_thi", nullable = false, length = 300)
    private String tenKyThi;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "ngay_ket_thuc", nullable = false)
    private LocalDate ngayKetThuc;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThai trangThai = TrangThai.NHAP;

    @Column(name = "mo_ta", columnDefinition = "TEXT")
    private String moTa;

    @Column(name = "ly_do_huy", columnDefinition = "TEXT")
    private String lyDoHuy;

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

    public enum TrangThai {
        NHAP, DANG_TO_CHUC, DA_KET_THUC, DA_HUY
    }

    /**
     * Trạng thái thực tế tính theo thời gian hiện tại (real-time), dùng để hiển thị.
     * - Nếu đã bị hủy thủ công (DA_HUY) thì luôn giữ nguyên, không tự suy ra từ ngày.
     * - Nếu hôm nay còn trước ngày bắt đầu -> vẫn là Nháp/Chưa diễn ra.
     * - Nếu hôm nay trong khoảng [ngayBatDau, ngayKetThuc] -> Đang tổ chức.
     * - Nếu hôm nay đã qua ngày kết thúc -> Đã kết thúc.
     * Không ghi đè xuống CSDL, chỉ dùng để hiển thị realtime trên các màn hình danh sách/chi tiết.
     */
    @Transient
    public TrangThai getTrangThaiThucTe() {
        if (this.trangThai == TrangThai.DA_HUY) {
            return TrangThai.DA_HUY;
        }
        LocalDate homNay = LocalDate.now();
        if (this.ngayBatDau == null || this.ngayKetThuc == null) {
            return this.trangThai;
        }
        if (homNay.isBefore(this.ngayBatDau)) {
            return TrangThai.NHAP;
        }
        if (!homNay.isAfter(this.ngayKetThuc)) {
            return TrangThai.DANG_TO_CHUC;
        }
        return TrangThai.DA_KET_THUC;
    }
}