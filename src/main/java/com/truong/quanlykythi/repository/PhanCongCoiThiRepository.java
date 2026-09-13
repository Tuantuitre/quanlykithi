package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.PhanCongCoiThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

@Repository
public interface PhanCongCoiThiRepository extends JpaRepository<PhanCongCoiThi, Long> {

    @Query("SELECT new com.truong.quanlykythi.dto.GiamThiThongKeDTO(gv.maGv, gv.hoTen, COUNT(p)) " +
           "FROM PhanCongCoiThi p JOIN p.giangVien gv JOIN p.caThi c JOIN c.kyThiMonThi k " +
           "WHERE k.kyThi.id = :kyThiId " +
           "GROUP BY gv.id, gv.maGv, gv.hoTen " +
           "ORDER BY COUNT(p) DESC")
    List<com.truong.quanlykythi.dto.GiamThiThongKeDTO> countCaThiByGiangVienInKyThi(@Param("kyThiId") Long kyThiId);

    @Query("SELECT new com.truong.quanlykythi.dto.GiamThiThongKeDTO(gv.maGv, gv.hoTen, COUNT(p)) " +
           "FROM PhanCongCoiThi p JOIN p.giangVien gv " +
           "GROUP BY gv.id, gv.maGv, gv.hoTen " +
           "ORDER BY COUNT(p) DESC")
    List<com.truong.quanlykythi.dto.GiamThiThongKeDTO> countCaThiByGiangVienToanHeThong();


    List<PhanCongCoiThi> findByGiangVienMaGv(@Param("maGv") String maGv);

    List<PhanCongCoiThi> findByCaThiId(Long caThiId);
    List<PhanCongCoiThi> findByCaThiIdAndPhongThiId(Long caThiId, Long phongThiId);

    @Query("SELECT p FROM PhanCongCoiThi p WHERE p.giangVien.id = :giangVienId ORDER BY p.caThi.kyThiMonThi.ngayThi DESC")
    List<PhanCongCoiThi> findByGiangVienIdOrderByCaThiKyThiMonThiNgayThiDesc(@Param("giangVienId") Long giangVienId);
}
