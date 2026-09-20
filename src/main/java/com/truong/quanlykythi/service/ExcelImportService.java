package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.ThiSinhImportDTO;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.KhoaHoc;
import com.truong.quanlykythi.repository.KhoaHocRepository;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ExcelImportService {

    private final ThiSinhRepository thiSinhRepository;
    private final KhoaRepository khoaRepository;
    private final KhoaHocRepository khoaHocRepository;

    public ExcelImportService(ThiSinhRepository thiSinhRepository, KhoaRepository khoaRepository,
                               KhoaHocRepository khoaHocRepository) {
        this.thiSinhRepository = thiSinhRepository;
        this.khoaRepository = khoaRepository;
        this.khoaHocRepository = khoaHocRepository;
    }

    public List<ThiSinhImportDTO> readAndValidate(MultipartFile file, Long caThiId) throws Exception {
        List<ThiSinhImportDTO> list = new ArrayList<>();
        Set<String> maSvSet = new HashSet<>();

        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // Bỏ qua dòng header (dòng 0)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                ThiSinhImportDTO dto = new ThiSinhImportDTO();
                boolean loi = false;
                StringBuilder chiTietLoi = new StringBuilder();

                // STT
                Cell cellStt = row.getCell(0);
                dto.setStt(getCellValueAsString(cellStt));

                // Mã SV
                Cell cellMaSv = row.getCell(1);
                String maSv = getCellValueAsString(cellMaSv);
                dto.setMaSv(maSv);
                
                if (maSv == null || maSv.trim().isEmpty()) {
                    loi = true;
                    chiTietLoi.append("Mã SV không được để trống. ");
                } else if (!maSvSet.add(maSv.trim())) {
                    loi = true;
                    chiTietLoi.append("Trùng Mã SV trong file. ");
                } else if (thiSinhRepository.existsByCaThiIdAndMaSv(caThiId, maSv.trim())) {
                    loi = true;
                    chiTietLoi.append("Thí sinh này đã có trong Ca thi. ");
                }

                // Họ Tên
                Cell cellHoTen = row.getCell(2);
                String hoTen = getCellValueAsString(cellHoTen);
                dto.setHoTen(hoTen);
                if (hoTen == null || hoTen.trim().isEmpty()) {
                    loi = true;
                    chiTietLoi.append("Họ tên không được để trống. ");
                }

                // Ngày sinh
                Cell cellNgaySinh = row.getCell(3);
                dto.setNgaySinh(getCellValueAsString(cellNgaySinh));

                // Lớp
                Cell cellLop = row.getCell(4);
                dto.setLop(getCellValueAsString(cellLop));

                // Môn thi
                Cell cellMonThi = row.getCell(5);
                dto.setMonThi(getCellValueAsString(cellMonThi));

                // Khoa (cột 6, tuỳ chọn) — đối chiếu với bảng khoa theo mã hoặc tên (không phân biệt
                // hoa/thường); để trống hoặc không khớp thì bỏ qua, KHÔNG chặn import vì khoa_id của
                // thi_sinh là cột nullable (mục 2.4 ke-hoach-mo-rong-dot-2.md).
                Cell cellKhoa = row.getCell(6);
                String khoaText = getCellValueAsString(cellKhoa);
                dto.setKhoa(khoaText);
                if (khoaText != null && !khoaText.trim().isEmpty()) {
                    Optional<Khoa> khoaOpt = khoaRepository.findByMaKhoaIgnoreCase(khoaText.trim());
                    if (khoaOpt.isEmpty()) {
                        khoaOpt = khoaRepository.findByTenKhoaIgnoreCase(khoaText.trim());
                    }
                    khoaOpt.ifPresent(k -> dto.setKhoaId(k.getId()));
                }

                // Khóa học (cột 7, tuỳ chọn) — đối chiếu với bảng khoa_hoc theo tên (không phân biệt
                // hoa/thường); cùng quy tắc "không chặn import" như Khoa ở trên.
                Cell cellKhoaHoc = row.getCell(7);
                String khoaHocText = getCellValueAsString(cellKhoaHoc);
                dto.setKhoaHoc(khoaHocText);
                if (khoaHocText != null && !khoaHocText.trim().isEmpty()) {
                    Optional<KhoaHoc> khoaHocOpt = khoaHocRepository.findByTenKhoaHocIgnoreCase(khoaHocText.trim());
                    khoaHocOpt.ifPresent(kh -> dto.setKhoaHocId(kh.getId()));
                }

                dto.setLoi(loi);
                dto.setChiTietLoi(chiTietLoi.toString().trim());
                
                // Tránh add dòng trắng hoàn toàn
                if (!dto.getStt().isEmpty() || !dto.getMaSv().isEmpty() || !dto.getHoTen().isEmpty()) {
                    list.add(dto);
                }
            }
        }
        
        return list;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                // Cột ngày sinh: nếu người dùng định dạng ô là kiểu Date thật trong Excel
                // (không phải nhập chuỗi thuần như mẫu chính thức của hệ thống), Excel lưu
                // nội bộ dưới dạng số serial - phải kiểm tra DateUtil.isCellDateFormatted()
                // trước rồi convert đúng sang "dd/MM/yyyy", nếu không sẽ ra 1 con số vô nghĩa
                // (VD "38731") thay vì ngày, khiến parseNgaySinh() ở bước lưu luôn thất bại.
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    java.time.LocalDate ngay = cell.getLocalDateTimeCellValue().toLocalDate();
                    return ngay.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                }
                // Nếu là số, convert sang chuỗi không có dấu thập phân
                long val = (long) cell.getNumericCellValue();
                return String.valueOf(val);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
}
