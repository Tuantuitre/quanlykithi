package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ky_thi_mon_thi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KyThiMonThi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ky_thi_id", nullable = false)
    private KyThi kyThi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mon_thi_id", nullable = false)
    private MonThi monThi;

    @Column(name = "ngay_thi")
    private LocalDate ngayThi;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
