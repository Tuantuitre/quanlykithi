package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ca_thi_phong_thi", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"ca_thi_id", "phong_thi_id"})
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaThiPhongThi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ca_thi_id", nullable = false)
    private CaThi caThi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phong_thi_id", nullable = false)
    private PhongThi phongThi;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
