package com.truong.quanlykythi.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.truong.quanlykythi.entity.*;
import com.truong.quanlykythi.repository.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportDataService {

    private final ThiSinhRepository thiSinhRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;

    public ExportDataService(ThiSinhRepository thiSinhRepository, PhanCongCoiThiRepository phanCongCoiThiRepository) {
        this.thiSinhRepository = thiSinhRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
    }

    private void getReportData(CaThi caThi, PhongThi phongThi, ReportData data) {
        List<ThiSinh> danhSachThiSinh = thiSinhRepository.findByCaThiIdAndPhongThiIdOrderBySoThuTuPhongAsc(caThi.getId(), phongThi.getId());
        List<PhanCongCoiThi> danhSachGiamThi = phanCongCoiThiRepository.findByCaThiIdAndPhongThiId(caThi.getId(), phongThi.getId());

        long soBinhThuong = danhSachThiSinh.stream().filter(ts -> ts.getTrangThai() == ThiSinh.TrangThaiThiSinh.BINH_THUONG).count();
        long soCamThi = danhSachThiSinh.stream().filter(ts -> ts.getTrangThai() == ThiSinh.TrangThaiThiSinh.CAM_THI).count();

        data.caThi = caThi;
        data.phongThi = phongThi;
        data.danhSachThiSinh = danhSachThiSinh;
        data.danhSachGiamThi = danhSachGiamThi;
        data.tongSo = danhSachThiSinh.size();
        data.soBinhThuong = soBinhThuong;
        data.soCamThi = soCamThi;
    }

    public byte[] exportExcel(CaThi caThi, PhongThi phongThi) throws IOException {
        ReportData data = new ReportData();
        getReportData(caThi, phongThi, data);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Báo cáo Phòng thi");

            Row r0 = sheet.createRow(0);
            r0.createCell(0).setCellValue("BÁO CÁO TỔNG KẾT PHÒNG THI");
            
            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue("Kỳ thi:");
            r1.createCell(1).setCellValue(caThi.getKyThiMonThi().getKyThi().getTenKyThi());
            
            Row r2 = sheet.createRow(2);
            r2.createCell(0).setCellValue("Môn thi:");
            r2.createCell(1).setCellValue(caThi.getKyThiMonThi().getMonThi().getTenMon());
            
            Row r3 = sheet.createRow(3);
            r3.createCell(0).setCellValue("Phòng thi:");
            r3.createCell(1).setCellValue(phongThi.getTenPhong());
            
            Row r4 = sheet.createRow(4);
            r4.createCell(0).setCellValue("Thời gian thi:");
            r4.createCell(1).setCellValue(caThi.getGioBatDau().toString() + " - " + caThi.getGioKetThuc().toString() + " ngày " + caThi.getKyThiMonThi().getNgayThi().toString());
            
            Row r5 = sheet.createRow(5);
            r5.createCell(0).setCellValue("Giám thị coi thi:");
            StringBuilder gtStr = new StringBuilder();
            for (PhanCongCoiThi pc : data.danhSachGiamThi) {
                gtStr.append(pc.getGiangVien().getHoTen()).append(" (").append(pc.getVaiTro().name()).append("); ");
            }
            r5.createCell(1).setCellValue(gtStr.toString());

            Row r6 = sheet.createRow(6);
            r6.createCell(0).setCellValue("Tổng sinh viên:");
            r6.createCell(1).setCellValue(data.tongSo);
            r6.createCell(2).setCellValue("Đã hoàn thành:");
            r6.createCell(3).setCellValue(data.soBinhThuong);
            r6.createCell(4).setCellValue("Cấm thi:");
            r6.createCell(5).setCellValue(data.soCamThi);

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportWord(CaThi caThi, PhongThi phongThi) throws IOException {
        ReportData data = new ReportData();
        getReportData(caThi, phongThi, data);

        try (XWPFDocument document = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setText("BÁO CÁO TỔNG KẾT PHÒNG THI");
            titleRun.setBold(true);
            titleRun.setFontSize(16);
            
            XWPFParagraph p1 = document.createParagraph();
            XWPFRun r1 = p1.createRun();
            r1.setText("Kỳ thi: " + caThi.getKyThiMonThi().getKyThi().getTenKyThi());
            r1.addBreak();
            r1.setText("Môn thi: " + caThi.getKyThiMonThi().getMonThi().getTenMon());
            r1.addBreak();
            r1.setText("Phòng thi: " + phongThi.getTenPhong());
            r1.addBreak();
            r1.setText("Thời gian: " + caThi.getGioBatDau().toString() + " - " + caThi.getGioKetThuc().toString() + " ngày " + caThi.getKyThiMonThi().getNgayThi().toString());
            r1.addBreak();
            
            StringBuilder gtStr = new StringBuilder();
            for (PhanCongCoiThi pc : data.danhSachGiamThi) {
                gtStr.append(pc.getGiangVien().getHoTen()).append(" (").append(pc.getVaiTro().name()).append("); ");
            }
            r1.setText("Giám thị coi thi: " + gtStr.toString());
            r1.addBreak();
            
            r1.setText("Tổng sinh viên: " + data.tongSo + " | Đã hoàn thành: " + data.soBinhThuong + " | Cấm thi: " + data.soCamThi);
            r1.addBreak();
            
            document.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportPDF(CaThi caThi, PhongThi phongThi) throws IOException, DocumentException {
        ReportData data = new ReportData();
        getReportData(caThi, phongThi, data);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();

        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph title = new Paragraph("BAO CAO TONG KET PHONG THI", font);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Ky thi: " + caThi.getKyThiMonThi().getKyThi().getTenKyThi()));
        document.add(new Paragraph("Mon thi: " + caThi.getKyThiMonThi().getMonThi().getTenMon()));
        document.add(new Paragraph("Phong thi: " + phongThi.getTenPhong()));
        document.add(new Paragraph("Thoi gian: " + caThi.getGioBatDau().toString() + " - " + caThi.getGioKetThuc().toString() + " ngay " + caThi.getKyThiMonThi().getNgayThi().toString()));
        
        StringBuilder gtStr = new StringBuilder();
        for (PhanCongCoiThi pc : data.danhSachGiamThi) {
            gtStr.append(pc.getGiangVien().getHoTen()).append(" (").append(pc.getVaiTro().name()).append("); ");
        }
        document.add(new Paragraph("Giam thi: " + gtStr.toString()));
        document.add(new Paragraph("Tong sinh vien: " + data.tongSo + " | Da hoan thanh: " + data.soBinhThuong + " | Cam thi: " + data.soCamThi));
        
        document.close();
        return out.toByteArray();
    }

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