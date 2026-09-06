package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.dto.PhongThiDTO;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.service.PhongThiService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/phong-thi")
public class PhongThiController {

    private final PhongThiService phongThiService;

    public PhongThiController(PhongThiService phongThiService) {
        this.phongThiService = phongThiService;
    }

    @GetMapping
    public String listPhongThi(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<PhongThi> phongThiPage = phongThiService.findAll(pageable);
        
        model.addAttribute("phongThiPage", phongThiPage);
        model.addAttribute("currentPage", page);
        
        if (!model.containsAttribute("phongThiDTO")) {
            model.addAttribute("phongThiDTO", new PhongThiDTO());
        }
        
        return "admin/phong-thi/list";
    }

    @PostMapping
    public String createPhongThi(@Valid @ModelAttribute("phongThiDTO") PhongThiDTO dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.phongThiDTO", result);
            redirectAttributes.addFlashAttribute("phongThiDTO", dto);
            return "redirect:/admin/phong-thi";
        }
        try {
            phongThiService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Lưu phòng thi thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/phong-thi";
    }

    @PutMapping("/{id}")
    public String updatePhongThi(@PathVariable Long id,
                                 @Valid @ModelAttribute("phongThiDTO") PhongThiDTO dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        dto.setId(id);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.phongThiDTO", result);
            redirectAttributes.addFlashAttribute("phongThiDTO", dto);
            redirectAttributes.addFlashAttribute("showEditModalId", id);
            return "redirect:/admin/phong-thi";
        }
        try {
            phongThiService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật phòng thi thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/phong-thi";
    }

    @PostMapping("/{id}/xoa")
    public String deletePhongThi(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            phongThiService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xoá phòng thi thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/phong-thi";
    }
}
