package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.KyThiMonThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface KyThiMonThiRepository extends JpaRepository<KyThiMonThi, Long> {
    boolean existsByKyThiIdAndMonThiId(Long kyThiId, Long monThiId);
    Page<KyThiMonThi> findByKyThiId(Long kyThiId, Pageable pageable);
}
