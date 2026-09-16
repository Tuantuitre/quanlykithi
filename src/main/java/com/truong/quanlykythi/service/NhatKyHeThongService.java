package com.truong.quanlykythi.service;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.NhatKyHeThong;
import com.truong.quanlykythi.entity.NhatKyHeThong.KetQua;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.NhatKyHeThongRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Dịch vụ ghi & tra cứu Nhật ký hệ thống (xem {@link NhatKyHeThong}).
 * Việc ghi log chạy ở REQUIRES_NEW để: (1) một lỗi ở nghiệp vụ chính không kéo theo mất
 * luôn bản ghi log (log vẫn được lưu dù hành động thất bại), và (2) log không bị rollback
 * theo giao dịch của hành động đang được ghi lại.
 */
@Service
public class NhatKyHeThongService {

    private final NhatKyHeThongRepository nhatKyHeThongRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public NhatKyHeThongService(NhatKyHeThongRepository nhatKyHeThongRepository,
                                 NguoiDungRepository nguoiDungRepository) {
        this.nhatKyHeThongRepository = nhatKyHeThongRepository;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    // ===================== GHI LOG =====================

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ghi(LoaiNhatKy loai, String taiKhoan, String hanhDong, String moTa,
                     boolean thanhCong, String ghiChuLoi) {
        try {
            NhatKyHeThong.NhatKyHeThongBuilder builder = NhatKyHeThong.builder()
                    .loaiNhatKy(loai)
                    .taiKhoan(taiKhoan)
                    .hanhDong(hanhDong)
                    .moTa(moTa)
                    .ketQua(thanhCong ? KetQua.THANH_CONG : KetQua.THAT_BAI)
                    .ghiChuLoi(ghiChuLoi)
                    .diaChiIp(layDiaChiIpHienTai())
                    .thoiGian(LocalDateTime.now());

            if (taiKhoan != null) {
                Optional<NguoiDung> ndOpt = nguoiDungRepository.findByEmail(taiKhoan);
                if (ndOpt.isPresent()) {
                    NguoiDung nd = ndOpt.get();
                    builder.hoTen(nd.getHoTen());
                    builder.vaiTro(nd.getVaiTro() != null ? nd.getVaiTro().name() : null);
                }
            }

            nhatKyHeThongRepository.save(builder.build());
        } catch (Exception ex) {
            // Ghi log không được phép làm hỏng luồng nghiệp vụ chính — chỉ nuốt lỗi tại đây.
        }
    }

    /** Dùng khi đã biết sẵn tài khoản hiện tại (thường là email đang đăng nhập). */
    public void ghiHanhDongAdmin(String taiKhoan, String hanhDong, String moTa, boolean thanhCong, String ghiChuLoi) {
        ghi(LoaiNhatKy.HANH_VI_ADMIN, taiKhoan, hanhDong, moTa, thanhCong, ghiChuLoi);
    }

    public void ghiHanhDongGiangVien(String taiKhoan, String hanhDong, String moTa, boolean thanhCong, String ghiChuLoi) {
        ghi(LoaiNhatKy.HANH_VI_GIANG_VIEN, taiKhoan, hanhDong, moTa, thanhCong, ghiChuLoi);
    }

    /** Dùng khi đã biết sẵn tài khoản QUAN_LY hiện tại (thường là email đang đăng nhập). */
    public void ghiHanhDongQuanLy(String taiKhoan, String hanhDong, String moTa, boolean thanhCong, String ghiChuLoi) {
        ghi(LoaiNhatKy.HANH_VI_QUAN_LY, taiKhoan, hanhDong, moTa, thanhCong, ghiChuLoi);
    }

    public void ghiDangNhap(String taiKhoan, boolean thanhCong, String ghiChuLoi) {
        String hanhDong = thanhCong ? "Đăng nhập thành công" : "Đăng nhập thất bại";
        ghi(LoaiNhatKy.DANG_NHAP, taiKhoan, hanhDong, "Tài khoản: " + taiKhoan, thanhCong, ghiChuLoi);
    }

    public void ghiDangXuat(String taiKhoan) {
        ghi(LoaiNhatKy.DANG_NHAP, taiKhoan, "Đăng xuất", "Tài khoản: " + taiKhoan, true, null);
    }

    /** Ghi nhận một lần truy cập trái phép (HTTP 403) — xem {@link com.truong.quanlykythi.config.CustomAccessDeniedHandler}. */
    public void ghiTruyCapTraiPhep(String taiKhoan, String moTa, String ghiChuLoi) {
        ghi(LoaiNhatKy.TRUY_CAP_TRAI_PHEP, taiKhoan, "Truy cập trái phép (403)", moTa, false, ghiChuLoi);
    }

    private String layDiaChiIpHienTai() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return null;
            HttpServletRequest request = attrs.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        } catch (Exception ex) {
            return null;
        }
    }

    // ===================== TRA CỨU (màn Quản lý hệ thống) =====================

    @Transactional(readOnly = true)
    public Page<NhatKyHeThong> timKiem(LoaiNhatKy loai, LocalDateTime tuNgay, LocalDateTime denNgay,
                                        String keyword, Pageable pageable) {
        String kw = (keyword == null) ? null : keyword.trim();
        return nhatKyHeThongRepository.timKiem(loai, tuNgay, denNgay, kw, pageable);
    }

    @Transactional(readOnly = true)
    public long demTheoLoai(LoaiNhatKy loai) {
        return nhatKyHeThongRepository.countByLoaiNhatKy(loai);
    }

    @Transactional(readOnly = true)
    public long demTheoLoaiTuDauNgay(LoaiNhatKy loai) {
        LocalDateTime dauNgay = LocalDateTime.now().toLocalDate().atStartOfDay();
        return nhatKyHeThongRepository.countByLoaiNhatKyAndThoiGianAfter(loai, dauNgay);
    }
}
