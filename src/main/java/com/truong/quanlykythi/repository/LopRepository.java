package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.Lop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LopRepository extends JpaRepository<Lop, Long> {

    List<Lop> findByKhoaIdOrderByTenLopAsc(Long khoaId);

    // Dùng bởi ChuanHoaResolver (xem entity/support/ChuanHoaResolver.java) để đồng bộ
    // ThiSinh.lopRef / NguoiDung.lopRef từ chuỗi tên lớp - phần chuẩn hoá 3NF giai đoạn 2,
    // xem docs/05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md.
    Optional<Lop> findByKhoaIdAndTenLop(Long khoaId, String tenLop);

    Optional<Lop> findFirstByTenLop(String tenLop);

    boolean existsByKhoaIdAndTenLopIgnoreCase(Long khoaId, String tenLop);

    boolean existsByKhoaIdAndTenLopIgnoreCaseAndIdNot(Long khoaId, String tenLop, Long id);

    long countByKhoaId(Long khoaId);
}
