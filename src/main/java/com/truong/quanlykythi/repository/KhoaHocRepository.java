package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.KhoaHoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KhoaHocRepository extends JpaRepository<KhoaHoc, Long> {

    boolean existsByTenKhoaHoc(String tenKhoaHoc);

    boolean existsByTenKhoaHocAndIdNot(String tenKhoaHoc, Long id);

    Optional<KhoaHoc> findByTenKhoaHocIgnoreCase(String tenKhoaHoc);

    List<KhoaHoc> findAllByOrderByTenKhoaHocAsc();
}
