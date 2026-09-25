package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.ThiSinh;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import java.util.List;

@Repository
public interface ThiSinhRepository extends JpaRepository<ThiSinh, Long> {

    Page<ThiSinh> findByCaThiId(Long caThiId, Pageable pageable);
    
    List<ThiSinh> findByCaThiId(Long caThiId);

    // Danh sách "đang quản lý" cho màn Quản lý Tất cả Thí sinh: chỉ những lượt đăng ký
    // thuộc ca thi CHƯA đóng (chưa HOAN_THANH) — tức hiện tại/sắp tới, không hiển thị
    // các lượt thuộc ca thi đã trôi qua/đã đóng. Sắp xếp theo ngày thi gần nhất trước.
    Page<ThiSinh> findByCaThi_TrangThaiNot(CaThi.TrangThaiCaThi trangThai, Pageable pageable);

    // Kiá»ƒm tra maSV trÃ¹ng trong cÃ¹ng 1 CaThi (quy táº¯c nghiá»‡p vá»¥ 3.5)
    @Query("SELECT t.caThi.kyThiMonThi.kyThi.id, COUNT(t), SUM(CASE WHEN t.trangThai = :trangThai THEN 1 ELSE 0 END) " +
           "FROM ThiSinh t WHERE t.caThi.kyThiMonThi.kyThi.id IN :kyThiIds " +
           "AND (:khoaId IS NULL OR t.khoa.id = :khoaId) " +
           "GROUP BY t.caThi.kyThiMonThi.kyThi.id")
    List<Object[]> thongKeThiSinhTheoKyThi(@Param("kyThiIds") List<Long> kyThiIds, 
                                           @Param("khoaId") Long khoaId, 
                                           @Param("trangThai") ThiSinh.TrangThaiThiSinh trangThai);

    @Query("SELECT t.caThi.kyThiMonThi.kyThi.id, COUNT(t) FROM ThiSinh t " +
           "WHERE t.caThi.kyThiMonThi.kyThi.id IN :kyThiIds AND t.phongThi IS NOT NULL " +
           "GROUP BY t.caThi.kyThiMonThi.kyThi.id")
    List<Object[]> thongKeThiSinhCoPhongTheoKyThi(@Param("kyThiIds") List<Long> kyThiIds);

    @Query("SELECT COUNT(DISTINCT t.maSv) FROM ThiSinh t " +
           "WHERE t.caThi.kyThiMonThi.kyThi.id IN :kyThiIds " +
           "AND (:khoaId IS NULL OR t.khoa.id = :khoaId)")
    long demThiSinhDuyNhat(@Param("kyThiIds") List<Long> kyThiIds, @Param("khoaId") Long khoaId);

    /** Mỗi dòng: [monThiId, maMon, tenMon, số lượt thí sinh], giảm dần. Truyền Pageable để lấy Top N. */
    @Query("SELECT m.id, m.maMon, m.tenMon, COUNT(t) FROM ThiSinh t " +
           "JOIN t.caThi ct JOIN ct.kyThiMonThi ktmt JOIN ktmt.monThi m " +
           "WHERE ktmt.kyThi.id IN :kyThiIds " +
           "AND (:khoaId IS NULL OR t.khoa.id = :khoaId) " +
           "GROUP BY m.id, m.maMon, m.tenMon " +
           "ORDER BY COUNT(t) DESC, m.tenMon ASC")
    List<Object[]> topMonThiTheoLuotThiSinh(@Param("kyThiIds") List<Long> kyThiIds, 
                                            @Param("khoaId") Long khoaId, 
                                            Pageable pageable);

    /**
     * Mỗi dòng: [kyThiId, khoaId, tenKhoa, số lượt thí sinh]. LEFT JOIN để thí sinh CHƯA gán khoa vẫn được đếm
     * (khoaId và tenKhoa = null -> service gom vào nhóm "Chưa xác định khoa").
     */
    @Query("SELECT ktmt.kyThi.id, k.id, k.tenKhoa, COUNT(t) FROM ThiSinh t " +
           "JOIN t.caThi ct JOIN ct.kyThiMonThi ktmt LEFT JOIN t.khoa k " +
           "WHERE ktmt.kyThi.id IN :kyThiIds " +
           "GROUP BY ktmt.kyThi.id, k.id, k.tenKhoa")
    List<Object[]> thongKeThiSinhTheoKhoa(@Param("kyThiIds") List<Long> kyThiIds);

    // ============================================

    boolean existsByCaThiIdAndMaSv(Long caThiId, String maSv);

    // Kiá»ƒm tra khi sá»­a: trá»« chÃ­nh báº£n ghi Ä‘ang sá»­a ra
    boolean existsByCaThiIdAndMaSvAndIdNot(Long caThiId, String maSv, Long id);

    long countByCaThiIdAndPhongThiIdAndIdNot(Long caThiId, Long phongThiId, Long id);

    long countByCaThiId(Long caThiId);

    long countByCaThi_KyThiMonThi_KyThi_Id(Long kyThiId);
    long countByCaThi_KyThiMonThi_KyThi_IdAndTrangThai(Long kyThiId, ThiSinh.TrangThaiThiSinh trangThai);
    List<ThiSinh> findByCaThiIdAndPhongThiIsNullOrderByHoTenAsc(Long caThiId);

    long countByCaThiIdAndPhongThiId(Long caThiId, Long phongThiId);
    List<ThiSinh> findByCaThiIdAndPhongThiIdOrderBySoThuTuPhongAsc(Long caThiId, Long phongThiId);

    // Toàn bộ lượt đăng ký dự thi (mỗi ca thi 1 dòng) của 1 mã sinh viên, mới nhất trước
    // — dùng để kiểm tra trùng ca thi và để hiển thị "lịch sử thi" của thí sinh.
    List<ThiSinh> findByMaSvOrderByCaThiIdDesc(String maSv);

    // Toàn bộ thí sinh thuộc 1 kỳ thi (qua ca_thi -> ky_thi_mon_thi -> ky_thi) — dùng khi
    // kỳ thi kết thúc để tự động dọn trạng thái xếp phòng, hoặc khi xếp phòng tự động
    // theo kỳ thi được chọn.
    List<ThiSinh> findByCaThi_KyThiMonThi_KyThi_Id(Long kyThiId);

    // Xem lịch sử thi theo kỳ thi (màn "Lịch sử thi" trong Quản lý thí sinh)
    Page<ThiSinh> findByCaThi_KyThiMonThi_KyThi_IdOrderByHoTenAsc(Long kyThiId, Pageable pageable);

    long countByKhoaId(Long khoaId);

    long countByKhoaHocId(Long khoaHocId);

    // "lop" không còn là cột persistent (đã chuyển sang lopRef.tenLop - chuẩn hoá 3NF
    // giai đoạn 2, xem docs/05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md) nên Spring Data
    // không tự suy ra được query từ tên phương thức nữa -> viết @Query tường minh,
    // GIỮ NGUYÊN tên/chữ ký phương thức để LopService.java (chỗ gọi duy nhất) không
    // cần sửa.
    @org.springframework.data.jpa.repository.Query(
            "SELECT COUNT(t) FROM ThiSinh t WHERE t.lopRef.tenLop = :lop")
    long countByLop(@org.springframework.data.repository.query.Param("lop") String lop);

    // =====================================================================
    // Tìm kiếm/lọc cho màn "Quản lý Tất cả Thí sinh": kết hợp bộ lọc trạng thái ca thi
    // (chỉ hiện ca thi đang quản lý — chưa HOAN_THANH) với tìm kiếm theo từ khoá
    // (Mã SV hoặc Họ tên), lọc theo Lớp (chứa) và theo Khoa (đúng khoa). Mọi tham số lọc
    // đều tuỳ chọn — truyền null/rỗng để bỏ qua điều kiện đó.
    // =====================================================================
    // LEFT JOIN t.lopRef (thay vì path ngầm định t.lopRef.tenLop) là bắt buộc: t.lopRef
    // có thể NULL (lop_id nullable) - path ngầm định trên quan hệ nullable sinh ra INNER
    // JOIN, sẽ loại hẳn các thí sinh chưa xác định được lớp khỏi kết quả kể cả khi không
    // lọc theo lớp -> khác hành vi so với cột "lop" chuỗi cũ (thí sinh lop=NULL vẫn hiện
    // ra khi bộ lọc :lop để trống). LEFT JOIN giữ đúng hành vi cũ.
    @org.springframework.data.jpa.repository.Query(
            "SELECT t FROM ThiSinh t LEFT JOIN t.lopRef lr WHERE t.caThi.trangThai <> :trangThaiLoaiTru "
          + "AND (:keyword IS NULL OR :keyword = '' "
          + "     OR LOWER(t.maSv) LIKE LOWER(CONCAT('%', :keyword, '%')) "
          + "     OR LOWER(t.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
          + "AND (:lop IS NULL OR :lop = '' OR LOWER(lr.tenLop) LIKE LOWER(CONCAT('%', :lop, '%'))) "
          + "AND (:khoaId IS NULL OR t.khoa.id = :khoaId)")
    Page<ThiSinh> timKiemDangQuanLy(
            @org.springframework.data.repository.query.Param("trangThaiLoaiTru") CaThi.TrangThaiCaThi trangThaiLoaiTru,
            @org.springframework.data.repository.query.Param("keyword") String keyword,
            @org.springframework.data.repository.query.Param("lop") String lop,
            @org.springframework.data.repository.query.Param("khoaId") Long khoaId,
            Pageable pageable);
}
