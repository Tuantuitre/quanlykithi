package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.dto.ThiSinhDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.service.CaThiService;
import com.truong.quanlykythi.service.ThiSinhService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.truong.quanlykythi.service.ThongBaoService;
import com.truong.quanlykythi.entity.ThongBao;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ThiSinhController {

    private final ThiSinhService thiSinhService;
    private ThongBaoService thongBaoService;
    private final CaThiService caThiService;

    public ThiSinhController(ThiSinhService thiSinhService, CaThiService caThiService) {
        this.thiSinhService = thiSinhService;
        this.caThiService = caThiService;
    }

    // =====================================================================
    // GET /admin/ca-thi/{caThiId}/thi-sinh — danh sách thí sinh + form thêm
    // =====================================================================
    @GetMapping("/admin/ca-thi/{caThiId}/thi-sinh")
    public String listThiSinh(@PathVariable Long caThiId,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(required = false) Long editId,
                              Model model) {
        CaThi caThi = caThiService.findById(caThiId);
        Pageable pageable = PageRequest.of(page, 20, Sort.by("hoTen").ascending());
        Page<ThiSinh> thiSinhPage = thiSinhService.findByCaThiId(caThiId, pageable);
        List<CaThiPhongThi> phongDaGan = caThiService.findPhongThiOfCaThi(caThiId);

        model.addAttribute("caThi", caThi);
        model.addAttribute("thiSinhPage", thiSinhPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("phongDaGan", phongDaGan);
        model.addAttribute("activeMenu", "ky-thi");

        // Form thêm mới
        if (!model.containsAttribute("formDTO")) {
            model.addAttribute("formDTO", new ThiSinhDTO());
        }

        // Nếu có editId thì load thí sinh cần sửa
        if (editId != null) {
            ThiSinh ts = thiSinhService.findById(editId);
            ThiSinhDTO editDTO = new ThiSinhDTO();
            editDTO.setId(ts.getId());
            editDTO.setMaSv(ts.getMaSv());
            editDTO.setHoTen(ts.getHoTen());
            editDTO.setNgaySinh(ts.getNgaySinh());
            editDTO.setLop(ts.getLop());
            editDTO.setTrangThai(ts.getTrangThai().name());
            editDTO.setLyDoCamThi(ts.getLyDoCamThi());
            editDTO.setPhongThiId(ts.getPhongThi() != null ? ts.getPhongThi().getId() : null);
            model.addAttribute("editDTO", editDTO);
        }

        return "admin/thi-sinh/list";
    }

    // =====================================================================
    // POST /admin/ca-thi/{caThiId}/thi-sinh — thêm thí sinh
    // =====================================================================
    @PostMapping("/admin/ca-thi/{caThiId}/thi-sinh")
    public String themThiSinh(@PathVariable Long caThiId,
                              @Valid @ModelAttribute("formDTO") ThiSinhDTO formDTO,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.formDTO", result);
            redirectAttributes.addFlashAttribute("formDTO", formDTO);
            return "redirect:/admin/ca-thi/" + caThiId + "/thi-sinh";
        }
        try {
            thiSinhService.them(caThiId, formDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm thí sinh thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/ca-thi/" + caThiId + "/thi-sinh";
    }

    // =====================================================================
    // POST /admin/thi-sinh/{id}/sua — cập nhật thí sinh (dùng POST hidden PUT)
    // =====================================================================
    @PostMapping("/admin/thi-sinh/{id}/sua")
    public String suaThiSinh(@PathVariable Long id,
                             @Valid @ModelAttribute("editDTO") ThiSinhDTO editDTO,
                             BindingResult result,
                             @RequestParam Long caThiId,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại.");
            return "redirect:/admin/ca-thi/" + caThiId + "/thi-sinh?editId=" + id;
        }
        try {
            editDTO.setId(id);
            thiSinhService.sua(id, editDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thí sinh thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/ca-thi/" + caThiId + "/thi-sinh";
    }

    // =====================================================================
    // POST /admin/thi-sinh/{id}/xoa — xoá thí sinh
    // =====================================================================
    @PostMapping("/admin/thi-sinh/{id}/xoa")
    public String xoaThiSinh(@PathVariable Long id,
                             @RequestParam Long caThiId,
                             RedirectAttributes redirectAttributes) {
        try {
            thiSinhService.xoa(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xoá thí sinh thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/ca-thi/" + caThiId + "/thi-sinh";
    }
    // =====================================================================
    // GET /admin/thi-sinh - Danh sách tất cả thí sinh (Global)
    // =====================================================================
    @GetMapping("/admin/thi-sinh")
    public String listAllThiSinh(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 50, Sort.by("hoTen").ascending());
        Page<ThiSinh> thiSinhPage = thiSinhService.findAll(pageable);
        
        model.addAttribute("thiSinhPage", thiSinhPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("activeMenu", "thi-sinh");
        model.addAttribute("caThiList", caThiService.findAll());
        
        return "admin/thi-sinh/all-list";
    }

    // =====================================================================
    // POST /admin/thi-sinh/auto-assign - Tự động xếp phòng
    // =====================================================================
    @PostMapping("/admin/thi-sinh/auto-assign")
    public String autoAssign(RedirectAttributes redirectAttributes) {
        try {
            int count = thiSinhService.autoAssignRooms();
            redirectAttributes.addFlashAttribute("successMessage", "Đã tự động xếp phòng thành công cho " + count + " thí sinh!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/thi-sinh";
    }
}

