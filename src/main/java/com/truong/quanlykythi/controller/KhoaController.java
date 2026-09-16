package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.KhoaDTO;
import com.truong.quanlykythi.dto.KhoaHocDTO;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.KhoaHoc;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.service.KhoaHocService;
import com.truong.quanlykythi.service.KhoaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Quản lý Khoa (đơn vị đào tạo) và Khóa học (cohort thí sinh) — mục 2.2/2.4
 * ke-hoach-mo-rong-dot-2.md. Dữ liệu Khoa dùng làm dropdown cho Giảng viên/Thí sinh;
 * làm trước các mục khác vì chúng phụ thuộc vào Khoa.
 */
@Controller
@RequestMapping("/quan-ly/khoa")
public class KhoaController {

    private final KhoaService khoaService;
    private final KhoaHocService khoaHocService;

    public KhoaController(KhoaService khoaService, KhoaHocService khoaHocService) {
        this.khoaService = khoaService;
        this.khoaHocService = khoaHocService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("khoaList", khoaService.findAll());
        model.addAttribute("khoaHocList", khoaHocService.findAll());
        if (!model.containsAttribute("khoaDTO")) {
            model.addAttribute("khoaDTO", new KhoaDTO());
        }
        if (!model.containsAttribute("khoaHocDTO")) {
            model.addAttribute("khoaHocDTO", new KhoaHocDTO());
        }
        return "quan-ly/khoa/list";
    }

    // ===================== Khoa =====================

    @PostMapping
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Tạo khoa")
    public String create(@Valid @ModelAttribute("khoaDTO") KhoaDTO dto, BindingResult result,
                          RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.khoaDTO", result);
            redirectAttributes.addFlashAttribute("khoaDTO", dto);
            return "redirect:/quan-ly/khoa";
        }
        try {
            Khoa khoa = khoaService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đã tạo khoa: " + khoa.getTenKhoa());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/quan-ly/khoa";
    }

    @PutMapping("/{id}")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Cập nhật khoa")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("khoaDTO") KhoaDTO dto,
                          BindingResult result, RedirectAttributes redirectAttributes) {
        dto.setId(id);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.khoaDTO", result);
            redirectAttributes.addFlashAttribute("khoaDTO", dto);
            redirectAttributes.addFlashAttribute("showEditKhoaId", id);
            return "redirect:/quan-ly/khoa";
        }
        try {
            khoaService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật khoa.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/quan-ly/khoa";
    }

    @PostMapping("/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa khoa")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            khoaService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa khoa.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/quan-ly/khoa";
    }

    // ===================== Khóa học =====================

    @PostMapping("/khoa-hoc")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Tạo khóa học")
    public String createKhoaHoc(@Valid @ModelAttribute("khoaHocDTO") KhoaHocDTO dto, BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.khoaHocDTO", result);
            redirectAttributes.addFlashAttribute("khoaHocDTO", dto);
            return "redirect:/quan-ly/khoa";
        }
        try {
            KhoaHoc khoaHoc = khoaHocService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đã tạo khóa học: " + khoaHoc.getTenKhoaHoc());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/quan-ly/khoa";
    }

    @PutMapping("/khoa-hoc/{id}")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Cập nhật khóa học")
    public String updateKhoaHoc(@PathVariable Long id, @Valid @ModelAttribute("khoaHocDTO") KhoaHocDTO dto,
                                 BindingResult result, RedirectAttributes redirectAttributes) {
        dto.setId(id);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.khoaHocDTO", result);
            redirectAttributes.addFlashAttribute("khoaHocDTO", dto);
            redirectAttributes.addFlashAttribute("showEditKhoaHocId", id);
            return "redirect:/quan-ly/khoa";
        }
        try {
            khoaHocService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật khóa học.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/quan-ly/khoa";
    }

    @PostMapping("/khoa-hoc/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa khóa học")
    public String deleteKhoaHoc(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            khoaHocService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa khóa học.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/quan-ly/khoa";
    }
}
