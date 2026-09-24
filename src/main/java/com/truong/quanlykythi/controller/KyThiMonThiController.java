package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.KyThiMonThiFormDTO;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.MonThi;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.service.KyThiMonThiService;
import com.truong.quanlykythi.service.KyThiService;
import com.truong.quanlykythi.service.MonThiService;
import com.truong.quanlykythi.service.CaThiService;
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
@RequestMapping("/quan-ly/ky-thi/{kyThiId}/mon-thi")
public class KyThiMonThiController {

    private static final Logger log = LoggerFactory.getLogger(KyThiMonThiController.class);

    private final KyThiMonThiService kyThiMonThiService;
    private final KyThiService kyThiService;
    private final MonThiService monThiService;
    private final CaThiService caThiService;

    public KyThiMonThiController(KyThiMonThiService kyThiMonThiService,
                                 KyThiService kyThiService,
                                 MonThiService monThiService,
                                 CaThiService caThiService) {
        this.kyThiMonThiService = kyThiMonThiService;
        this.kyThiService = kyThiService;
        this.monThiService = monThiService;
        this.caThiService = caThiService;
    }

    @GetMapping
    public String listMonThiTrongKyThi(@PathVariable Long kyThiId,
                                       @RequestParam(defaultValue = "0") int page,
                                       Model model) {
        // Đồng bộ trạng thái Hoàn thành theo thời gian thực tế trước khi hiển thị,
        // để cột thao tác khoá đúng ngay cả khi scheduler định kỳ chưa kịp chạy.
        caThiService.dongCacCaThiDaKetThuc();

        KyThi kyThi = kyThiService.findById(kyThiId);
        Pageable pageable = PageRequest.of(page, 10);
        Page<KyThiMonThi> ktmtPage = kyThiMonThiService.findByKyThiId(kyThiId, pageable);
        List<MonThi> allMonThi = monThiService.findAll();

        // Với mỗi môn thi trong kỳ thi, xác định đã có ca thi nào Hoàn thành hay
        // chưa để khoá nút xoá trên giao diện (không cho xoá môn thi đã thi xong).
        java.util.Map<Long, Boolean> hoanThanhMap = new java.util.HashMap<>();
        for (KyThiMonThi ktmt : ktmtPage.getContent()) {
            hoanThanhMap.put(ktmt.getId(), kyThiMonThiService.coCaThiDaHoanThanh(ktmt.getId()));
        }

        model.addAttribute("kyThi", kyThi);
        model.addAttribute("ktmtPage", ktmtPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("allMonThi", allMonThi);
        model.addAttribute("hoanThanhMap", hoanThanhMap);

        if (!model.containsAttribute("formDTO")) {
            model.addAttribute("formDTO", new KyThiMonThiFormDTO());
        }

        return "quan-ly/mon-thi/list";
    }

    @PostMapping
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Thêm môn thi vào kỳ thi")
    public String addMonThi(@PathVariable Long kyThiId,
                            @Valid @ModelAttribute("formDTO") KyThiMonThiFormDTO formDTO,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.formDTO", result);
            redirectAttributes.addFlashAttribute("formDTO", formDTO);
            return "redirect:/quan-ly/ky-thi/" + kyThiId + "/mon-thi";
        }
        try {
            kyThiMonThiService.addMonThiToKyThi(kyThiId, formDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm môn thi thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
            redirectAttributes.addFlashAttribute("formDTO", formDTO);
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KyThiMonThiController.addMonThi", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
            redirectAttributes.addFlashAttribute("formDTO", formDTO);
        }
        return "redirect:/quan-ly/ky-thi/" + kyThiId + "/mon-thi";
    }

    @PostMapping("/{ktmtId}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa môn thi khỏi kỳ thi")
    public String deleteMonThi(@PathVariable Long kyThiId,
                               @PathVariable Long ktmtId,
                               RedirectAttributes redirectAttributes) {
        try {
            kyThiMonThiService.deleteKyThiMonThi(ktmtId);
            redirectAttributes.addFlashAttribute("successMessage", "Xoá môn thi khỏi kỳ thi thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai KyThiMonThiController.deleteMonThi", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ky-thi/" + kyThiId + "/mon-thi";
    }

    @GetMapping("/{ktmtId}/chi-tiet")
    public String chiTietMonThi(@PathVariable Long kyThiId,
                                @PathVariable Long ktmtId,
                                Model model) {
        KyThi kyThi = kyThiService.findById(kyThiId);
        KyThiMonThi ktmt = kyThiMonThiService.findById(ktmtId);
        List<CaThi> caThiList = caThiService.findByKyThiMonThiId(ktmtId);
        
        long tongCaThi = caThiList.size();
        long caThiHoanThanh = caThiList.stream().filter(c -> c.getTrangThai() != null && c.getTrangThai().name().equals("HOAN_THANH")).count();
        
        long tongThiSinh = 0;
        long soBinhThuong = 0;
        long soCamThi = 0;
        
        java.util.List<java.util.Map<String, Object>> dsCaThiStats = new java.util.ArrayList<>();
        
        for (CaThi ct : caThiList) {
            List<ThiSinh> tsList = caThiService.getThiSinhByCaThi(ct.getId());
            long total = tsList.size();
            long bt = tsList.stream().filter(t -> t.getTrangThai().name().equals("BINH_THUONG")).count();
            long ctCount = tsList.stream().filter(t -> t.getTrangThai().name().equals("CAM_THI")).count();
            
            tongThiSinh += total;
            soBinhThuong += bt;
            soCamThi += ctCount;
            
            java.util.Map<String, Object> stat = new java.util.HashMap<>();
            stat.put("caThi", ct);
            stat.put("tong", total);
            stat.put("binhThuong", bt);
            stat.put("camThi", ctCount);
            dsCaThiStats.add(stat);
        }
        
        model.addAttribute("kyThi", kyThi);
        model.addAttribute("ktmt", ktmt);
        model.addAttribute("tongCaThi", tongCaThi);
        model.addAttribute("caThiHoanThanh", caThiHoanThanh);
        model.addAttribute("tongThiSinh", tongThiSinh);
        model.addAttribute("soBinhThuong", soBinhThuong);
        model.addAttribute("soCamThi", soCamThi);
        model.addAttribute("dsCaThiStats", dsCaThiStats);
        model.addAttribute("activeMenu", "ky-thi");
        
        return "quan-ly/mon-thi/chi-tiet";
    }
}

