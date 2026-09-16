package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import com.truong.quanlykythi.service.ExportExcelService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.util.List;

@Controller
public class ExportController {

    private final ExportExcelService exportExcelService;
    private final CaThiRepository caThiRepository;
    private final ThiSinhRepository thiSinhRepository;

    public ExportController(ExportExcelService exportExcelService,
                            CaThiRepository caThiRepository,
                            ThiSinhRepository thiSinhRepository) {
        this.exportExcelService = exportExcelService;
        this.caThiRepository = caThiRepository;
        this.thiSinhRepository = thiSinhRepository;
    }

    @GetMapping("/quan-ly/ca-thi/{id}/xuat/danh-sach-phong")
    public ResponseEntity<Resource> exportDanhSachPhong(@PathVariable Long id) {
        try {
            byte[] data = exportExcelService.exportDanhSachPhong(id);
            ByteArrayResource resource = new ByteArrayResource(data);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Danh_Sach_Phong_Thi_Ca_" + id + ".xlsx\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .contentLength(data.length)
                    .body(resource);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi xuất file Excel", e);
        }
    }

    @GetMapping("/quan-ly/ky-thi/{id}/xuat/phan-cong-coi-thi")
    public ResponseEntity<Resource> exportPhanCongCoiThi(@PathVariable Long id) {
        try {
            byte[] data = exportExcelService.exportPhanCongGiamThi(id);
            ByteArrayResource resource = new ByteArrayResource(data);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Phan_Cong_Giam_Thi_KyThi_" + id + ".xlsx\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .contentLength(data.length)
                    .body(resource);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi xuất file Excel", e);
        }
    }

    @GetMapping("/quan-ly/ca-thi/{id}/xuat/giay-bao-thi")
    public String xuatGiayBaoThiHtml(@PathVariable Long id, Model model) {
        CaThi caThi = caThiRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy Ca thi"));
        
        List<ThiSinh> dsThiSinh = thiSinhRepository.findByCaThiId(id);
        
        model.addAttribute("dsThiSinh", dsThiSinh);
        model.addAttribute("caThi", caThi);
        
        // Trả về view HTML đơn giản để in trực tiếp từ trình duyệt
        return "quan-ly/tra-cuu/giay-bao-thi";
    }
}

