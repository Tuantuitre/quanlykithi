package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.CaThi;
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

    // Danh sách "đang quản lý" cho màn Quản lý Tất cả Thí sinh: chỉ những lượt đăng ký
    // thuộc ca thi CHƯA đóng (chưa HOAN_THANH) — tức hiện tại/sắp tới, không hiển thị
    // các lượt thuộc ca thi đã trôi qua/đã đóng. Sắp xếp theo ngày thi gần nhất trước.
    Page<ThiSinh> findByCaThi_TrangThaiNot(CaThi.TrangThaiCaThi trangThai, Pageable pageable);

    // Kiá»ƒm tra maSV trÃ¹ng trong cÃ¹ng 1 CaThi (quy táº¯c nghiá»‡p vá»¥ 3.5)
    boolean existsByCaThiIdAndMaSv(Long caThiId, String maSv);

    // Kiá»ƒm tra khi sá»­a: trá»« chÃ­nh báº£n ghi Ä‘ang sá»­a ra
    boolean existsByCaThiIdAndMaSvAndIdNot(Long caThiId, String maSv, Long id);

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

    long countByLop(String lop);

    // =====================================================================
    // Tìm kiếm/lọc cho màn "Quản lý Tất cả Thí sinh": kết hợp bộ lọc trạng thái ca thi
    // (chỉ hiện ca thi đang quản lý — chưa HOAN_THANH) với tìm kiếm theo từ khoá
    // (Mã SV hoặc Họ tên), lọc theo Lớp (chứa) và theo Khoa (đúng khoa). Mọi tham số lọc
    // đều tuỳ chọn — truyền null/rỗng để bỏ qua điều kiện đó.
    // =====================================================================
    @org.springframework.data.jpa.repository.Query(
            "SELECT t FROM ThiSinh t WHERE t.caThi.trangThai <> :trangThaiLoaiTru "
          + "AND (:keyword IS NULL OR :keyword = '' "
          + "     OR LOWER(t.maSv) LIKE LOWER(CONCAT('%', :keyword, '%')) "
          + "     OR LOWER(t.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
          + "AND (:lop IS NULL OR :lop = '' OR LOWER(t.lop) LIKE LOWER(CONCAT('%', :lop, '%'))) "
          + "AND (:khoaId IS NULL OR t.khoa.id = :khoaId)")
    Page<ThiSinh> timKiemDangQuanLy(
            @org.springframework.data.repository.query.Param("trangThaiLoaiTru") CaThi.TrangThaiCaThi trangThaiLoaiTru,
            @org.springframework.data.repository.query.Param("keyword") String keyword,
            @org.springframework.data.repository.query.Param("lop") String lop,
            @org.springframework.data.repository.query.Param("khoaId") Long khoaId,
            Pageable pageable);
}
