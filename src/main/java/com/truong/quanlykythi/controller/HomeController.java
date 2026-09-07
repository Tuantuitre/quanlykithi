package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.repository.KyThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final KyThiRepository kyThiRepository;
    private final CaThiRepository caThiRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final PhongThiRepository phongThiRepository;
    private final GiangVienRepository giangVienRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;

    public HomeController(KyThiRepository kyThiRepository, 
                          CaThiRepository caThiRepository,
                          ThiSinhRepository thiSinhRepository,
                          PhongThiRepository phongThiRepository,
                          GiangVienRepository giangVienRepository,
                          PhanCongCoiThiRepository phanCongCoiThiRepository) {
        this.kyThiRepository = kyThiRepository;
        this.caThiRepository = caThiRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.phongThiRepository = phongThiRepository;
        this.giangVienRepository = giangVienRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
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
        
        return "admin/dashboard";
    }

    @GetMapping("/giang-vien/dashboard")
    public String gvDashboard() {
        return "giangvien/dashboard";
    }
}