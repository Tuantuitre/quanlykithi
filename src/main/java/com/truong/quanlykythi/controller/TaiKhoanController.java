package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tai-khoan")
public class TaiKhoanController {

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;

    public TaiKhoanController(NguoiDungRepository nguoiDungRepository, PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.passwordEncoder = passwordEncoder;
    }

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
