package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.repository.KyThiMonThiRepository;
import com.truong.quanlykythi.service.CaThiService;
import com.truong.quanlykythi.service.PhongThiService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.truong.quanlykythi.service.ThongBaoService;
import com.truong.quanlykythi.entity.ThongBao;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalTime;
import java.util.List;

@Controller
public class CaThiController {

    private static final Logger log = LoggerFactory.getLogger(CaThiController.class);

    private final CaThiService caThiService;
    @org.springframework.beans.factory.annotation.Autowired
    private ThongBaoService thongBaoService;
    private final PhongThiService phongThiService;
    private final KyThiMonThiRepository kyThiMonThiRepository;

    public CaThiController(CaThiService caThiService,
                           PhongThiService phongThiService,
                           KyThiMonThiRepository kyThiMonThiRepository) {
        this.caThiService = caThiService;
        this.phongThiService = phongThiService;
        this.kyThiMonThiRepository = kyThiMonThiRepository;
    }

    
    // ===================== LỊCH THI TỔNG THỂ =====================
    @GetMapping("/quan-ly/ca-thi/all")
    public String listAllCaThi(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size, Model model) {
        org.springframework.data.domain.Page<CaThi> caThiPage = caThiService.findAll(org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "kyThiMonThi.ngayThi")));
        model.addAttribute("caThiPage", caThiPage);
        model.addAttribute("activeMenu", "lich-thi-tong-the");
        return "quan-ly/ca-thi/all-list";
    }

    // ===================== CA THI (thuộc KyThiMonThi) =====================

    /**
     * GET /quan-ly/ky-thi-mon-thi/{id}/ca-thi
     * Xem danh sách ca thi + form tạo mới
     */
    @GetMapping("/quan-ly/ky-thi-mon-thi/{kyThiMonThiId}/ca-thi")
    public String listCaThi(@PathVariable Long kyThiMonThiId, Model model) {
        // Đồng bộ trạng thái Hoàn thành theo thời gian thực tế trước khi hiển thị,
        // để nút Sửa/Xoá bị khoá đúng ngay cả khi scheduler định kỳ chưa kịp chạy.
        caThiService.dongCacCaThiDaKetThuc();
        KyThiMonThi ktmt = kyThiMonThiRepository.findById(kyThiMonThiId)
                .orElseThrow(() -> new com.truong.quanlykythi.exception.BusinessException("KyThiMonThi không tồn tại."));
        List<CaThi> caThiList = caThiService.findByKyThiMonThiId(kyThiMonThiId);

        model.addAttribute("kyThiMonThi", ktmt);
        model.addAttribute("kyThiMonThiId", kyThiMonThiId);
        model.addAttribute("caThiList", caThiList);
        model.addAttribute("activeMenu", "ky-thi");
        return "quan-ly/ca-thi/list";
    }

    /**
     * POST /quan-ly/ky-thi-mon-thi/{id}/ca-thi
     * Tạo ca thi mới
     */
    @PostMapping("/quan-ly/ky-thi-mon-thi/{kyThiMonThiId}/ca-thi")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Tạo ca thi")
    public String createCaThi(@PathVariable Long kyThiMonThiId,
                              @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime gioBatDau,
                              @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime gioKetThuc,
                              RedirectAttributes redirectAttributes) {
        try {
            caThiService.createCaThi(kyThiMonThiId, gioBatDau, gioKetThuc);
            redirectAttributes.addFlashAttribute("successMessage", "Tạo ca thi thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai CaThiController.createCaThi", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ky-thi-mon-thi/" + kyThiMonThiId + "/ca-thi";
    }

    /**
     * POST /quan-ly/ca-thi/{id}/xoa  (hidden DELETE)
     */
    @PostMapping("/quan-ly/ca-thi/{caThiId}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa ca thi")
    public String deleteCaThi(@PathVariable Long caThiId,
                              @RequestParam Long kyThiMonThiId,
                              RedirectAttributes redirectAttributes) {
        try {
            caThiService.deleteCaThi(caThiId);
            redirectAttributes.addFlashAttribute("successMessage", "Xoá ca thi thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai CaThiController.deleteCaThi", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ky-thi-mon-thi/" + kyThiMonThiId + "/ca-thi";
    }

    /**
     * POST /quan-ly/ca-thi/{id}/chot  — Chốt hoàn thành ca thi
     */
    @PostMapping("/quan-ly/ca-thi/{caThiId}/chot")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Chốt hoàn thành ca thi")
    public String chotCaThi(@PathVariable Long caThiId,
                            @RequestParam Long kyThiMonThiId,
                            RedirectAttributes redirectAttributes) {
        try {
            CaThi caThi = caThiService.findById(caThiId);
            caThi.setTrangThai(CaThi.TrangThaiCaThi.HOAN_THANH);
            caThiService.save(caThi);
            redirectAttributes.addFlashAttribute("successMessage", "Đã chốt hoàn thành ca thi!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai CaThiController.chotCaThi", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ky-thi-mon-thi/" + kyThiMonThiId + "/ca-thi";
    }

    /**
     * GET /quan-ly/ca-thi/{id}/chi-tiet — Xem chi tiết ca thi
     */
    @GetMapping("/quan-ly/ca-thi/{caThiId}/chi-tiet")
    public String chiTietCaThi(@PathVariable Long caThiId, Model model) {
        CaThi caThi = caThiService.findById(caThiId);
        List<com.truong.quanlykythi.entity.ThiSinh> dsThiSinh = caThiService.getThiSinhByCaThi(caThiId);

        long soBinhThuong = dsThiSinh.stream()
            .filter(ts -> ts.getTrangThai() == com.truong.quanlykythi.entity.ThiSinh.TrangThaiThiSinh.BINH_THUONG)
            .count();
        long soCamThi = dsThiSinh.stream()
            .filter(ts -> ts.getTrangThai() == com.truong.quanlykythi.entity.ThiSinh.TrangThaiThiSinh.CAM_THI)
            .count();

        model.addAttribute("caThi", caThi);
        model.addAttribute("dsThiSinh", dsThiSinh);
        model.addAttribute("soBinhThuong", soBinhThuong);
        model.addAttribute("soCamThi", soCamThi);
        model.addAttribute("activeMenu", "ky-thi");
        return "quan-ly/ca-thi/chi-tiet";
    }

    // ===================== PHONG THI CỦA CA THI =====================

    /**
     * GET /quan-ly/ca-thi/{id}/phong-thi
     * Cấu hình phòng thi cho ca thi
     */
    @GetMapping("/quan-ly/ca-thi/{caThiId}/phong-thi")
    public String phongThiConfig(@PathVariable Long caThiId, Model model) {
        caThiService.dongCacCaThiDaKetThuc();
        CaThi caThi = caThiService.findById(caThiId);
        List<CaThiPhongThi> daGan = caThiService.findPhongThiOfCaThi(caThiId);
        List<PhongThi> tatCaPhong = phongThiService.findAll();

        model.addAttribute("caThi", caThi);
        model.addAttribute("daGan", daGan);
        model.addAttribute("tatCaPhong", tatCaPhong);
        model.addAttribute("activeMenu", "ky-thi");
        return "quan-ly/ca-thi/phong-config";
    }

    /**
     * POST /quan-ly/ca-thi/{id}/phong-thi
     * Gán phòng thi vào ca thi
     */
    @PostMapping("/quan-ly/ca-thi/{caThiId}/phong-thi")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Gán phòng thi vào ca thi")
    public String ganPhong(@PathVariable Long caThiId,
                           @RequestParam Long phongThiId,
                           RedirectAttributes redirectAttributes) {
        try {
            caThiService.ganPhongThi(caThiId, phongThiId);
            redirectAttributes.addFlashAttribute("successMessage", "Gán phòng thi thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai CaThiController.ganPhong", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ca-thi/" + caThiId + "/phong-thi";
    }

    /**
     * POST /quan-ly/ca-thi/{id}/phong-thi/{ctptId}/xoa
     * Gỡ phòng thi khỏi ca thi
     */
    @PostMapping("/quan-ly/ca-thi/{caThiId}/phong-thi/{ctptId}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Gỡ phòng thi khỏi ca thi")
    public String goPhong(@PathVariable Long caThiId,
                          @PathVariable Long ctptId,
                          RedirectAttributes redirectAttributes) {
        try {
            caThiService.goPhongThi(ctptId);
            redirectAttributes.addFlashAttribute("successMessage", "Gỡ phòng thi thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai CaThiController.goPhong", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ca-thi/" + caThiId + "/phong-thi";
    }
}
