package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.MonThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MonThiRepository extends JpaRepository<MonThi, Long> {
    boolean existsByMaMon(String maMon);

    // Dùng bởi ChuanHoaResolver để đồng bộ GiangVien.monGiangDayChinhRef từ chuỗi tên
    // môn - phần chuẩn hoá 3NF giai đoạn 2, xem docs/05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md.
    Optional<MonThi> findByTenMon(String tenMon);
}
