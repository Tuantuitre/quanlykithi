package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.TongQuan5NamDTO;
import com.truong.quanlykythi.entity.NhatKyHeThong;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.service.TongQuan5NamExcelService;
import com.truong.quanlykythi.service.TongQuan5NamService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Màn hình "Tổng quan hệ thống 5 năm" dành cho QUẢN LÝ. Toàn bộ route nằm dưới {@code /quan-ly/**}
 * nên đã được SecurityConfig giới hạn {@code hasRole("QUAN_LY")} (ADMIN / GIẢNG VIÊN nhận 403).
 *
 * <p>Tham số nhận dạng chuỗi rồi tự chuẩn hoá (soNam kẹp trong [3,5]; khoaId không phải số dương thì bỏ
 * lọc) để đầu vào bất thường không bao giờ gây lỗi 500.
 */
@Controller
@RequestMapping("/quan-ly/tong-quan-5-nam")
public class TongQuan5NamController {

    private final TongQuan5NamService tongQuanService;
    private final TongQuan5NamExcelService excelService;
    private final KhoaRepository khoaRepository;

    public TongQuan5NamController(TongQuan5NamService tongQuanService,
                                  TongQuan5NamExcelService excelService,
                                  KhoaRepository khoaRepository) {
        this.tongQuanService = tongQuanService;
        this.excelService = excelService;
        this.khoaRepository = khoaRepository;
    }

    @GetMapping
    public String index(@RequestParam(name = "soNam", required = false) String soNam,
                        @RequestParam(name = "khoaId", required = false) String khoaId,
                        Model model) {
        TongQuan5NamDTO dto = tongHop(soNam, khoaId);
        model.addAttribute("tongQuan", dto);
        model.addAttribute("danhSachKhoa", khoaRepository.findAllByOrderByTenKhoaAsc());
        return "quan-ly/tong-quan-5-nam/index";
    }

    @GetMapping("/in")
    public String in(@RequestParam(name = "soNam", required = false) String soNam,
                     @RequestParam(name = "khoaId", required = false) String khoaId,
                     Model model) {
        model.addAttribute("tongQuan", tongHop(soNam, khoaId));
        model.addAttribute("ngayIn", LocalDate.now());
        return "quan-ly/tong-quan-5-nam/in";
    }

    @GetMapping("/xuat-excel")
    @GhiNhatKy(loai = NhatKyHeThong.LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xuất báo cáo tổng quan 5 năm")
    public ResponseEntity<Resource> xuatExcel(@RequestParam(name = "soNam", required = false) String soNam,
                                              @RequestParam(name = "khoaId", required = false) String khoaId) {
        try {
            byte[] data = excelService.xuat(tongHop(soNam, khoaId));
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Tong_Quan_5_Nam.xlsx\"")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .contentLength(data.length)
                    .body(new ByteArrayResource(data));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khi xuất file Excel", e);
        }
    }

    private TongQuan5NamDTO tongHop(String soNam, String khoaId) {
        return tongQuanService.tongHop(TongQuan5NamService.chuanHoaSoNam(soNam),
                TongQuan5NamService.chuanHoaKhoaId(khoaId));
    }
}
