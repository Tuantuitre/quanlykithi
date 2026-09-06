package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.PhanCongCoiThi;
import com.truong.quanlykythi.entity.PhanCongCoiThi.VaiTroGiamThi;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.service.PhanCongCoiThiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class PhanCongCoiThiController {

    private final PhanCongCoiThiService phanCongCoiThiService;
    private final CaThiRepository caThiRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final GiangVienRepository giangVienRepository;

    public PhanCongCoiThiController(PhanCongCoiThiService phanCongCoiThiService,
                                    CaThiRepository caThiRepository,
                                    CaThiPhongThiRepository caThiPhongThiRepository,
                                    GiangVienRepository giangVienRepository) {
        this.phanCongCoiThiService = phanCongCoiThiService;
        this.caThiRepository = caThiRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.giangVienRepository = giangVienRepository;
    }

    @GetMapping("/ca-thi/{caThiId}/phan-cong")
    public String showPhanCongForm(@PathVariable Long caThiId, Model model) {
        CaThi caThi = caThiRepository.findById(caThiId)
                .orElseThrow(() -> new IllegalArgumentException("Ca thi khong ton tai"));

        List<CaThiPhongThi> danhSachPhong = caThiPhongThiRepository.findByCaThiId(caThiId);
        List<PhanCongCoiThi> danhSachPhanCong = phanCongCoiThiService.getPhanCongByCaThi(caThiId);

        model.addAttribute("caThi", caThi);
        model.addAttribute("danhSachPhong", danhSachPhong);
        model.addAttribute("danhSachPhanCong", danhSachPhanCong);
        model.addAttribute("giangVienList", giangVienRepository.findAll());
        model.addAttribute("vaiTroList", VaiTroGiamThi.values());
        model.addAttribute("activeMenu", "ky-thi");

        return "admin/phan-cong/form";
    }

    @PostMapping("/ca-thi/{caThiId}/phan-cong")
    public String savePhanCong(@PathVariable Long caThiId,
                               @RequestParam Long phongThiId,
                               @RequestParam Long giangVienId,
                               @RequestParam VaiTroGiamThi vaiTro,
                               RedirectAttributes redirectAttributes) {
        try {
            phanCongCoiThiService.savePhanCong(caThiId, phongThiId, giangVienId, vaiTro);
            redirectAttributes.addFlashAttribute("successMessage", "Đã phân công giảng viên thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi phân công: " + e.getMessage());
        }
        return "redirect:/admin/ca-thi/" + caThiId + "/phan-cong";
    }

    @PostMapping("/phan-cong/{id}/delete")
    public String deletePhanCong(@PathVariable Long id, @RequestParam Long caThiId, RedirectAttributes redirectAttributes) {
        try {
            phanCongCoiThiService.deletePhanCong(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã gỡ phân công giảng viên!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi xoá: " + e.getMessage());
        }
        return "redirect:/admin/ca-thi/" + caThiId + "/phan-cong";
    }
}
