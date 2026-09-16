package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Khóa học (khoá/cohort của thí sinh, vd "K18"). Tách bảng riêng theo giả định G2
 * (xem ke-hoach-mo-rong-dot-2.md, mục 9) để nhất quán hướng chuẩn hoá với {@link Khoa}
 * và tránh gõ tự do sai định dạng.
 */
@Entity
@Table(name = "khoa_hoc")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KhoaHoc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_khoa_hoc", nullable = false, unique = true, length = 50)
    private String tenKhoaHoc;

    @Column(name = "nam_bat_dau")
    private Integer namBatDau;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
