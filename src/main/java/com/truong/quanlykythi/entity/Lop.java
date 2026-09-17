package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Lớp (vd "CNTT01"), luôn thuộc về 1 {@link Khoa}. Dùng làm danh mục để chọn nhanh (ô chọn)
 * khi khai báo thí sinh, thay vì gõ tự do — xem yêu cầu bổ sung "Quản lý Khoa": mỗi khoa có
 * danh sách lớp riêng, CRUD được từ trang chi tiết khoa.
 *
 * Lưu ý: {@link ThiSinh#getLop()} vẫn là cột chuỗi tự do (không đổi thành khoá ngoại) để
 * không phá vỡ dữ liệu thí sinh cũ / import Excel hiện có — Lớp ở đây chỉ đóng vai trò
 * "danh mục gợi ý" cho ô chọn, giá trị chọn được lưu thẳng vào ThiSinh.lop dưới dạng chuỗi
 * (tên lớp), giống cách Excel import vẫn đang lưu.
 */
@Entity
@Table(name = "lop")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Lop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_lop", nullable = false, length = 50)
    private String tenLop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoa_id", nullable = false)
    private Khoa khoa;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
