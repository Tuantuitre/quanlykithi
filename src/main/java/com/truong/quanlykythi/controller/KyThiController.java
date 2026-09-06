package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.dto.KyThiDTO;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.service.KyThiService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Controller
@RequestMapping("/admin/ky-thi")
public class KyThiController {

    private final KyThiService kyThiService;

    public KyThiController(KyThiService kyThiService) {
        this.kyThiService = kyThiService;
    }

    @GetMapping
    public String listKyThi(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<KyThi> kyThiPage = kyThiService.findAll(pageable);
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
    public String createKyThi(@Valid @ModelAttribute("kyThi") KyThiDTO kyThiDTO,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/ky-thi/form";
        }
        try {
            kyThiService.save(kyThiDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Tạo kỳ thi thành công!");
            return "redirect:/admin/ky-thi";
        } catch (Exception e) {
            result.rejectValue("globalError", "error.kyThi", e.getMessage());
            return "admin/ky-thi/form";
        }
    }

    @GetMapping("/{id}/chinh-sua")
    public String editForm(@PathVariable Long id, Model model) {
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
    }

    @PutMapping("/{id}")
    public String updateKyThi(@PathVariable Long id,
                              @Valid @ModelAttribute("kyThi") KyThiDTO kyThiDTO,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        kyThiDTO.setId(id);
        if (result.hasErrors()) {
            return "admin/ky-thi/form";
        }
        try {
            kyThiService.save(kyThiDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật kỳ thi thành công!");
            return "redirect:/admin/ky-thi";
        } catch (Exception e) {
            result.rejectValue("globalError", "error.kyThi", e.getMessage());
            return "admin/ky-thi/form";
        }
    }

    @PostMapping("/{id}/xoa")
    public String deleteKyThi(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            kyThiService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xoá kỳ thi thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/ky-thi";
    }
}
