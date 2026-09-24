package com.truong.quanlykythi.repository;

import java.util.Collection;
import com.truong.quanlykythi.entity.CaThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface CaThiRepository extends JpaRepository<CaThi, Long> {

    List<CaThi> findByKyThiMonThiId(Long kyThiMonThiId);

    // Kiểm tra trùng giờ trên cùng một phòng: phòng đó đã được gán vào ca thi nào cùng ngày và giao giờ?
    @Query("""
        SELECT COUNT(ctpt) > 0
        FROM CaThiPhongThi ctpt
        WHERE ctpt.phongThi.id = :phongThiId
          AND ctpt.caThi.kyThiMonThi.ngayThi = (
              SELECT ktmt.ngayThi FROM KyThiMonThi ktmt WHERE ktmt.id = :kyThiMonThiId
          )
          AND ctpt.caThi.id <> :excludeCaThiId
          AND ctpt.caThi.gioBatDau < :gioKetThuc
          AND ctpt.caThi.gioKetThuc > :gioBatDau
        """)
    boolean isPhongTrungGio(@Param("phongThiId") Long phongThiId,
                            @Param("kyThiMonThiId") Long kyThiMonThiId,
                            @Param("excludeCaThiId") Long excludeCaThiId,
                            @Param("gioBatDau") LocalTime gioBatDau,
                            @Param("gioKetThuc") LocalTime gioKetThuc);
                            
    long countByKyThiMonThiKyThiId(Long kyThiId);
    long countByKyThiMonThiKyThiIdAndTrangThai(Long kyThiId, CaThi.TrangThaiCaThi trangThai);

    List<CaThi> findByKyThiMonThiKyThiId(Long kyThiId);

    // Toàn bộ ca thi chưa được đánh dấu HOAN_THANH trong CSDL — dùng để rà soát và
    // ép đóng (set HOAN_THANH) các ca thi đã trôi qua thời gian thực tế, tránh tình
    // trạng CSDL lưu một trạng thái còn logic hiển thị/tính toán lại nói khác đi.
    List<CaThi> findByTrangThaiNot(CaThi.TrangThaiCaThi trangThai);

    // Dùng cho màn "Phân công giám thị tổng thể" khi đã chọn 1 kỳ thi cụ thể.
    org.springframework.data.domain.Page<CaThi> findByKyThiMonThiKyThiId(Long kyThiId, org.springframework.data.domain.Pageable pageable);

    // =====================================================================
    // Báo cáo tổng quan nhiều năm (TongQuan5NamService) — GROUP BY theo kỳ thi, KHÔNG lặp N+1.
    // Trả List<Object[]> để không phụ thuộc kiểu số (Long/Integer) mà Hibernate trả về cho SUM/COUNT.
    // =====================================================================

    /**
     * Mỗi dòng: [kyThiId, tổng ca thi, số ca ĐÃ DIỄN RA]. Ca đã diễn ra = đã đánh dấu HOAN_THANH
     * hoặc ngày thi đã qua (không tin hoàn toàn cột trạng thái tĩnh).
     */
    @Query("SELECT ktmt.kyThi.id, COUNT(ct), "
         + "SUM(CASE WHEN ct.trangThai = :hoanThanh OR ktmt.ngayThi < :homNay THEN 1 ELSE 0 END) "
         + "FROM CaThi ct JOIN ct.kyThiMonThi ktmt "
         + "WHERE ktmt.kyThi.id IN :kyThiIds "
         + "GROUP BY ktmt.kyThi.id")
    List<Object[]> thongKeCaThiTheoKyThi(@Param("kyThiIds") java.util.Collection<Long> kyThiIds,
                                         @Param("hoanThanh") CaThi.TrangThaiCaThi hoanThanh,
                                         @Param("homNay") java.time.LocalDate homNay);
}
