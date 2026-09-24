package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "ca_thi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaThi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ky_thi_mon_thi_id", nullable = false)
    private KyThiMonThi kyThiMonThi;

    @Column(name = "gio_bat_dau", nullable = false)
    private LocalTime gioBatDau;

    @Column(name = "gio_ket_thuc", nullable = false)
    private LocalTime gioKetThuc;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.VARCHAR)
    @Column(name = "trang_thai", nullable = false, columnDefinition = "varchar(30)")
    private TrangThaiCaThi trangThai = TrangThaiCaThi.CHUA_HOAN_THANH;

    @OneToMany(mappedBy = "caThi", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<PhanCongCoiThi> danhSachPhanCong;

    public enum TrangThaiCaThi {
        CHUA_HOAN_THANH, DANG_COI_THI, HOAN_THANH
    }

    /**
     * Trạng thái thực tế tính theo thời gian hiện tại (real-time), dùng để hiển thị và
     * để xét quyền chỉnh sửa — KHÔNG ghi đè xuống CSDL ở đây (việc ghi xuống CSDL do
     * CaThiService.dongCacCaThiDaKetThuc() đảm nhiệm, chạy định kỳ + khi có truy vấn).
     * Quy tắc (không được mâu thuẫn với dữ liệu SQL):
     *   - Nếu đã lưu HOAN_THANH thì luôn là HOAN_THANH (không tự "mở lại").
     *   - Nếu hiện tại đã qua giờ kết thúc (kể cả rất lâu rồi) -> LUÔN LÀ HOAN_THANH,
     *     bất kể trạng thái đang lưu trong CSDL là gì. Đây là điểm trước đây bị lỗi:
     *     hàm cũ chỉ trả CHUA_HOAN_THANH mặc định khi "now" không nằm giữa
     *     [gioBatDau, gioKetThuc], khiến 1 ca thi đã diễn ra xong từ lâu vẫn hiển thị
     *     "Chưa hoàn thành" nếu chưa có ai chốt tay -> sai lệch với thực tế và với SQL.
     *   - Nếu đang trong khoảng [gioBatDau, gioKetThuc) -> Đang coi thi.
     *   - Còn lại (chưa tới giờ bắt đầu) -> Chưa hoàn thành.
     */
    public TrangThaiCaThi getTrangThaiHienTai() {
        if (this.trangThai == TrangThaiCaThi.HOAN_THANH) return TrangThaiCaThi.HOAN_THANH;

        LocalDateTime end = getThoiDiemKetThuc();
        if (end != null) {
            LocalDateTime now = LocalDateTime.now();
            if (!now.isBefore(end)) {
                return TrangThaiCaThi.HOAN_THANH;
            }
            LocalDateTime start = getThoiDiemBatDau();
            if (start != null && now.isAfter(start)) {
                return TrangThaiCaThi.DANG_COI_THI;
            }
        }
        return TrangThaiCaThi.CHUA_HOAN_THANH;
    }

    /** true nếu ca thi đã kết thúc theo thời gian thực tế (dù CSDL đã cập nhật hay chưa). */
    public boolean isDaKetThucTheoThoiGian() {
        return getTrangThaiHienTai() == TrangThaiCaThi.HOAN_THANH;
    }

    @Transient
    public LocalDateTime getThoiDiemBatDau() {
        if (this.kyThiMonThi == null || this.kyThiMonThi.getNgayThi() == null || this.gioBatDau == null) return null;
        return LocalDateTime.of(this.kyThiMonThi.getNgayThi(), this.gioBatDau);
    }

    @Transient
    public LocalDateTime getThoiDiemKetThuc() {
        if (this.kyThiMonThi == null || this.kyThiMonThi.getNgayThi() == null || this.gioKetThuc == null) return null;
        return LocalDateTime.of(this.kyThiMonThi.getNgayThi(), this.gioKetThuc);
    }

    public boolean isSanSangChot() {
        if (this.danhSachPhanCong == null || this.danhSachPhanCong.isEmpty()) {
            return false;
        }
        for (PhanCongCoiThi pc : this.danhSachPhanCong) {
            if (pc.getTrangThai() != PhanCongCoiThi.TrangThaiGiamThi.DA_HOAN_THANH) {
                return false;
            }
        }
        return true;
    }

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
}