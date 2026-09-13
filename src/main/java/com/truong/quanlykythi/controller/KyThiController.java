package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.KyThiDTO;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.service.KyThiService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.truong.quanlykythi.service.ThongBaoService;
import com.truong.quanlykythi.entity.ThongBao;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Controller
@RequestMapping("/admin/ky-thi")
public class KyThiController {

    private final KyThiService kyThiService;
    @org.springframework.beans.factory.annotation.Autowired
    private ThongBaoService thongBaoService;

    public KyThiController(KyThiService kyThiService, ThongBaoService thongBaoService) {
        this.thongBaoService = thongBaoService;
        this.kyThiService = kyThiService;
    }

    @GetMapping
    public String listKyThi(@RequestParam(defaultValue = "0") int page, 
                            @RequestParam(required = false) String keyword,
                            Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<KyThi> kyThiPage;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            kyThiPage = kyThiService.search(keyword, pageable);
            model.addAttribute("keyword", keyword);
        } else {
            kyThiPage = kyThiService.findAll(pageable);
        }
        
        model.addAttribute("kyThiPage", kyThiPage);
        model.addAttribute("currentPage", page);
        return "admin/ky-thi/list";
    }

    @GetMapping("/tao-moi")
    public String createForm(Model model) {
        model.addAttribute("kyThi", new KyThiDTO());
        return "admin/ky-thi/form";
    }

    @PostMapping
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Tạo/Cập nhật kỳ thi")
    public String createKyThi(@Valid @ModelAttribute("kyThi") KyThiDTO kyThiDTO,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/ky-thi/form";
        }
        try {
            kyThiService.save(kyThiDTO);
            redirectAttributes.addFlashAttribute("successMsg", "Lưu kỳ thi thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/ky-thi";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            KyThi kyThi = kyThiService.findById(id);
            KyThiDTO dto = new KyThiDTO();
            dto.setId(kyThi.getId());
            dto.setTenKyThi(kyThi.getTenKyThi());
            dto.setNgayBatDau(kyThi.getNgayBatDau());
            dto.setNgayKetThuc(kyThi.getNgayKetThuc());
            dto.setMoTa(kyThi.getMoTa());
            dto.setTrangThai(kyThi.getTrangThai());
            
            model.addAttribute("kyThi", dto);
            return "admin/ky-thi/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Không tìm thấy kỳ thi!");
            return "redirect:/admin/ky-thi";
        }
    }

    @GetMapping("/{id}/delete")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Xóa kỳ thi")
    public String deleteKyThi(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            kyThiService.deleteById(id);
            thongBaoService.taoThongBaoChoAdmin("Quan ly ky thi", "Da xoa ky thi ID: " + id, ThongBao.LoaiThongBao.HOAT_DONG_CRUD);
            redirectAttributes.addFlashAttribute("successMsg", "Xoa ky thi thanh cong!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể xóa kỳ thi đang có dữ liệu liên quan!");
        }
        return "redirect:/admin/ky-thi";
    }
}