package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.KhoaDTO;
import com.truong.quanlykythi.dto.KhoaHocDTO;
import com.truong.quanlykythi.dto.LopDTO;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.KhoaHoc;
import com.truong.quanlykythi.entity.Lop;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.service.KhoaHocService;
import com.truong.quanlykythi.service.KhoaService;
import com.truong.quanlykythi.service.LopService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Quản lý Khoa (đơn vị đào tạo), Khóa học (cohort thí sinh) và Lớp (thuộc từng khoa) —
 * mục 2.2/2.4 ke-hoach-mo-rong-dot-2.md, mở rộng thêm Lớp theo yêu cầu bổ sung. Dữ liệu
 * Khoa dùng làm dropdown cho Giảng viên/Thí sinh; làm trước các mục khác vì chúng phụ
 * thuộc vào Khoa.
 */
@Controller
@RequestMapping("/quan-ly/khoa")
public class KhoaController {

    private static final Logger log = LoggerFactory.getLogger(KhoaController.class);

    private final KhoaService khoaService;
    private final KhoaHocService khoaHocService;
    private final LopService lopService;

    public KhoaController(KhoaService khoaService, KhoaHocService khoaHocService, LopService lopService) {
        this.khoaService = khoaService;
        this.khoaHocService = khoaHocService;
        this.lopService = lopService;
    }

    @GetMapping
    public String list(Model model) {
        List<Khoa> khoaList = khoaService.findAll();
        model.addAttribute("khoaList", khoaList);
        model.addAttribute("khoaHocList", khoaHocService.findAll());
        if (!model.containsAttribute("khoaDTO")) {
            model.addAttribute("khoaDTO", new KhoaDTO());
        }
        if (!model.containsAttribute("khoaHocDTO")) {
            model.addAttribute("khoaHocDTO", new KhoaHocDTO());
        }

        // Số lớp của từng khoa — hiển thị badge trên danh sách khoa + nút "Chi tiết"
        // dẫn sang trang CRUD lớp của khoa đó.
        Map<Long, Long> soLopTheoKhoa = new HashMap<>();
        for (Khoa k : khoaList) {
            soLopTheoKhoa.put(k.getId(), lopService.demSoLopTheoKhoa(k.getId()));
        }
        model.addAttribute("soLopTheoKhoa", soLopTheoKhoa);
        model.addAttribute("tongSoLop", lopService.findAll().size());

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
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.create", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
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
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.update", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/khoa";
    }

    @PostMapping("/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa khoa")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            khoaService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa khoa.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.delete", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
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
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.createKhoaHoc", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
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
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.updateKhoaHoc", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/khoa";
    }

    @PostMapping("/khoa-hoc/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa khóa học")
    public String deleteKhoaHoc(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            khoaHocService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa khóa học.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.deleteKhoaHoc", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/khoa";
    }

    // ===================== Lớp (thuộc 1 khoa cụ thể) =====================
    // Trang "Chi tiết" khoa: xem/CRUD danh sách lớp của riêng khoa đó.

    @GetMapping("/{khoaId}/lop")
    public String danhSachLop(@PathVariable Long khoaId, Model model) {
        Khoa khoa = khoaService.findById(khoaId);
        model.addAttribute("khoa", khoa);
        model.addAttribute("lopList", lopService.findByKhoaId(khoaId));
        if (!model.containsAttribute("lopDTO")) {
            LopDTO dto = new LopDTO();
            dto.setKhoaId(khoaId);
            model.addAttribute("lopDTO", dto);
        }
        return "quan-ly/khoa/lop";
    }

    @PostMapping("/{khoaId}/lop")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Tạo lớp")
    public String taoLop(@PathVariable Long khoaId, @Valid @ModelAttribute("lopDTO") LopDTO dto,
                          BindingResult result, RedirectAttributes redirectAttributes) {
        dto.setKhoaId(khoaId);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.lopDTO", result);
            redirectAttributes.addFlashAttribute("lopDTO", dto);
            return "redirect:/quan-ly/khoa/" + khoaId + "/lop";
        }
        try {
            Lop lop = lopService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đã tạo lớp: " + lop.getTenLop());
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.taoLop", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/khoa/" + khoaId + "/lop";
    }

    @PutMapping("/{khoaId}/lop/{id}")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Cập nhật lớp")
    public String suaLop(@PathVariable Long khoaId, @PathVariable Long id,
                          @Valid @ModelAttribute("lopDTO") LopDTO dto, BindingResult result,
                          RedirectAttributes redirectAttributes) {
        dto.setId(id);
        dto.setKhoaId(khoaId);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.lopDTO", result);
            redirectAttributes.addFlashAttribute("lopDTO", dto);
            redirectAttributes.addFlashAttribute("showEditLopId", id);
            return "redirect:/quan-ly/khoa/" + khoaId + "/lop";
        }
        try {
            lopService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật lớp.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.suaLop", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/khoa/" + khoaId + "/lop";
    }

    @PostMapping("/{khoaId}/lop/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa lớp")
    public String xoaLop(@PathVariable Long khoaId, @PathVariable Long id,
                          RedirectAttributes redirectAttributes) {
        try {
            lopService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa lớp.");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KhoaController.xoaLop", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/khoa/" + khoaId + "/lop";
    }
}
