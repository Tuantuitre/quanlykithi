package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.dto.ThongKeKyThiDTO;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.NhatKyHeThong;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.repository.KyThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.NhatKyHeThongRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import com.truong.quanlykythi.service.ThongKeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final KyThiRepository kyThiRepository;
    private final CaThiRepository caThiRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final PhongThiRepository phongThiRepository;
    private final GiangVienRepository giangVienRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NhatKyHeThongRepository nhatKyHeThongRepository;
    private final ThongKeService thongKeService;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public HomeController(KyThiRepository kyThiRepository,
                          CaThiRepository caThiRepository,
                          ThiSinhRepository thiSinhRepository,
                          PhongThiRepository phongThiRepository,
                          GiangVienRepository giangVienRepository,
                          PhanCongCoiThiRepository phanCongCoiThiRepository,
                          NguoiDungRepository nguoiDungRepository,
                          NhatKyHeThongRepository nhatKyHeThongRepository,
                          ThongKeService thongKeService,
                          org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.kyThiRepository = kyThiRepository;
        this.caThiRepository = caThiRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.phongThiRepository = phongThiRepository;
        this.giangVienRepository = giangVienRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.nhatKyHeThongRepository = nhatKyHeThongRepository;
        this.thongKeService = thongKeService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping({"/", "/admin"})
    public String index(Authentication authentication) {
        if (authentication != null) {
            for (GrantedAuthority auth : authentication.getAuthorities()) {
                if (auth.getAuthority().equals("ROLE_ADMIN")) {
                    return "redirect:/admin/dashboard";
                } else if (auth.getAuthority().equals("ROLE_QUAN_LY")) {
                    return "redirect:/quan-ly/dashboard";
                } else if (auth.getAuthority().equals("ROLE_GIANG_VIEN")) {
                    return "redirect:/giang-vien";
                }
            }
        }
        return "redirect:/login";
    }

    /**
     * Bàn làm việc nghiệp vụ của Quản lý (Trưởng khoa/Phó khoa) — nội dung này TRƯỚC ĐÂY
     * là /admin/dashboard, chuyển nguyên vẹn sang đây theo mục 1.2 ke-hoach-mo-rong-dot-2.md
     * ("tách phần dashboard nghiệp vụ ra khỏi phần admin giám sát").
     */
    @GetMapping({"/quan-ly", "/quan-ly/dashboard"})
    public String quanLyDashboard(@RequestParam(required = false) Long kyThiId, Model model) {
        long tongSoKyThi = kyThiRepository.count();
        // Đếm theo trạng thái THỰC TẾ (KyThi.getTrangThaiThucTe(), tính theo ngày
        // bắt đầu/kết thúc), KHÔNG dùng countByTrangThai() đếm thẳng cột trangThai
        // thô trong CSDL. Cột thô là giá trị Quản lý chọn tay nên có thể lệch với
        // thực tế (VD: kỳ thi đã qua ngày kết thúc nhưng cột trangThai vẫn đang là
        // DANG_TO_CHUC/NHAP do dữ liệu cũ trước khi có kiểm tra ở KyThiService) —
        // nếu đếm thẳng sẽ khiến trang chủ báo sai số kỳ thi "Đang tổ chức"/"Nháp".
        List<KyThi.TrangThai> danhSachTrangThaiThucTe = kyThiRepository.findAll().stream()
                .map(KyThi::getTrangThaiThucTe)
                .collect(Collectors.toList());
        long dangToChuc = danhSachTrangThaiThucTe.stream()
                .filter(tt -> tt == KyThi.TrangThai.DANG_TO_CHUC)
                .count();
        long banNhap = danhSachTrangThaiThucTe.stream()
                .filter(tt -> tt == KyThi.TrangThai.NHAP)
                .count();

        long tongCaThi = caThiRepository.count();
        long tongThiSinh = thiSinhRepository.count();
        long tongPhongThi = phongThiRepository.count();
        long tongGiangVien = giangVienRepository.count();
        long tongPhanCong = phanCongCoiThiRepository.count();

        model.addAttribute("tongKyThi", tongSoKyThi);
        model.addAttribute("dangToChuc", dangToChuc);
        model.addAttribute("nhap", banNhap);
        model.addAttribute("kyThiGanDay", kyThiRepository.findTop5ByOrderByCreatedAtDesc());

        model.addAttribute("tongCaThi", tongCaThi);
        model.addAttribute("tongThiSinh", tongThiSinh);
        model.addAttribute("tongPhongThi", tongPhongThi);
        model.addAttribute("tongGiangVien", tongGiangVien);
        model.addAttribute("tongPhanCong", tongPhanCong);

        // ---- Báo cáo thống kê ngay trên Dashboard ----
        // Kỳ thi được chọn qua bộ lọc trên Dashboard; nếu chưa chọn thì mặc định lấy
        // kỳ thi MỚI NHẤT THEO THỜI GIAN THỰC TẾ (ngày bắt đầu gần đây nhất) — KHÔNG
        // lấy theo thời điểm tạo bản ghi (createdAt), vì kỳ thi có thể được tạo trước/sau
        // thời điểm diễn ra thực tế của nó, gây chọn nhầm học kỳ mặc định.
        Optional<KyThi> kyThiChon = (kyThiId != null)
                ? kyThiRepository.findById(kyThiId)
                : kyThiRepository.findFirstByOrderByNgayBatDauDesc();

        if (kyThiChon.isPresent()) {
            ThongKeKyThiDTO thongKe = thongKeService.xayDungThongKe(kyThiChon.get());
            model.addAttribute("thongKe", thongKe);
            model.addAttribute("kyThiDangChon", kyThiChon.get());
        }

        return "quan-ly/dashboard";
    }

    /**
     * Bảng giám sát của Admin — sau đợt mở rộng, Admin không còn CRUD nghiệp vụ kỳ thi
     * (đã chuyển hết sang QUAN_LY), chỉ còn phân quyền tài khoản + giám sát hệ thống
     * (mục 1.2 ke-hoach-mo-rong-dot-2.md). Không còn số liệu kỳ thi/thí sinh/phòng thi
     * chi tiết ở đây — số đó thuộc dashboard /quan-ly.
     */
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("tongAdmin", nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.ADMIN).size());
        model.addAttribute("tongQuanLy", nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.QUAN_LY).size());
        model.addAttribute("tongGiangVien", nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.GIANG_VIEN).size());
        model.addAttribute("tongSinhVien", nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.SINH_VIEN).size());

        List<NhatKyHeThong> hoatDongGanDay = nhatKyHeThongRepository.findTop10ByLoaiNhatKyInOrderByThoiGianDesc(
                Arrays.asList(NhatKyHeThong.LoaiNhatKy.HANH_VI_QUAN_LY, NhatKyHeThong.LoaiNhatKy.HANH_VI_GIANG_VIEN));
        model.addAttribute("hoatDongGanDay", hoatDongGanDay);

        return "admin/dashboard";
    }

    // ===================== Đổi mật khẩu cho tài khoản QUAN_LY =====================
    // Cùng mẫu với /giang-vien/doi-mat-khau (GiangVienDashboardController) và
    // /admin/tai-khoan/doi-mat-khau (TaiKhoanController) — mỗi vai trò tự đổi mật khẩu
    // của chính mình.

    @GetMapping("/quan-ly/doi-mat-khau")
    public String quanLyDoiMatKhauForm() {
        return "quan-ly/doi-mat-khau";
    }

    @org.springframework.web.bind.annotation.PostMapping("/quan-ly/doi-mat-khau")
    @com.truong.quanlykythi.aop.GhiNhatKy(loai = NhatKyHeThong.LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Đổi mật khẩu")
    public String quanLyDoiMatKhauSubmit(@RequestParam("matKhauCu") String matKhauCu,
                                          @RequestParam("matKhauMoi") String matKhauMoi,
                                          @RequestParam("xacNhanMatKhau") String xacNhanMatKhau,
                                          org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        NguoiDung user = nguoiDungRepository.findByEmail(email).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy thông tin tài khoản!");
            return "redirect:/quan-ly/doi-mat-khau";
        }
        if (!passwordEncoder.matches(matKhauCu, user.getMatKhau())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu cũ không chính xác!");
            return "redirect:/quan-ly/doi-mat-khau";
        }
        if (matKhauMoi == null || !matKhauMoi.matches("^(?=.*[A-Z])(?=.*\\d).{8,}$")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Mật khẩu mới phải có ít nhất 8 ký tự, gồm ít nhất 1 chữ hoa và 1 chữ số!");
            return "redirect:/quan-ly/doi-mat-khau";
        }
        if (!matKhauMoi.equals(xacNhanMatKhau)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Xác nhận mật khẩu không khớp!");
            return "redirect:/quan-ly/doi-mat-khau";
        }

        user.setMatKhau(passwordEncoder.encode(matKhauMoi));
        nguoiDungRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
        return "redirect:/quan-ly/doi-mat-khau";
    }
}
