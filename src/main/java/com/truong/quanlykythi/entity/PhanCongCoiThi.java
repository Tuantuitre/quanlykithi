package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "phan_cong_coi_thi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PhanCongCoiThi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giang_vien_id", nullable = false)
    private GiangVien giangVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ca_thi_id", nullable = false)
    private CaThi caThi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phong_thi_id", nullable = false)
    private PhongThi phongThi;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "vai_tro", nullable = false, columnDefinition = "VARCHAR(50)")
    private VaiTroGiamThi vaiTro = VaiTroGiamThi.GIAM_THI_1;

    @Builder.Default
    @Column(name = "trang_thai", nullable = false, columnDefinition = "VARCHAR(50)")
    private TrangThaiGiamThi trangThai = TrangThaiGiamThi.CHUA_XAC_NHAN;

    @Column(name = "ly_do", columnDefinition = "TEXT")
    private String lyDo;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum VaiTroGiamThi {
        GIAM_THI_1,
        GIAM_THI_2
    }

    public enum TrangThaiGiamThi {
        CHUA_XAC_NHAN,
        DA_HOAN_THANH,
        THAT_BAI
    }
}