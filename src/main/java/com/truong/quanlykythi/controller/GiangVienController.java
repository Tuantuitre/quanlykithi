package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.GiangVienDTO;
import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.MonThiRepository;
import com.truong.quanlykythi.service.GiangVienService;
import com.truong.quanlykythi.service.KhoaService;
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

import java.util.List;

@Controller
@RequestMapping("/quan-ly/giang-vien")
public class GiangVienController {

    private final GiangVienService giangVienService;
    @org.springframework.beans.factory.annotation.Autowired
    private ThongBaoService thongBaoService;
    private final NguoiDungRepository nguoiDungRepository;
    private final KhoaService khoaService;
    // Bổ sung: danh sách môn thi để đổi ô "Môn giảng dạy chính" từ nhập tay tự do sang
    // dropdown chọn sẵn - ngăn gõ sai chính tả ngay từ giao diện (trước đây gõ sai vẫn
    // "lưu thành công" và âm thầm làm sai tính năng loại trừ xung đột lợi ích; sau khi
    // thêm ràng buộc chuẩn hoá 3NF, gõ sai giờ bị chặn rõ ràng - dropdown giúp người dùng
    // không còn gặp lỗi này nữa vì không thể gõ sai được nữa).
    private final MonThiRepository monThiRepository;

    public GiangVienController(GiangVienService giangVienService, NguoiDungRepository nguoiDungRepository,
                                KhoaService khoaService, MonThiRepository monThiRepository) {
        this.giangVienService = giangVienService;
        this.nguoiDungRepository = nguoiDungRepository;
        this.khoaService = khoaService;
        this.monThiRepository = monThiRepository;
    }

    @GetMapping
    public String listGiangVien(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<GiangVien> giangVienPage = giangVienService.findAll(pageable);
        
        List<NguoiDung> taiKhoanGiangVienList = nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.GIANG_VIEN);
        
        model.addAttribute("giangVienPage", giangVienPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("taiKhoanList", taiKhoanGiangVienList);
        model.addAttribute("khoaList", khoaService.findAll());
        model.addAttribute("monThiList", monThiRepository.findAll());
        
        if (!model.containsAttribute("giangVienDTO")) {
            model.addAttribute("giangVienDTO", new GiangVienDTO());
        }
        
        return "quan-ly/giang-vien/list";
    }

    @PostMapping
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Thêm giảng viên")
    public String createGiangVien(@Valid @ModelAttribute("giangVienDTO") GiangVienDTO dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.giangVienDTO", result);
            redirectAttributes.addFlashAttribute("giangVienDTO", dto);
            return "redirect:/quan-ly/giang-vien";
        }
        try {
            giangVienService.save(dto);
            thongBaoService.taoThongBaoChoAdmin("Quan ly giang vien", "Da cap nhat ho so: " + dto.getMaGv(), ThongBao.LoaiThongBao.HOAT_DONG_CRUD);
            redirectAttributes.addFlashAttribute("successMessage", "Thao tac thanh cong!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("giangVienDTO", dto);
        }
        return "redirect:/quan-ly/giang-vien";
    }

    @PutMapping("/{id}")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Cập nhật giảng viên")
    public String updateGiangVien(@PathVariable Long id,
                                 @Valid @ModelAttribute("giangVienDTO") GiangVienDTO dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        dto.setId(id);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.giangVienDTO", result);
            redirectAttributes.addFlashAttribute("giangVienDTO", dto);
            redirectAttributes.addFlashAttribute("showEditModalId", id);
            return "redirect:/quan-ly/giang-vien";
        }
        try {
            giangVienService.save(dto);
            thongBaoService.taoThongBaoChoAdmin("Quan ly giang vien", "Da cap nhat ho so: " + dto.getMaGv(), ThongBao.LoaiThongBao.HOAT_DONG_CRUD);
            redirectAttributes.addFlashAttribute("successMessage", "Thao tac thanh cong!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("giangVienDTO", dto);
            redirectAttributes.addFlashAttribute("showEditModalId", id);
        }
        return "redirect:/quan-ly/giang-vien";
    }

    @PostMapping("/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa giảng viên")
    public String deleteGiangVien(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            giangVienService.deleteById(id);
            thongBaoService.taoThongBaoChoAdmin("Quan ly giang vien", "Da xoa giang vien ID: " + id, ThongBao.LoaiThongBao.HOAT_DONG_CRUD);
            redirectAttributes.addFlashAttribute("successMessage", "Thao tac thanh cong!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/quan-ly/giang-vien";
    }
}

