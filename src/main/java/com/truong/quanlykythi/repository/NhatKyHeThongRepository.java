package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.NhatKyHeThong;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface NhatKyHeThongRepository extends JpaRepository<NhatKyHeThong, Long> {

    /**
     * Tìm kiếm/lọc linh hoạt cho màn Quản lý hệ thống: theo loại nhật ký (null = tất cả),
     * khoảng thời gian (null = không giới hạn) và từ khóa (tài khoản / họ tên / hành động / mô tả).
     */
    @Query("SELECT n FROM NhatKyHeThong n WHERE " +
           "(:loai IS NULL OR n.loaiNhatKy = :loai) AND " +
           "(:tuNgay IS NULL OR n.thoiGian >= :tuNgay) AND " +
           "(:denNgay IS NULL OR n.thoiGian <= :denNgay) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "  LOWER(n.taiKhoan) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "  LOWER(n.hoTen) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "  LOWER(n.hanhDong) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "  LOWER(n.moTa) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY n.thoiGian DESC")
    Page<NhatKyHeThong> timKiem(@Param("loai") LoaiNhatKy loai,
                                @Param("tuNgay") LocalDateTime tuNgay,
                                @Param("denNgay") LocalDateTime denNgay,
                                @Param("keyword") String keyword,
                                Pageable pageable);

    long countByLoaiNhatKy(LoaiNhatKy loai);

    long countByLoaiNhatKyAndThoiGianAfter(LoaiNhatKy loai, LocalDateTime tuThoiDiem);

    long countByThoiGianAfter(LocalDateTime tuThoiDiem);

    /** Hoạt động gần đây của QUAN_LY/GIANG_VIEN — dùng cho dashboard giám sát của ADMIN. */
    java.util.List<NhatKyHeThong> findTop10ByLoaiNhatKyInOrderByThoiGianDesc(java.util.List<LoaiNhatKy> loaiList);
}
