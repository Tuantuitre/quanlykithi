package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.CaThiPhongThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaThiPhongThiRepository extends JpaRepository<CaThiPhongThi, Long> {

    List<CaThiPhongThi> findByCaThiId(Long caThiId);

    boolean existsByCaThiIdAndPhongThiId(Long caThiId, Long phongThiId);

    long countByCaThi_KyThiMonThi_KyThi_Id(Long kyThiId);

    boolean existsByPhongThiId(Long phongThiId);
}
