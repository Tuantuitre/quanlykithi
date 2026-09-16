package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.service.NhatKyHeThongService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Màn "Quản lý hệ thống" — thay thế cho mục "Import & Xếp phòng" (đã gỡ bỏ, vì tính năng
 * import/xếp phòng nay nằm hẳn trong từng Ca thi). Cho phép Admin tra soát toàn bộ nhật ký
 * hoạt động của hệ thống, lọc theo 3 loại: Đăng nhập, Hành vi Giảng viên, Hành vi Admin.
 */
@Controller
@RequestMapping("/admin/nhat-ky-he-thong")
public class NhatKyHeThongController {

    private final NhatKyHeThongService nhatKyHeThongService;
    private final NguoiDungRepository nguoiDungRepository;

    public NhatKyHeThongController(NhatKyHeThongService nhatKyHeThongService, NguoiDungRepository nguoiDungRepository) {
        this.nhatKyHeThongService = nhatKyHeThongService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @GetMapping
    public String index(@RequestParam(required = false) LoaiNhatKy loai,
                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate tuNgay,
                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate denNgay,
                         @RequestParam(required = false) String keyword,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {

        LocalDateTime tuThoiDiem = (tuNgay != null) ? tuNgay.atStartOfDay() : null;
        LocalDateTime denThoiDiem = (denNgay != null) ? LocalDateTime.of(denNgay, LocalTime.of(23, 59, 59)) : null;

        Page<com.truong.quanlykythi.entity.NhatKyHeThong> nhatKyPage = nhatKyHeThongService.timKiem(
                loai, tuThoiDiem, denThoiDiem, keyword, PageRequest.of(page, 20));

        model.addAttribute("nhatKyPage", nhatKyPage);
        model.addAttribute("loai", loai);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("keyword", keyword);

        model.addAttribute("tongDangNhap", nhatKyHeThongService.demTheoLoai(LoaiNhatKy.DANG_NHAP));
        model.addAttribute("tongHanhViGiangVien", nhatKyHeThongService.demTheoLoai(LoaiNhatKy.HANH_VI_GIANG_VIEN));
        model.addAttribute("tongHanhViQuanLy", nhatKyHeThongService.demTheoLoai(LoaiNhatKy.HANH_VI_QUAN_LY));
        model.addAttribute("tongHanhViAdmin", nhatKyHeThongService.demTheoLoai(LoaiNhatKy.HANH_VI_ADMIN));
        model.addAttribute("dangNhapHomNay", nhatKyHeThongService.demTheoLoaiTuDauNgay(LoaiNhatKy.DANG_NHAP));

        // Cột "Khoa" cho các dòng nhật ký của tài khoản QUAN_LY (mục 1.3
        // ke-hoach-mo-rong-dot-2.md) — để Admin phân biệt hoạt động của từng Trưởng/Phó khoa.
        java.util.Map<String, String> khoaTheoTaiKhoan = new java.util.HashMap<>();
        for (NguoiDung nd : nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.QUAN_LY)) {
            if (nd.getKhoa() != null) {
                khoaTheoTaiKhoan.put(nd.getEmail(), nd.getKhoa().getTenKhoa());
            }
        }
        model.addAttribute("khoaTheoTaiKhoan", khoaTheoTaiKhoan);

        return "admin/nhat-ky-he-thong/index";
    }
}
