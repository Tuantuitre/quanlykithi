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

    // 4 cột dưới đây để NULL cho dữ liệu cũ (trước đợt mở rộng, không đủ căn cứ suy luận
    // tự động chính xác từ tenKyThi tự do) — bắt buộc nhập cho kỳ thi mới ở tầng Service,
    // không ép NOT NULL ở DB để tránh vỡ dữ liệu cũ (xem mục 5.1 ke-hoach-mo-rong-dot-2.md).
    @Column(name = "nam_hoc", length = 20)
    private String namHoc;

    @Enumerated(EnumType.STRING)
    @Column(name = "hoc_ky", length = 20)
    private HocKy hocKy;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_ky_thi", length = 20)
    private LoaiKyThi loaiKyThi;

    @Enumerated(EnumType.STRING)
    @Column(name = "dot", length = 20)
    private Dot dot;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "ngay_ket_thuc", nullable = false)
    private LocalDate ngayKetThuc;

    @Builder.Default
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

    /** 1 năm học có 3 học kỳ. */
    public enum HocKy {
        HOC_KY_1, HOC_KY_2, HOC_KY_HE
    }

    public enum LoaiKyThi {
        GIUA_KY, CUOI_KY
    }

    /** Kỳ hè chỉ tổ chức 1 đợt duy nhất -> dùng DOT_HE riêng thay vì DOT_1/DOT_2. */
    public enum Dot {
        DOT_1, DOT_2, DOT_HE
    }

    /**
     * Trạng thái thực tế tính theo thời gian hiện tại (real-time), dùng để hiển thị.
     * - Nếu đã bị hủy thủ công (DA_HUY) hoặc đã bị admin ép kết thúc thủ công
     *   (DA_KET_THUC) thì luôn giữ nguyên trạng thái đã lưu trong CSDL, không tự
     *   suy ra từ ngày nữa — đây là các trạng thái "chốt", do người dùng chủ động
     *   chuyển, không được để logic theo ngày ghi đè ngược lại (vd. chưa tới ngày
     *   bắt đầu mà đã bị suy diễn lại thành Nháp).
     * - Ngược lại (đang là NHAP hoặc DANG_TO_CHUC trong CSDL), suy ra theo ngày:
     *   - Nếu hôm nay còn trước ngày bắt đầu -> vẫn là Nháp/Chưa diễn ra.
     *   - Nếu hôm nay trong khoảng [ngayBatDau, ngayKetThuc] -> Đang tổ chức.
     *   - Nếu hôm nay đã qua ngày kết thúc -> Đã kết thúc.
     * Không ghi đè xuống CSDL, chỉ dùng để hiển thị realtime trên các màn hình danh sách/chi tiết.
     */
    @Transient
    public TrangThai getTrangThaiThucTe() {
        if (this.trangThai == TrangThai.DA_HUY || this.trangThai == TrangThai.DA_KET_THUC) {
            return this.trangThai;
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