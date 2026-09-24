package com.truong.quanlykythi.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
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

    // =====================================================================
    // Báo cáo tổng quan nhiều năm (TongQuan5NamService)
    // =====================================================================

    /** Mỗi dòng: [kyThiId, số lượt phòng được dùng, tổng sức chứa của các lượt đó]. */
    @Query("SELECT k.kyThi.id, COUNT(cp), SUM(pt.sucChua) "
         + "FROM CaThiPhongThi cp JOIN cp.caThi c JOIN c.kyThiMonThi k JOIN cp.phongThi pt "
         + "WHERE k.kyThi.id IN :kyThiIds "
         + "GROUP BY k.kyThi.id")
    List<Object[]> thongKeSucChuaTheoKyThi(@Param("kyThiIds") java.util.Collection<Long> kyThiIds);

    /** Mỗi dòng: [phongThiId, tenPhong, số lượt được dùng], giảm dần. Truyền Pageable để lấy Top N. */
    @Query("SELECT pt.id, pt.tenPhong, COUNT(cp) "
         + "FROM CaThiPhongThi cp JOIN cp.caThi c JOIN c.kyThiMonThi k JOIN cp.phongThi pt "
         + "WHERE k.kyThi.id IN :kyThiIds "
         + "GROUP BY pt.id, pt.tenPhong "
         + "ORDER BY COUNT(cp) DESC, pt.tenPhong ASC")
    List<Object[]> topPhongThiDuocDung(@Param("kyThiIds") java.util.Collection<Long> kyThiIds,
                                       org.springframework.data.domain.Pageable pageable);
}
