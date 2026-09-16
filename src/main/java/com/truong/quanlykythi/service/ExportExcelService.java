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
import java.util.stream.Collectors;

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

    // ─────────────────────────────────────────────────────────────────────
    // Helper: nhãn trạng thái ca thi (thực tế theo thời gian)
    // ─────────────────────────────────────────────────────────────────────
    private String getTrangThaiLabel(CaThi caThi) {
        switch (caThi.getTrangThaiHienTai()) {
            case HOAN_THANH:   return "Đã thi xong";
            case DANG_COI_THI: return "Đang thi";
            default:           return "Chưa thi";
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Helper: tạo header style
    // ─────────────────────────────────────────────────────────────────────
    private CellStyle createHeaderStyle(Workbook wb) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont();
        f.setBold(true);
        s.setFont(f);
        s.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
        return s;
    }

    private CellStyle createCellStyle(Workbook wb) {
        CellStyle s = wb.createCellStyle();
        s.setBorderBottom(BorderStyle.THIN);
        s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN);
        s.setBorderRight(BorderStyle.THIN);
        return s;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Helper: tạo một sheet danh sách thí sinh
    // ─────────────────────────────────────────────────────────────────────
    private void buildThiSinhSheet(Workbook workbook, CaThi caThi, String tenPhong,
            List<ThiSinh> dsThiSinh, String trangThaiCaThi, DateTimeFormatter dtf,
            CellStyle headerStyle, CellStyle cellStyle) {

        // Tên sheet tối đa 31 ký tự (giới hạn Excel)
        String sheetName = ("Phòng " + tenPhong);
        if (sheetName.length() > 31) sheetName = sheetName.substring(0, 31);
        Sheet sheet = workbook.createSheet(sheetName);

        // ── Tiêu đề ──
        Row r0 = sheet.createRow(0);
        r0.createCell(0).setCellValue("DANH SÁCH THÍ SINH PHÒNG THI: " + tenPhong);

        Row r1 = sheet.createRow(1);
        r1.createCell(0).setCellValue("Môn thi: " + caThi.getKyThiMonThi().getMonThi().getTenMon());
        r1.createCell(3).setCellValue("Ngày thi: " + caThi.getKyThiMonThi().getNgayThi().format(dtf));
        r1.createCell(5).setCellValue("Giờ thi: " + caThi.getGioBatDau());

        Row r2 = sheet.createRow(2);
        r2.createCell(0).setCellValue("Trạng thái ca thi:");
        r2.createCell(1).setCellValue(trangThaiCaThi);

        Row r3 = sheet.createRow(3);
        r3.createCell(0).setCellValue("Tổng số thí sinh:");
        r3.createCell(1).setCellValue(dsThiSinh.size());

        // ── Header bảng ──
        String[] cols = {"STT", "Mã Sinh Viên", "Họ và Tên", "Ngày Sinh", "Lớp", "SBD",
                         "Phòng thi", "Trạng thái thi", "Ghi chú"};
        Row hr = sheet.createRow(5);
        for (int i = 0; i < cols.length; i++) {
            Cell c = hr.createCell(i);
            c.setCellValue(cols[i]);
            c.setCellStyle(headerStyle);
        }

        // ── Dữ liệu ──
        int rowIdx = 6;
        int stt = 1;
        for (ThiSinh ts : dsThiSinh) {
            Row row = sheet.createRow(rowIdx++);
            createCell(row, 0, String.valueOf(stt++), cellStyle);
            createCell(row, 1, ts.getMaSv(), cellStyle);
            createCell(row, 2, ts.getHoTen(), cellStyle);
            createCell(row, 3, ts.getNgaySinh() != null ? ts.getNgaySinh().format(dtf) : "", cellStyle);
            createCell(row, 4, ts.getLop() != null ? ts.getLop() : "", cellStyle);
            createCell(row, 5, ts.getSbd() != null ? ts.getSbd() : "", cellStyle);
            // Phòng thi: tên phòng thực tế hoặc "Chưa xếp phòng"
            String phongLabel = ts.getPhongThi() != null ? ts.getPhongThi().getTenPhong() : "Chưa xếp phòng";
            createCell(row, 6, phongLabel, cellStyle);
            createCell(row, 7, trangThaiCaThi, cellStyle);
            createCell(row, 8,
                    ts.getTrangThai() == ThiSinh.TrangThaiThiSinh.CAM_THI ? "CẤM THI" : "", cellStyle);
        }

        for (int i = 0; i < cols.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void createCell(Row row, int col, String value, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(value);
        c.setCellStyle(style);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Export danh sách phòng
    // ─────────────────────────────────────────────────────────────────────
    public byte[] exportDanhSachPhong(Long caThiId) throws IOException {
        CaThi caThi = caThiRepository.findById(caThiId)
                .orElseThrow(() -> new IllegalArgumentException("Ca thi khong ton tai"));
        List<ThiSinh> dsThiSinh = thiSinhRepository.findByCaThiId(caThiId);
        List<CaThiPhongThi> dsPhong = caThiPhongThiRepository.findByCaThiId(caThiId);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String trangThaiCaThi = getTrangThaiLabel(caThi);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle cellStyle  = createCellStyle(workbook);

            // ── Sheet cho từng phòng đã được xếp ──
            for (CaThiPhongThi ctpt : dsPhong) {
                PhongThi phong = ctpt.getPhongThi();
                // Lấy thí sinh đã được xếp vào phòng này
                List<ThiSinh> dsPhongNay = dsThiSinh.stream()
                        .filter(ts -> ts.getPhongThi() != null
                                   && ts.getPhongThi().getId().equals(phong.getId()))
                        .collect(Collectors.toList());

                buildThiSinhSheet(workbook, caThi, phong.getTenPhong(),
                        dsPhongNay, trangThaiCaThi, dtf, headerStyle, cellStyle);
            }

            // ── Sheet "Chưa xếp phòng": thí sinh chưa được gán phòng cụ thể ──
            List<ThiSinh> dsChuaXep = dsThiSinh.stream()
                    .filter(ts -> ts.getPhongThi() == null)
                    .collect(Collectors.toList());

            if (!dsChuaXep.isEmpty()) {
                buildThiSinhSheet(workbook, caThi, "Chưa xếp phòng",
                        dsChuaXep, trangThaiCaThi, dtf, headerStyle, cellStyle);
            }

            // ── Trường hợp hoàn toàn không có phòng nào và không có thí sinh ──
            if (dsPhong.isEmpty() && dsChuaXep.isEmpty()) {
                Sheet sheet = workbook.createSheet("Không có dữ liệu");
                sheet.createRow(0).createCell(0).setCellValue(
                        "Ca thi này chưa có thí sinh hoặc chưa được chia phòng.");
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Export phân công giám thị
    // ─────────────────────────────────────────────────────────────────────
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
                row.createCell(4).setCellValue(pc.getCaThi().getKyThiMonThi().getNgayThi()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                row.createCell(5).setCellValue(pc.getCaThi().getGioBatDau().toString());
                row.createCell(6).setCellValue(pc.getPhongThi().getTenPhong());
                row.createCell(7).setCellValue(
                        // Mọi giá trị khác GIAM_THI_1 coi là giám thị phụ. Xác nhận: sau khi bỏ
                        // GIAM_SAT khỏi VaiTroGiamThi (mục 4 ke-hoach-mo-rong-dot-2.md), enum chỉ còn
                        // đúng 2 giá trị nên điều kiện dưới đây vẫn đúng, không cần sửa.
                        pc.getVaiTro() == PhanCongCoiThi.VaiTroGiamThi.GIAM_THI_1
                                ? "Giám thị 1" : "Giám thị 2");
            }

            for (int i = 0; i < 8; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}
