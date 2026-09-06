package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.dto.GiangVienDTO;
import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.service.GiangVienService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/giang-vien")
public class GiangVienController {

    private final GiangVienService giangVienService;
    private final NguoiDungRepository nguoiDungRepository;

    public GiangVienController(GiangVienService giangVienService, NguoiDungRepository nguoiDungRepository) {
        this.giangVienService = giangVienService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @GetMapping
    public String listGiangVien(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<GiangVien> giangVienPage = giangVienService.findAll(pageable);
        
        List<NguoiDung> taiKhoanGiangVienList = nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.GIANG_VIEN);
        
        model.addAttribute("giangVienPage", giangVienPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("taiKhoanList", taiKhoanGiangVienList);
        
        if (!model.containsAttribute("giangVienDTO")) {
            model.addAttribute("giangVienDTO", new GiangVienDTO());
        }
        
        return "admin/giang-vien/list";
    }

    @PostMapping
    public String createGiangVien(@Valid @ModelAttribute("giangVienDTO") GiangVienDTO dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.giangVienDTO", result);
            redirectAttributes.addFlashAttribute("giangVienDTO", dto);
            return "redirect:/admin/giang-vien";
        }
        try {
            giangVienService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm giảng viên thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("giangVienDTO", dto);
        }
        return "redirect:/admin/giang-vien";
    }

    @PutMapping("/{id}")
    public String updateGiangVien(@PathVariable Long id,
                                 @Valid @ModelAttribute("giangVienDTO") GiangVienDTO dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        dto.setId(id);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.giangVienDTO", result);
            redirectAttributes.addFlashAttribute("giangVienDTO", dto);
            redirectAttributes.addFlashAttribute("showEditModalId", id);
            return "redirect:/admin/giang-vien";
        }
        try {
            giangVienService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật giảng viên thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("giangVienDTO", dto);
            redirectAttributes.addFlashAttribute("showEditModalId", id);
        }
        return "redirect:/admin/giang-vien";
    }

    @PostMapping("/{id}/xoa")
    public String deleteGiangVien(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            giangVienService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xoá giảng viên thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/giang-vien";
    }
}
