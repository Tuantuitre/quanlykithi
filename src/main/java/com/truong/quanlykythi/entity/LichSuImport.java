package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lich_su_import")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LichSuImport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_file", nullable = false, length = 500)
    private String tenFile;

    @Column(name = "nguoi_thuc_hien", length = 200)
    private String nguoiThucHien;

    @Column(name = "thoi_gian", nullable = false)
    private LocalDateTime thoiGian;

    @Column(name = "so_ban_ghi")
    private Integer soBanGhi;

    @Enumerated(EnumType.STRING)
    @Column(name = "ket_qua", nullable = false)
    private KetQuaImport ketQua;

    @Column(name = "ghi_chu", columnDefinition = "TEXT")
    private String ghiChu;

    @PrePersist
    protected void onCreate() {
        if (thoiGian == null) {
            thoiGian = LocalDateTime.now();
        }
    }

    public enum KetQuaImport {
        THANH_CONG, THAT_BAI
    }
}
