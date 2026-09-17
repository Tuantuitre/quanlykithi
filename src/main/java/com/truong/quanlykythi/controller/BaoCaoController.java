package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.KyThiRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import com.truong.quanlykythi.service.ExportDataService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/quan-ly/bao-cao")
public class BaoCaoController {

    private final ExportDataService exportDataService;
    private final CaThiRepository caThiRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final PhongThiRepository phongThiRepository;
    private final KyThiRepository kyThiRepository;

    public BaoCaoController(ExportDataService exportDataService,
                            CaThiRepository caThiRepository,
                            CaThiPhongThiRepository caThiPhongThiRepository,
                            PhongThiRepository phongThiRepository,
                            KyThiRepository kyThiRepository) {
        this.exportDataService = exportDataService;
        this.caThiRepository = caThiRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.phongThiRepository = phongThiRepository;
        this.kyThiRepository = kyThiRepository;
    }

    @GetMapping
    public String index(Model model) {
        // Sắp xếp theo THỜI GIAN THỰC TẾ của kỳ thi (ngày bắt đầu) mới nhất trước, giống
        // quy ước sắp xếp chuẩn dùng ở "Danh sách kỳ thi" (KyThiService.SAP_XEP_MAC_DINH)
        // — trước đây sắp theo id giảm dần nên thứ tự không theo thời gian, gây rối.
        model.addAttribute("kyThiList", kyThiRepository.findAll(
                org.springframework.data.domain.Sort.by(
                        org.springframework.data.domain.Sort.Order.desc("ngayBatDau"),
                        org.springframework.data.domain.Sort.Order.desc("id"))));
        model.addAttribute("activeMenu", "bao-cao");
        return "quan-ly/bao-cao/index";
    }
    
    @GetMapping("/ky-thi/{kyThiId}/ca-thi")
    @ResponseBody
    public List<CaThiDTO> getCaThiByKyThi(@PathVariable Long kyThiId) {
        return caThiRepository.findByKyThiMonThiKyThiId(kyThiId).stream()
                .map(ct -> new CaThiDTO(ct.getId(), "Ca " + ct.getId() + " - " + ct.getKyThiMonThi().getMonThi().getTenMon() + " (" + ct.getKyThiMonThi().getNgayThi() + ")"))
                .collect(Collectors.toList());
    }

    @GetMapping("/{caThiId}/phong-thi")
    @ResponseBody
    public List<PhongThiDTO> getPhongThiByCaThi(@PathVariable Long caThiId) {
        return caThiPhongThiRepository.findByCaThiId(caThiId).stream()
                .map(ctpt -> new PhongThiDTO(ctpt.getPhongThi().getId(), ctpt.getPhongThi().getTenPhong()))
                .collect(Collectors.toList());
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportFile(
            @RequestParam Long caThiId,
            @RequestParam Long phongThiId,
            @RequestParam String format,
            RedirectAttributes redirectAttributes) {

        try {
            CaThi caThi = caThiRepository.findById(caThiId)
                    .orElseThrow(() -> new IllegalArgumentException("Ca thi khong ton tai"));
            PhongThi phongThi = phongThiRepository.findById(phongThiId)
                    .orElseThrow(() -> new IllegalArgumentException("Phong thi khong ton tai"));

            byte[] data = null;
            String filename = "BaoCao_" + caThi.getId() + "_" + phongThi.getTenPhong();
            String contentType = "";

            if ("excel".equalsIgnoreCase(format)) {
                data = exportDataService.exportExcel(caThi, phongThi);
                filename += ".xlsx";
                contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            } else if ("word".equalsIgnoreCase(format)) {
                data = exportDataService.exportWord(caThi, phongThi);
                filename += ".docx";
                contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            } else if ("pdf".equalsIgnoreCase(format)) {
                data = exportDataService.exportPDF(caThi, phongThi);
                filename += ".pdf";
                contentType = "application/pdf";
            } else {
                throw new IllegalArgumentException("Dinh dang khong ho tro: " + format);
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(data);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }
    
    public static class CaThiDTO {
        public Long id;
        public String label;
        public CaThiDTO(Long id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    public static class PhongThiDTO {
        public Long id;
        public String tenPhong;
        public PhongThiDTO(Long id, String tenPhong) {
            this.id = id;
            this.tenPhong = tenPhong;
        }
    }
}
