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

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.VARCHAR)
    @Column(name = "trang_thai", nullable = false, columnDefinition = "varchar(30)")
    private TrangThaiCaThi trangThai = TrangThaiCaThi.CHUA_HOAN_THANH;

    @OneToMany(mappedBy = "caThi", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<PhanCongCoiThi> danhSachPhanCong;

    public enum TrangThaiCaThi {
        CHUA_HOAN_THANH, DANG_COI_THI, HOAN_THANH
    }

    public TrangThaiCaThi getTrangThaiHienTai() {
        if (this.trangThai == TrangThaiCaThi.HOAN_THANH) return TrangThaiCaThi.HOAN_THANH;
        
        LocalDateTime now = LocalDateTime.now();
        if (this.kyThiMonThi != null && this.kyThiMonThi.getNgayThi() != null && this.gioBatDau != null && this.gioKetThuc != null) {
            LocalDateTime start = LocalDateTime.of(this.kyThiMonThi.getNgayThi(), this.gioBatDau);
            LocalDateTime end = LocalDateTime.of(this.kyThiMonThi.getNgayThi(), this.gioKetThuc);
            
            if (now.isAfter(start) && now.isBefore(end)) {
                return TrangThaiCaThi.DANG_COI_THI;
            }
        }
        return TrangThaiCaThi.CHUA_HOAN_THANH;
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