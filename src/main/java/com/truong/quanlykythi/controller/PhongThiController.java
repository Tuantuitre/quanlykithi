package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.PhongThiDTO;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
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
import com.truong.quanlykythi.service.ThongBaoService;
import com.truong.quanlykythi.entity.ThongBao;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/quan-ly/phong-thi")
public class PhongThiController {

    private static final Logger log = LoggerFactory.getLogger(PhongThiController.class);

    private final PhongThiService phongThiService;
    @org.springframework.beans.factory.annotation.Autowired
    private ThongBaoService thongBaoService;

    public PhongThiController(PhongThiService phongThiService, ThongBaoService thongBaoService) {
        this.thongBaoService = thongBaoService;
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
        
        return "quan-ly/phong-thi/list";
    }

    @PostMapping
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Tạo phòng thi")
    public String createPhongThi(@Valid @ModelAttribute("phongThiDTO") PhongThiDTO dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.phongThiDTO", result);
            redirectAttributes.addFlashAttribute("phongThiDTO", dto);
            return "redirect:/quan-ly/phong-thi";
        }
        try {
            phongThiService.save(dto);
            thongBaoService.taoThongBaoChoAdmin("Quan ly phong thi", "Da cap nhat phong thi: " + dto.getTenPhong(), ThongBao.LoaiThongBao.HOAT_DONG_CRUD);
            redirectAttributes.addFlashAttribute("successMessage", "Thao tac thanh cong!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai PhongThiController.createPhongThi", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/phong-thi";
    }

    @PutMapping("/{id}")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Cập nhật phòng thi")
    public String updatePhongThi(@PathVariable Long id,
                                 @Valid @ModelAttribute("phongThiDTO") PhongThiDTO dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        dto.setId(id);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.phongThiDTO", result);
            redirectAttributes.addFlashAttribute("phongThiDTO", dto);
            redirectAttributes.addFlashAttribute("showEditModalId", id);
            return "redirect:/quan-ly/phong-thi";
        }
        try {
            phongThiService.save(dto);
            thongBaoService.taoThongBaoChoAdmin("Quan ly phong thi", "Da cap nhat phong thi: " + dto.getTenPhong(), ThongBao.LoaiThongBao.HOAT_DONG_CRUD);
            redirectAttributes.addFlashAttribute("successMessage", "Thao tac thanh cong!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai PhongThiController.updatePhongThi", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/phong-thi";
    }

    @PostMapping("/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa phòng thi")
    public String deletePhongThi(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            phongThiService.delete(id);
            thongBaoService.taoThongBaoChoAdmin("Quan ly phong thi", "Da xoa ID: " + id, ThongBao.LoaiThongBao.HOAT_DONG_CRUD);
            redirectAttributes.addFlashAttribute("successMessage", "Thao tac thanh cong!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai PhongThiController.deletePhongThi", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/phong-thi";
    }
}
