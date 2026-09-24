package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.QuanLyTaiKhoanDTO;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.service.KhoaService;
import com.truong.quanlykythi.service.TaiKhoanService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Vẫn nằm dưới /admin/** theo đúng phạm vi còn lại của ADMIN sau đợt mở rộng: phân quyền
 * tài khoản + quản lý hệ thống (mục 1.2 ke-hoach-mo-rong-dot-2.md). Route
 * nghiệp vụ kỳ thi đã chuyển hết sang /quan-ly/** (xem các controller khác).
 */
@Controller
@RequestMapping("/admin/tai-khoan")
public class TaiKhoanController {

    private static final Logger log = LoggerFactory.getLogger(TaiKhoanController.class);

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;
    private final TaiKhoanService taiKhoanService;
    private final KhoaService khoaService;

    public TaiKhoanController(NguoiDungRepository nguoiDungRepository, PasswordEncoder passwordEncoder,
                               TaiKhoanService taiKhoanService, KhoaService khoaService) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.passwordEncoder = passwordEncoder;
        this.taiKhoanService = taiKhoanService;
        this.khoaService = khoaService;
    }

    // ===================== Danh sách + CRUD tài khoản =====================

    @GetMapping
    public String list(@RequestParam(required = false) NguoiDung.VaiTro vaiTro,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<NguoiDung> taiKhoanPage = vaiTro != null
                ? taiKhoanService.findByVaiTro(vaiTro, pageable)
                : taiKhoanService.findAll(pageable);

        model.addAttribute("taiKhoanPage", taiKhoanPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("vaiTroLoc", vaiTro);
        model.addAttribute("khoaList", khoaService.findAll());
        model.addAttribute("chucVuList", NguoiDung.ChucVuQuanLy.values());
        if (!model.containsAttribute("quanLyDTO")) {
            model.addAttribute("quanLyDTO", new QuanLyTaiKhoanDTO());
        }
        return "admin/tai-khoan/list";
    }

    @PostMapping
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Tạo tài khoản Quản lý")
    public String create(@Valid @ModelAttribute("quanLyDTO") QuanLyTaiKhoanDTO dto, BindingResult result,
                          RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.quanLyDTO", result);
            redirectAttributes.addFlashAttribute("quanLyDTO", dto);
            return "redirect:/admin/tai-khoan";
        }
        try {
            NguoiDung nd = taiKhoanService.saveQuanLy(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đã tạo tài khoản Quản lý: " + nd.getHoTen());
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai TaiKhoanController.create", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/admin/tai-khoan";
    }

    @PutMapping("/{id}")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Cập nhật tài khoản Quản lý")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("quanLyDTO") QuanLyTaiKhoanDTO dto,
                          BindingResult result, RedirectAttributes redirectAttributes) {
        dto.setId(id);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.quanLyDTO", result);
            redirectAttributes.addFlashAttribute("quanLyDTO", dto);
            redirectAttributes.addFlashAttribute("showEditId", id);
            return "redirect:/admin/tai-khoan";
        }
        try {
            taiKhoanService.saveQuanLy(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật tài khoản.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai TaiKhoanController.update", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/admin/tai-khoan";
    }

    @PostMapping("/{id}/khoa-mo-khoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Khoá/Mở khoá tài khoản")
    public String toggleKichHoat(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            NguoiDung nd = taiKhoanService.toggleKichHoat(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    nd.isKichHoat() ? "Đã mở khoá tài khoản." : "Đã khoá tài khoản.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai TaiKhoanController.toggleKichHoat", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/admin/tai-khoan";
    }

    @PostMapping("/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Xóa tài khoản")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            taiKhoanService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xoá tài khoản.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai TaiKhoanController.delete", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/admin/tai-khoan";
    }

    // ===================== Đổi mật khẩu (giữ nguyên, không đổi) =====================

    @GetMapping("/doi-mat-khau")
    public String doiMatKhauForm(Model model) {
        return "admin/tai-khoan/doi-mat-khau";
    }

    @PostMapping("/doi-mat-khau")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Đổi mật khẩu quản trị viên")
    public String doiMatKhauSubmit(@RequestParam("matKhauCu") String matKhauCu,
                                   @RequestParam("matKhauMoi") String matKhauMoi,
                                   @RequestParam("xacNhanMatKhau") String xacNhanMatKhau,
                                   RedirectAttributes redirectAttributes) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        NguoiDung user = nguoiDungRepository.findByEmail(email).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy thông tin tài khoản!");
            return "redirect:/admin/tai-khoan/doi-mat-khau";
        }

        if (!passwordEncoder.matches(matKhauCu, user.getMatKhau())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu cũ không chính xác!");
            return "redirect:/admin/tai-khoan/doi-mat-khau";
        }

        // Yêu cầu độ mạnh mật khẩu: tối thiểu 8 ký tự, có ít nhất 1 chữ hoa và 1 chữ số.
        if (matKhauMoi == null || !matKhauMoi.matches("^(?=.*[A-Z])(?=.*\\d).{8,}$")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Mật khẩu mới phải có ít nhất 8 ký tự, gồm ít nhất 1 chữ hoa và 1 chữ số!");
            return "redirect:/admin/tai-khoan/doi-mat-khau";
        }

        if (!matKhauMoi.equals(xacNhanMatKhau)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Xác nhận mật khẩu không khớp!");
            return "redirect:/admin/tai-khoan/doi-mat-khau";
        }

        user.setMatKhau(passwordEncoder.encode(matKhauMoi));
        nguoiDungRepository.save(user);

        redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
        return "redirect:/admin/tai-khoan/doi-mat-khau";
    }
}
