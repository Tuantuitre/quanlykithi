package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mon_thi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MonThi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_mon", nullable = false, unique = true, length = 50)
    private String maMon;

    @Column(name = "ten_mon", nullable = false, length = 200)
    private String tenMon;

    @Column(name = "thoi_luong_phut", nullable = false)
    private Integer thoiLuongPhut;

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
