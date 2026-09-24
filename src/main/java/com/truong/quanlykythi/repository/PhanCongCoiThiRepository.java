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

    // =====================================================================
    // Báo cáo tổng quan nhiều năm (TongQuan5NamService). khoaId lọc theo khoa của GIẢNG VIÊN.
    // =====================================================================

    /** Mỗi dòng: [kyThiId, trangThai phân công, số lượt]. */
    @Query("SELECT k.kyThi.id, p.trangThai, COUNT(p) "
         + "FROM PhanCongCoiThi p JOIN p.caThi c JOIN c.kyThiMonThi k JOIN p.giangVien gv "
         + "WHERE k.kyThi.id IN :kyThiIds "
         + "AND (:khoaId IS NULL OR gv.khoa.id = :khoaId) "
         + "GROUP BY k.kyThi.id, p.trangThai")
    List<Object[]> thongKePhanCongTheoKyThi(@Param("kyThiIds") java.util.Collection<Long> kyThiIds,
                                            @Param("khoaId") Long khoaId);

    /** Số giảng viên DUY NHẤT có tham gia coi thi trong tập kỳ thi cho trước. */
    @Query("SELECT COUNT(DISTINCT gv.id) "
         + "FROM PhanCongCoiThi p JOIN p.caThi c JOIN c.kyThiMonThi k JOIN p.giangVien gv "
         + "WHERE k.kyThi.id IN :kyThiIds "
         + "AND (:khoaId IS NULL OR gv.khoa.id = :khoaId)")
    long demGiangVienDuyNhat(@Param("kyThiIds") java.util.Collection<Long> kyThiIds,
                             @Param("khoaId") Long khoaId);

    /** Mỗi dòng: [giangVienId, maGv, hoTen, số lượt coi thi], giảm dần. Truyền Pageable để lấy Top N. */
    @Query("SELECT gv.id, gv.maGv, gv.hoTen, COUNT(p) "
         + "FROM PhanCongCoiThi p JOIN p.caThi c JOIN c.kyThiMonThi k JOIN p.giangVien gv "
         + "WHERE k.kyThi.id IN :kyThiIds "
         + "AND (:khoaId IS NULL OR gv.khoa.id = :khoaId) "
         + "GROUP BY gv.id, gv.maGv, gv.hoTen "
         + "ORDER BY COUNT(p) DESC, gv.hoTen ASC")
    List<Object[]> topGiangVienCoiThi(@Param("kyThiIds") java.util.Collection<Long> kyThiIds,
                                      @Param("khoaId") Long khoaId,
                                      org.springframework.data.domain.Pageable pageable);
}
