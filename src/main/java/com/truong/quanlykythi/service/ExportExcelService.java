package com.truong.quanlykythi.service;

import com.truong.quanlykythi.entity.*;
import com.truong.quanlykythi.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportExcelService {

    private final CaThiRepository caThiRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;

    public ExportExcelService(CaThiRepository caThiRepository,
                              ThiSinhRepository thiSinhRepository,
                              CaThiPhongThiRepository caThiPhongThiRepository,
                              PhanCongCoiThiRepository phanCongCoiThiRepository) {
        this.caThiRepository = caThiRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
    }

    public byte[] exportDanhSachPhong(Long caThiId) throws IOException {
        CaThi caThi = caThiRepository.findById(caThiId).orElseThrow(() -> new IllegalArgumentException("Ca thi khong ton tai"));
        List<ThiSinh> dsThiSinh = thiSinhRepository.findByCaThiId(caThiId);
        
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            // Nhóm thí sinh theo phòng thi. Giả định entity ThiSinh có truong phongThi.
            // Danh sách phòng thi của ca thi này
            List<CaThiPhongThi> dsPhong = caThiPhongThiRepository.findByCaThiId(caThiId);
            
            for (CaThiPhongThi ctpt : dsPhong) {
                PhongThi phong = ctpt.getPhongThi();
                Sheet sheet = workbook.createSheet("Phòng " + phong.getTenPhong());
                
                // Tiêu đề
                Row titleRow = sheet.createRow(0);
                titleRow.createCell(0).setCellValue("DANH SÁCH THÍ SINH PHÒNG THI: " + phong.getTenPhong());
                
                Row infoRow = sheet.createRow(1);
                infoRow.createCell(0).setCellValue("Môn thi: " + caThi.getKyThiMonThi().getMonThi().getTenMon());
                infoRow.createCell(2).setCellValue("Ngày thi: " + caThi.getKyThiMonThi().getNgayThi().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                infoRow.createCell(4).setCellValue("Giờ thi: " + caThi.getGioBatDau().toString());
                
                // Header
                Row headerRow = sheet.createRow(3);
                headerRow.createCell(0).setCellValue("STT");
                headerRow.createCell(1).setCellValue("Mã Sinh Viên");
                headerRow.createCell(2).setCellValue("Họ Tên");
                headerRow.createCell(3).setCellValue("Ngày Sinh");
                headerRow.createCell(4).setCellValue("Lớp");
                headerRow.createCell(5).setCellValue("Ghi chú");
                
                // Dữ liệu
                int rowIdx = 4;
                int stt = 1;
                for (ThiSinh ts : dsThiSinh) {
                    if (ts.getPhongThi() != null && ts.getPhongThi().getId().equals(phong.getId())) {
                        Row row = sheet.createRow(rowIdx++);
                        row.createCell(0).setCellValue(stt++);
                        row.createCell(1).setCellValue(ts.getMaSv());
                        row.createCell(2).setCellValue(ts.getHoTen());
                        row.createCell(3).setCellValue(ts.getNgaySinh() != null ? ts.getNgaySinh().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
                        row.createCell(4).setCellValue(ts.getLop() != null ? ts.getLop() : "");
                        row.createCell(5).setCellValue(ts.getTrangThai() != ThiSinh.TrangThaiThiSinh.BINH_THUONG ? "CẤM THI" : "");
                    }
                }
                
                // Auto size columns
                for (int i = 0; i < 6; i++) {
                    sheet.autoSizeColumn(i);
                }
            }
            
            // Nếu không có phòng nào (chưa xếp phòng)
            if (dsPhong.isEmpty()) {
                Sheet sheet = workbook.createSheet("ChuaXepPhong");
                sheet.createRow(0).createCell(0).setCellValue("Ca thi này chưa được chia phòng.");
            }
            
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportPhanCongGiamThi(Long kyThiId) throws IOException {
        List<PhanCongCoiThi> dsPhanCong = phanCongCoiThiRepository.findAll().stream()
                .filter(p -> p.getCaThi().getKyThiMonThi().getKyThi().getId().equals(kyThiId))
                .toList();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Phân công Giám thị");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("STT");
            headerRow.createCell(1).setCellValue("Mã GV");
            headerRow.createCell(2).setCellValue("Họ Tên GV");
            headerRow.createCell(3).setCellValue("Môn thi");
            headerRow.createCell(4).setCellValue("Ngày thi");
            headerRow.createCell(5).setCellValue("Giờ thi");
            headerRow.createCell(6).setCellValue("Phòng thi");
            headerRow.createCell(7).setCellValue("Vai trò");

            int rowIdx = 1;
            for (PhanCongCoiThi pc : dsPhanCong) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(rowIdx - 1);
                row.createCell(1).setCellValue(pc.getGiangVien().getMaGv());
                row.createCell(2).setCellValue(pc.getGiangVien().getHoTen());
                row.createCell(3).setCellValue(pc.getCaThi().getKyThiMonThi().getMonThi().getTenMon());
                row.createCell(4).setCellValue(pc.getCaThi().getKyThiMonThi().getNgayThi().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                row.createCell(5).setCellValue(pc.getCaThi().getGioBatDau().toString());
                row.createCell(6).setCellValue(pc.getPhongThi().getTenPhong());
                row.createCell(7).setCellValue(pc.getVaiTro() == PhanCongCoiThi.VaiTroGiamThi.GIAM_THI_1 ? "Giám thị 1" : "Giám thị 2");
            }

            for (int i = 0; i < 8; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
