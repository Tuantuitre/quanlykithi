package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.PhanCongCoiThi;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

@Controller
@RequestMapping("/giangvien")
public class GiangVienDashboardController {

    private final PhanCongCoiThiRepository phanCongCoiThiRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public GiangVienDashboardController(PhanCongCoiThiRepository phanCongCoiThiRepository, NguoiDungRepository nguoiDungRepository) {
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @GetMapping("/lich-coi-thi")
    public String xemLichCoiThi(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = "";
        if (auth.getPrincipal() instanceof UserDetails) {
            email = ((UserDetails) auth.getPrincipal()).getUsername();
        } else {
            email = auth.getPrincipal().toString();
        }

        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email).orElse(null);
        if (nguoiDung == null) {
            return "redirect:/login";
        }

        // Truy vấn phân công coi thi
        List<PhanCongCoiThi> lichCoiThi = phanCongCoiThiRepository.findByGiangVienMaGv(nguoiDung.getMaNd());

        model.addAttribute("lichCoiThi", lichCoiThi);
        model.addAttribute("giangVien", nguoiDung);
        
        return "giangvien/lich-coi-thi";
    }
}
