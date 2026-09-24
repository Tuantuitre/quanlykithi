package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.ImportResultDTO;
import com.truong.quanlykythi.dto.PreviewImportResponseDTO;
import com.truong.quanlykythi.dto.ThiSinhImportDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.service.CaThiService;
import com.truong.quanlykythi.service.ExcelImportService;
import com.truong.quanlykythi.service.ImportExamOrchestratorService;
import jakarta.servlet.http.HttpSession;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ImportExcelController {

    private static final Logger log = LoggerFactory.getLogger(ImportExcelController.class);

    private final CaThiService caThiService;
    private final ExcelImportService excelImportService;
    private final ImportExamOrchestratorService orchestratorService;

    public ImportExcelController(CaThiService caThiService,
                                 ExcelImportService excelImportService,
                                 ImportExamOrchestratorService orchestratorService) {
        this.caThiService = caThiService;
        this.excelImportService = excelImportService;
        this.orchestratorService = orchestratorService;
    }


    // 1. Tải template mẫu
    @GetMapping("/quan-ly/import/mau-excel")
    public ResponseEntity<Resource> downloadTemplate() {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("DanhSachThiSinh");
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("STT");
            headerRow.createCell(1).setCellValue("Mã SV");
            headerRow.createCell(2).setCellValue("Họ và tên");
            headerRow.createCell(3).setCellValue("Ngày sinh");
            headerRow.createCell(4).setCellValue("Lớp");
            headerRow.createCell(5).setCellValue("Môn thi");
            headerRow.createCell(6).setCellValue("Khoa");
            headerRow.createCell(7).setCellValue("Khóa học");

            // Dữ liệu mẫu
            Row dataRow1 = sheet.createRow(1);
            dataRow1.createCell(0).setCellValue("1");
            dataRow1.createCell(1).setCellValue("SV005");
            dataRow1.createCell(2).setCellValue("Lê Hoàng Nam");
            dataRow1.createCell(3).setCellValue("15/02/2004");
            dataRow1.createCell(4).setCellValue("CNTT03");
            dataRow1.createCell(5).setCellValue("Cơ sở dữ liệu");
            dataRow1.createCell(6).setCellValue("CNTT");
            dataRow1.createCell(7).setCellValue("K19");

            Row dataRow2 = sheet.createRow(2);
            dataRow2.createCell(0).setCellValue("2");
            dataRow2.createCell(1).setCellValue("SV006");
            dataRow2.createCell(2).setCellValue("Phạm Thị Mai");
            dataRow2.createCell(3).setCellValue("22/04/2004");
            dataRow2.createCell(4).setCellValue("CNTT03");
            dataRow2.createCell(5).setCellValue("Cơ sở dữ liệu");
            dataRow2.createCell(6).setCellValue("CNTT");
            dataRow2.createCell(7).setCellValue("K19");

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            ByteArrayResource resource = new ByteArrayResource(baos.toByteArray());

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Mau_Import_ThiSinh.xlsx\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // 2. View upload
    @GetMapping("/quan-ly/ca-thi/{id}/import")
    public String uploadView(@PathVariable Long id, Model model, HttpSession session) {
        CaThi caThi = caThiService.findById(id);
        model.addAttribute("caThi", caThi);
        model.addAttribute("activeMenu", "ky-thi");
        // Clear session cũ nếu có
        session.removeAttribute("import_preview_" + id);
        session.removeAttribute("import_result_" + id);
        return "quan-ly/import/import-upload";
    }

    // 3. Xử lý file, Preview
    @PostMapping("/quan-ly/ca-thi/{id}/import/preview")
    public String previewImport(@PathVariable Long id, 
                                @RequestParam("file") MultipartFile file, 
                                Model model, 
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        CaThi caThi = caThiService.findById(id);
        try {
            // Validate quy trinh: Ca thi phải có phòng trước khi Import
            List<com.truong.quanlykythi.entity.CaThiPhongThi> phongDaGan = caThiService.getPhongThiByCaThi(id);
            int tongSucChua = phongDaGan.stream().mapToInt(p -> p.getPhongThi().getSucChua()).sum();
            
            if (tongSucChua == 0) {
                redirectAttributes.addFlashAttribute("errorMessage", "Cần gán ít nhất 1 phòng thi cho Ca thi trước khi import danh sách thí sinh.");
                return "redirect:/quan-ly/ca-thi/" + id + "/import";
            }

            List<ThiSinhImportDTO> list = excelImportService.readAndValidate(file, id);
            
            PreviewImportResponseDTO response = new PreviewImportResponseDTO();
            List<ThiSinhImportDTO> validList = list.stream().filter(d -> !d.isLoi()).collect(Collectors.toList());
            List<ThiSinhImportDTO> errorList = list.stream().filter(ThiSinhImportDTO::isLoi).collect(Collectors.toList());
            
            response.setDanhSachHopLe(validList);
            response.setDanhSachLoi(errorList);
            response.setTongSo(list.size());
            response.setSoLopLe(validList.size());
            response.setSoLoi(errorList.size());

            // Kiem tra suc chua
            if (validList.size() > tongSucChua) {
                model.addAttribute("warningCapacity", "Sức chứa tối đa của các phòng hiện tại là " + tongSucChua + " chỗ, nhưng bạn đang chuẩn bị Import " + validList.size() + " thí sinh. Việc này có thể dẫn đến một số thí sinh không được xếp phòng. Vui lòng cân nhắc gán thêm phòng!");
            }

            // Lưu vào session để bước tiếp theo dùng
            session.setAttribute("import_preview_" + id, response);

            model.addAttribute("caThi", caThi);
            model.addAttribute("previewData", response);
            model.addAttribute("tongSucChua", tongSucChua);
            model.addAttribute("activeMenu", "ky-thi");
            return "quan-ly/import/import-preview";
            
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi đọc file Excel: " + e.getMessage());
            return "redirect:/quan-ly/ca-thi/" + id + "/import";
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai ImportExcelController.previewImport", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
            return "redirect:/quan-ly/ca-thi/" + id + "/import";
        }
    }

    // 4. Submit từ trang preview -> Chạy Orchestrator
    @PostMapping("/quan-ly/ca-thi/{id}/import/xac-nhan")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Import danh sách thí sinh từ Excel")
    public String confirmImport(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        PreviewImportResponseDTO previewData = (PreviewImportResponseDTO) session.getAttribute("import_preview_" + id);
        if (previewData == null || previewData.getDanhSachHopLe().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Session đã hết hạn hoặc không có dữ liệu hợp lệ.");
            return "redirect:/quan-ly/ca-thi/" + id + "/import";
        }

        try {
            // Lấy danh sách hợp lệ
            List<ThiSinhImportDTO> validStudents = previewData.getDanhSachHopLe();
            
            // Xử lý toàn bộ logic
            ImportResultDTO result = orchestratorService.processImport(validStudents, id);
            
            // Xoá preview, lưu result vào session
            session.removeAttribute("import_preview_" + id);
            session.setAttribute("import_result_" + id, result);

            return "redirect:/quan-ly/ca-thi/" + id + "/import/ket-qua";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi xử lý chia phòng/gán giám thị: " + e.getMessage());
            // Quay lại preview (nhưng vì dùng POST nên redirect về GET)
            return "redirect:/quan-ly/ca-thi/" + id + "/import";
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai ImportExcelController.confirmImport", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
            // Quay lại preview (nhưng vì dùng POST nên redirect về GET)
            return "redirect:/quan-ly/ca-thi/" + id + "/import";
        }
    }

    // 5. Hiển thị kết quả
    @GetMapping("/quan-ly/ca-thi/{id}/import/ket-qua")
    public String importResult(@PathVariable Long id, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        ImportResultDTO result = (ImportResultDTO) session.getAttribute("import_result_" + id);
        if (result == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy kết quả hoặc session đã hết hạn.");
            return "redirect:/quan-ly/ca-thi/" + id + "/import";
        }

        CaThi caThi = caThiService.findById(id);
        model.addAttribute("caThi", caThi);
        model.addAttribute("result", result);
        model.addAttribute("activeMenu", "ky-thi");

        return "quan-ly/import/import-ket-qua-phong";
    }
}

