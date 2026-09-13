package com.truong.quanlykythi.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.truong.quanlykythi.entity.*;
import com.truong.quanlykythi.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportDataService {

    private final ThiSinhRepository thiSinhRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;

    public ExportDataService(ThiSinhRepository thiSinhRepository,
                             PhanCongCoiThiRepository phanCongCoiThiRepository) {
        this.thiSinhRepository = thiSinhRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────

    private void getReportData(CaThi caThi, PhongThi phongThi, ReportData data) {
        List<ThiSinh> danhSachThiSinh = thiSinhRepository
                .findByCaThiIdAndPhongThiIdOrderBySoThuTuPhongAsc(caThi.getId(), phongThi.getId());
        List<PhanCongCoiThi> danhSachGiamThi = phanCongCoiThiRepository
                .findByCaThiIdAndPhongThiId(caThi.getId(), phongThi.getId());

        long soBinhThuong = danhSachThiSinh.stream()
                .filter(ts -> ts.getTrangThai() == ThiSinh.TrangThaiThiSinh.BINH_THUONG).count();
        long soCamThi = danhSachThiSinh.stream()
                .filter(ts -> ts.getTrangThai() == ThiSinh.TrangThaiThiSinh.CAM_THI).count();

        data.caThi = caThi;
        data.phongThi = phongThi;
        data.danhSachThiSinh = danhSachThiSinh;
        data.danhSachGiamThi = danhSachGiamThi;
        data.tongSo = danhSachThiSinh.size();
        data.soBinhThuong = soBinhThuong;
        data.soCamThi = soCamThi;
    }

    /** Nhãn trạng thái thực tế của ca thi (dùng chung Excel/Word/PDF). */
    private String getTrangThaiLabel(CaThi caThi) {
        switch (caThi.getTrangThaiHienTai()) {
            case HOAN_THANH:   return "Đã thi xong";
            case DANG_COI_THI: return "Đang thi";
            default:           return "Chưa thi";
        }
    }

    /** ASCII-safe cho PDF (iText built-in font không render được tiếng Việt). */
    private String getTrangThaiLabelAscii(CaThi caThi) {
        switch (caThi.getTrangThaiHienTai()) {
            case HOAN_THANH:   return "Da thi xong";
            case DANG_COI_THI: return "Dang thi";
            default:           return "Chua thi";
        }
    }

    private String buildGiamThiStr(List<PhanCongCoiThi> ds) {
        StringBuilder sb = new StringBuilder();
        for (PhanCongCoiThi pc : ds) {
            sb.append(pc.getGiangVien().getHoTen())
              .append(" (").append(pc.getVaiTro().name()).append("); ");
        }
        return sb.toString();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Excel
    // ─────────────────────────────────────────────────────────────────────

    public byte[] exportExcel(CaThi caThi, PhongThi phongThi) throws IOException {
        ReportData data = new ReportData();
        getReportData(caThi, phongThi, data);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String trangThai = getTrangThaiLabel(caThi);

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Báo cáo Phòng thi");

            // ── Header cell styles (dùng fully-qualified để tránh conflict với com.lowagie.text.Font) ──
            CellStyle boldStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font boldFont = wb.createFont();
            boldFont.setBold(true);
            boldStyle.setFont(boldFont);

            CellStyle tableHeaderStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font thFont = wb.createFont();
            thFont.setBold(true);
            tableHeaderStyle.setFont(thFont);
            tableHeaderStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            tableHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            tableHeaderStyle.setBorderBottom(BorderStyle.THIN);
            tableHeaderStyle.setBorderTop(BorderStyle.THIN);
            tableHeaderStyle.setBorderLeft(BorderStyle.THIN);
            tableHeaderStyle.setBorderRight(BorderStyle.THIN);

            CellStyle cellStyle = wb.createCellStyle();
            cellStyle.setBorderBottom(BorderStyle.THIN);
            cellStyle.setBorderTop(BorderStyle.THIN);
            cellStyle.setBorderLeft(BorderStyle.THIN);
            cellStyle.setBorderRight(BorderStyle.THIN);

            // ── Thông tin tổng quát ──
            Row r0 = sheet.createRow(0);
            Cell c0 = r0.createCell(0);
            c0.setCellValue("BÁO CÁO TỔNG KẾT PHÒNG THI");
            c0.setCellStyle(boldStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            infoRow(sheet, 1, "Kỳ thi:", caThi.getKyThiMonThi().getKyThi().getTenKyThi());
            infoRow(sheet, 2, "Môn thi:", caThi.getKyThiMonThi().getMonThi().getTenMon());
            infoRow(sheet, 3, "Phòng thi:", phongThi.getTenPhong());
            infoRow(sheet, 4, "Thời gian thi:",
                    caThi.getGioBatDau() + " - " + caThi.getGioKetThuc()
                    + " ngày " + caThi.getKyThiMonThi().getNgayThi().format(dtf));
            infoRow(sheet, 5, "Trạng thái ca thi:", trangThai);
            infoRow(sheet, 6, "Giám thị:", buildGiamThiStr(data.danhSachGiamThi));
            infoRow(sheet, 7, "Tổng sinh viên:",
                    data.tongSo + " (Bình thường: " + data.soBinhThuong
                    + " | Cấm thi: " + data.soCamThi + ")");

            // ── Blank separator ──
            sheet.createRow(8);

            // ── Header bảng ──
            String[] headers = {"STT", "Mã SV", "Họ và Tên", "Ngày Sinh",
                                 "Lớp", "SBD", "Trạng thái thi", "Ghi chú"};
            Row hr = sheet.createRow(9);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = hr.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(tableHeaderStyle);
            }

            // ── Dữ liệu từng thí sinh ──
            int rowIdx = 10;
            int stt = 1;
            for (ThiSinh ts : data.danhSachThiSinh) {
                Row row = sheet.createRow(rowIdx++);
                borderedCell(row, 0, String.valueOf(stt++), cellStyle);
                borderedCell(row, 1, ts.getMaSv(), cellStyle);
                borderedCell(row, 2, ts.getHoTen(), cellStyle);
                borderedCell(row, 3,
                        ts.getNgaySinh() != null ? ts.getNgaySinh().format(dtf) : "", cellStyle);
                borderedCell(row, 4, ts.getLop() != null ? ts.getLop() : "", cellStyle);
                borderedCell(row, 5, ts.getSbd() != null ? ts.getSbd() : "", cellStyle);
                borderedCell(row, 6, trangThai, cellStyle);
                borderedCell(row, 7,
                        ts.getTrangThai() == ThiSinh.TrangThaiThiSinh.CAM_THI ? "CẤM THI" : "",
                        cellStyle);
            }

            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            wb.write(out);
            return out.toByteArray();
        }
    }

    private void infoRow(Sheet sheet, int idx, String label, String value) {
        Row row = sheet.createRow(idx);
        row.createCell(0).setCellValue(label);
        row.createCell(1).setCellValue(value);
    }

    private void borderedCell(Row row, int col, String value, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(value);
        c.setCellStyle(style);
    }

    // ─────────────────────────────────────────────────────────────────────
    // Word
    // ─────────────────────────────────────────────────────────────────────

    public byte[] exportWord(CaThi caThi, PhongThi phongThi) throws IOException {
        ReportData data = new ReportData();
        getReportData(caThi, phongThi, data);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String trangThai = getTrangThaiLabel(caThi);

        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // ── Tiêu đề ──
            XWPFParagraph title = doc.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun tr = title.createRun();
            tr.setText("BÁO CÁO TỔNG KẾT PHÒNG THI");
            tr.setBold(true);
            tr.setFontSize(16);

            // ── Thông tin ──
            addPara(doc, "Kỳ thi: " + caThi.getKyThiMonThi().getKyThi().getTenKyThi());
            addPara(doc, "Môn thi: " + caThi.getKyThiMonThi().getMonThi().getTenMon());
            addPara(doc, "Phòng thi: " + phongThi.getTenPhong());
            addPara(doc, "Thời gian: " + caThi.getGioBatDau() + " - " + caThi.getGioKetThuc()
                    + " ngày " + caThi.getKyThiMonThi().getNgayThi().format(dtf));
            addPara(doc, "Trạng thái ca thi: " + trangThai);
            addPara(doc, "Giám thị: " + buildGiamThiStr(data.danhSachGiamThi));
            addPara(doc, "Tổng sinh viên: " + data.tongSo
                    + " (Bình thường: " + data.soBinhThuong + " | Cấm thi: " + data.soCamThi + ")");
            doc.createParagraph(); // blank line

            // ── Bảng danh sách ──
            String[] cols = {"STT", "Mã SV", "Họ và Tên", "Ngày Sinh",
                             "Lớp", "SBD", "Trạng thái thi", "Ghi chú"};
            XWPFTable table = doc.createTable(1, cols.length);

            // Header row
            XWPFTableRow headerRow = table.getRow(0);
            for (int i = 0; i < cols.length; i++) {
                XWPFTableCell cell = headerRow.getCell(i);
                cell.setText(cols[i]);
                XWPFParagraph p = cell.getParagraphs().get(0);
                XWPFRun run = p.getRuns().isEmpty() ? p.createRun() : p.getRuns().get(0);
                run.setBold(true);
            }

            // Data rows
            int stt = 1;
            for (ThiSinh ts : data.danhSachThiSinh) {
                XWPFTableRow row = table.createRow();
                row.getCell(0).setText(String.valueOf(stt++));
                row.getCell(1).setText(ts.getMaSv());
                row.getCell(2).setText(ts.getHoTen());
                row.getCell(3).setText(ts.getNgaySinh() != null ? ts.getNgaySinh().format(dtf) : "");
                row.getCell(4).setText(ts.getLop() != null ? ts.getLop() : "");
                row.getCell(5).setText(ts.getSbd() != null ? ts.getSbd() : "");
                row.getCell(6).setText(trangThai);
                row.getCell(7).setText(
                        ts.getTrangThai() == ThiSinh.TrangThaiThiSinh.CAM_THI ? "CẤM THI" : "");
            }

            doc.write(out);
            return out.toByteArray();
        }
    }

    private void addPara(XWPFDocument doc, String text) {
        XWPFParagraph p = doc.createParagraph();
        XWPFRun run = p.createRun();
        run.setText(text);
        run.setFontSize(11);
    }

    // ─────────────────────────────────────────────────────────────────────
    // PDF
    // ─────────────────────────────────────────────────────────────────────

    public byte[] exportPDF(CaThi caThi, PhongThi phongThi) throws IOException, DocumentException {
        ReportData data = new ReportData();
        getReportData(caThi, phongThi, data);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String trangThaiAscii = getTrangThaiLabelAscii(caThi);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(com.lowagie.text.PageSize.A4.rotate());
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
        Font boldFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
        Font normFont  = FontFactory.getFont(FontFactory.HELVETICA, 9);

        // ── Tiêu đề ──
        Paragraph title = new Paragraph("BAO CAO TONG KET PHONG THI", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);
        doc.add(new Paragraph(" "));

        // ── Thông tin ──
        doc.add(new Paragraph("Ky thi: " + caThi.getKyThiMonThi().getKyThi().getTenKyThi(), normFont));
        doc.add(new Paragraph("Mon thi: " + caThi.getKyThiMonThi().getMonThi().getTenMon(), normFont));
        doc.add(new Paragraph("Phong thi: " + phongThi.getTenPhong(), normFont));
        doc.add(new Paragraph("Thoi gian: " + caThi.getGioBatDau() + " - " + caThi.getGioKetThuc()
                + " ngay " + caThi.getKyThiMonThi().getNgayThi().format(dtf), normFont));
        doc.add(new Paragraph("Trang thai ca thi: " + trangThaiAscii, normFont));
        doc.add(new Paragraph("Giam thi: " + buildGiamThiStr(data.danhSachGiamThi), normFont));
        doc.add(new Paragraph("Tong sinh vien: " + data.tongSo
                + " (Binh thuong: " + data.soBinhThuong + " | Cam thi: " + data.soCamThi + ")",
                normFont));
        doc.add(new Paragraph(" "));

        // ── Bảng danh sách ──
        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{0.5f, 1.5f, 3f, 1.5f, 1.5f, 1.2f, 2f, 1.5f});

        // Header
        String[] headers = {"STT", "Ma SV", "Ho va ten", "Ngay sinh",
                            "Lop", "SBD", "Trang thai thi", "Ghi chu"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Paragraph(h, boldFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(new java.awt.Color(220, 220, 220));
            cell.setPadding(4);
            table.addCell(cell);
        }

        // Data
        int stt = 1;
        for (ThiSinh ts : data.danhSachThiSinh) {
            table.addCell(pdfCell(String.valueOf(stt++), normFont));
            table.addCell(pdfCell(ts.getMaSv(), normFont));
            table.addCell(pdfCell(ts.getHoTen(), normFont));
            table.addCell(pdfCell(ts.getNgaySinh() != null ? ts.getNgaySinh().format(dtf) : "", normFont));
            table.addCell(pdfCell(ts.getLop() != null ? ts.getLop() : "", normFont));
            table.addCell(pdfCell(ts.getSbd() != null ? ts.getSbd() : "", normFont));
            table.addCell(pdfCell(trangThaiAscii, normFont));
            table.addCell(pdfCell(
                    ts.getTrangThai() == ThiSinh.TrangThaiThiSinh.CAM_THI ? "CAM THI" : "", normFont));
        }

        doc.add(table);
        doc.close();
        return out.toByteArray();
    }

    private PdfPCell pdfCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Paragraph(text, font));
        cell.setPadding(3);
        return cell;
    }

    // ─────────────────────────────────────────────────────────────────────
    // Inner DTO
    // ─────────────────────────────────────────────────────────────────────

    private static class ReportData {
        CaThi caThi;
        PhongThi phongThi;
        List<ThiSinh> danhSachThiSinh;
        List<PhanCongCoiThi> danhSachGiamThi;
        long tongSo;
        long soBinhThuong;
        long soCamThi;
    }
}