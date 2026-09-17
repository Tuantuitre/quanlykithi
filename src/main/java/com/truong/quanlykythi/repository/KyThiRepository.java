package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.KyThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface KyThiRepository extends JpaRepository<KyThi, Long> {
    
    long countByTrangThai(KyThi.TrangThai trangThai);

    List<KyThi> findTop5ByOrderByCreatedAtDesc();

    java.util.Optional<KyThi> findFirstByOrderByCreatedAtDesc();

    // Kỳ thi "mới nhất" THEO THỜI GIAN THỰC TẾ của kỳ thi (ngày bắt đầu), KHÔNG phải
    // theo thời điểm tạo bản ghi trong hệ thống — dùng để mặc định chọn học kỳ mới nhất
    // trên Bàn làm việc (Dashboard).
    java.util.Optional<KyThi> findFirstByOrderByNgayBatDauDesc();

    // Toàn bộ kỳ thi, sắp xếp theo thời gian (ngày bắt đầu) mới nhất trước — dùng cho
    // bộ chọn "Học kỳ" trên Dashboard.
    List<KyThi> findAllByOrderByNgayBatDauDesc();

    Page<KyThi> findByTenKyThiContainingIgnoreCase(String tenKyThi, Pageable pageable);

    // ===================== Lọc 3 tầng cho màn Phân công giám thị =====================
    // (Năm học -> Học kỳ -> Đợt), xem mục 3.4 ke-hoach-mo-rong-dot-2.md.

    @Query("SELECT DISTINCT k.namHoc FROM KyThi k WHERE k.namHoc IS NOT NULL ORDER BY k.namHoc DESC")
    List<String> findDistinctNamHoc();

    List<KyThi> findByNamHocOrderByNgayBatDauDesc(String namHoc);

    List<KyThi> findByNamHocAndHocKyOrderByNgayBatDauDesc(String namHoc, KyThi.HocKy hocKy);

    List<KyThi> findByNamHocAndHocKyAndDotOrderByNgayBatDauDesc(String namHoc, KyThi.HocKy hocKy, KyThi.Dot dot);
}