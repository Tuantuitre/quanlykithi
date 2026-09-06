package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.GiangVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GiangVienRepository extends JpaRepository<GiangVien, Long> {
    
    boolean existsByMaGv(String maGv);
    
    boolean existsByMaGvAndIdNot(String maGv, Long id);
}
