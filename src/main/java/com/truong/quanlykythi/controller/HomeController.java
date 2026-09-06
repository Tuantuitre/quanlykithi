package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.repository.KyThiRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final KyThiRepository kyThiRepository;

    public HomeController(KyThiRepository kyThiRepository) {
        this.kyThiRepository = kyThiRepository;
    }

    @GetMapping({"/", "/admin"})
    public String index(Authentication authentication) {
        if (authentication != null) {
            for (GrantedAuthority auth : authentication.getAuthorities()) {
                if (auth.getAuthority().equals("ROLE_ADMIN")) {
                    return "redirect:/admin/dashboard";
                } else if (auth.getAuthority().equals("ROLE_GIANG_VIEN")) {
                    return "redirect:/giang-vien/dashboard";
                }
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        long tongSoKyThi = kyThiRepository.count();
        long dangToChuc = kyThiRepository.countByTrangThai(KyThi.TrangThai.DANG_TO_CHUC);
        long banNhap = kyThiRepository.countByTrangThai(KyThi.TrangThai.NHAP);
        
        model.addAttribute("tongKyThi", tongSoKyThi);
        model.addAttribute("dangToChuc", dangToChuc);
        model.addAttribute("nhap", banNhap);
        model.addAttribute("kyThiGanDay", kyThiRepository.findTop5ByOrderByCreatedAtDesc());
        
        return "admin/dashboard";
    }

    @GetMapping("/giang-vien/dashboard")
    public String gvDashboard() {
        return "giangvien/dashboard";
    }
}
