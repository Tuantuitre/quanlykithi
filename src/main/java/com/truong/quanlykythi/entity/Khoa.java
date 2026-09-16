package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Khoa / đơn vị đào tạo (vd "Công nghệ thông tin", mã "CNTT"). Dùng làm FK cho
 * {@link GiangVien#getKhoa()}, {@link ThiSinh}, và cho {@link NguoiDung} khi
 * vai trò là QUAN_LY (khoa mà Trưởng/Phó khoa phụ trách).
 */
@Entity
@Table(name = "khoa")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Khoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_khoa", nullable = false, unique = true, length = 20)
    private String maKhoa;

    @Column(name = "ten_khoa", nullable = false, length = 150)
    private String tenKhoa;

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
