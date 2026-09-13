package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.KyThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface KyThiRepository extends JpaRepository<KyThi, Long> {
    
    long countByTrangThai(KyThi.TrangThai trangThai);

    List<KyThi> findTop5ByOrderByCreatedAtDesc();

    java.util.Optional<KyThi> findFirstByOrderByCreatedAtDesc();
    
    Page<KyThi> findByTenKyThiContainingIgnoreCase(String tenKyThi, Pageable pageable);
}