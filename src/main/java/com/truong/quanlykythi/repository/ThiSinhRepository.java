package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.ThiSinh;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import java.util.List;

@Repository
public interface ThiSinhRepository extends JpaRepository<ThiSinh, Long> {

    Page<ThiSinh> findByCaThiId(Long caThiId, Pageable pageable);
    
    List<ThiSinh> findByCaThiId(Long caThiId);

    // Kiá»ƒm tra maSV trÃ¹ng trong cÃ¹ng 1 CaThi (quy táº¯c nghiá»‡p vá»¥ 3.5)
    boolean existsByCaThiIdAndMaSv(Long caThiId, String maSv);

    // Kiá»ƒm tra khi sá»­a: trá»« chÃ­nh báº£n ghi Ä‘ang sá»­a ra
    boolean existsByCaThiIdAndMaSvAndIdNot(Long caThiId, String maSv, Long id);

    long countByCaThiId(Long caThiId);

    long countByCaThi_KyThiMonThi_KyThi_Id(Long kyThiId);
    List<ThiSinh> findByCaThiIdAndPhongThiIsNullOrderByHoTenAsc(Long caThiId);

    long countByCaThiIdAndPhongThiId(Long caThiId, Long phongThiId);
    List<ThiSinh> findByCaThiIdAndPhongThiIdOrderBySoThuTuPhongAsc(Long caThiId, Long phongThiId);
}
