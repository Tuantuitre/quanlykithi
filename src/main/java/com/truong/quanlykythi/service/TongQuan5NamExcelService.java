package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KhoaNamDTO;
import com.truong.quanlykythi.dto.NamHocThongKeDTO;
import com.truong.quanlykythi.dto.TongQuan5NamDTO;
import com.truong.quanlykythi.dto.TopItemDTO;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Xuất báo cáo "Tổng quan hệ thống 5 năm" ra Excel (.xlsx) bằng Apache POI.
 *
 * <p>Chống công thức độc hại (CSV/formula injection): mọi chuỗi bắt đầu bằng {@code = + - @} hoặc ký tự
 * điều khiển đều được thêm tiền tố {@code '} trước khi ghi ra ô, vì tên khoa/giảng viên/môn là dữ liệu
 * người dùng nhập.
 */
@Service
public class TongQuan5NamExcelService {

    private static final String KHONG_CO = "—";

    public byte[] xuat(TongQuan5NamDTO d) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle head = headerStyle(wb);
            CellStyle title = titleStyle(wb);
            CellStyle pct = wb.createCellStyle();
            pct.setDataFormat(wb.createDataFormat().getFormat("0.0"));

            sheetTongQuan(wb, d, head, title, pct);
            sheetTheoNam(wb, d, head, pct);
            sheetTheoKhoa(wb, d, head);
            sheetTop(wb, d, head);

            wb.write(out);
            return out.toByteArray();
        }
    }

    // ------------------------------------------------------------------------------------------
    private void sheetTongQuan(Workbook wb, TongQuan5NamDTO d, CellStyle head, CellStyle title, CellStyle pct) {
        Sheet s = wb.createSheet("Tong quan");
        int r = 0;
        Row t = s.createRow(r++);
        text(t, 0, "TỔNG QUAN HỆ THỐNG " + d.getSoNam() + " NĂM HỌC ĐÃ KẾT THÚC VÀ NĂM HỌC HIỆN TẠI", title);
        if (!d.getDanhSachNam().isEmpty()) {
            text(s.createRow(r++), 0, "Giai đoạn: " + d.getDanhSachNam().get(0) + " → "
                    + d.getDanhSachNam().get(d.getDanhSachNam().size() - 1), null);
        }
        if (d.getTenKhoaLoc() != null) {
            text(s.createRow(r++), 0, "Bộ lọc khoa (thí sinh & giảng viên): " + d.getTenKhoaLoc(), null);
        }
        r++;
        Row h = s.createRow(r++);
        text(h, 0, "Chỉ số", head);
        text(h, 1, "Giá trị", head);
        r = kpi(s, r, "Tổng số kỳ thi", d.getTongKyThi());
        r = kpi(s, r, "Tổng số ca thi", d.getTongCaThi());
        r = kpi(s, r, "Ca thi đã diễn ra", d.getTongCaDaDienRa());
        r = kpi(s, r, "Tổng lượt thí sinh", d.getTongLuotThiSinh());
        r = kpi(s, r, "Thí sinh duy nhất", d.getThiSinhDuyNhat());
        r = kpi(s, r, "Tổng lượt coi thi", d.getTongLuotCoiThi());
        r = kpi(s, r, "Giảng viên tham gia", d.getGiangVienThamGia());
        r = kpiPct(s, r, "Tỷ lệ cấm thi (%)", d.getTyLeCamThi(), pct);
        r = kpiPct(s, r, "Tỷ lệ phân công hoàn thành (%)", d.getTyLeHoanThanhPhanCong(), pct);
        r = kpiPct(s, r, "Tỷ lệ lấp đầy phòng thi TB (%)", d.getTyLeLapDayPhongTrungBinh(), pct);
        r++;
        text(s.createRow(r++), 0, "Mô tả tổng quan", head);
        for (String dong : d.getMoTa()) {
            text(s.createRow(r++), 0, dong, null);
        }
        s.setColumnWidth(0, 44 * 256);
        s.setColumnWidth(1, 18 * 256);
    }

    private void sheetTheoNam(Workbook wb, TongQuan5NamDTO d, CellStyle head, CellStyle pct) {
        Sheet s = wb.createSheet("Theo nam hoc");
        String[] cot = {"Năm học", "Trạng thái", "Số kỳ thi", "Số ca thi", "Ca đã diễn ra", "Lượt thí sinh",
                "Thí sinh duy nhất", "Cấm thi", "% cấm thi", "Lượt coi thi", "GV tham gia",
                "% phân công hoàn thành", "% lấp đầy phòng", "Lượt HK1", "Lượt HK2", "Lượt Hè",
                "Lượt chưa rõ HK", "Tăng/giảm % so năm trước"};
        Row h = s.createRow(0);
        for (int i = 0; i < cot.length; i++) {
            text(h, i, cot[i], head);
            s.setColumnWidth(i, (i == 0 ? 14 : 16) * 256);
        }
        int r = 1;
        for (NamHocThongKeDTO n : d.getTheoNam()) {
            Row row = s.createRow(r++);
            text(row, 0, n.getNamHoc(), null);
            text(row, 1, n.isDangDienRa() ? "Đang diễn ra" : "Đã kết thúc", null);
            num(row, 2, n.getSoKyThi());
            num(row, 3, n.getSoCaThi());
            num(row, 4, n.getSoCaDaDienRa());
            num(row, 5, n.getLuotThiSinh());
            num(row, 6, n.getThiSinhDuyNhat());
            num(row, 7, n.getCamThi());
            dec(row, 8, n.getTyLeCamThi(), pct);
            num(row, 9, n.getLuotCoiThi());
            num(row, 10, n.getGiangVienThamGia());
            dec(row, 11, n.getTyLeHoanThanhPhanCong(), pct);
            dec(row, 12, n.getTyLeLapDayPhong(), pct);
            num(row, 13, n.getLuotHocKy1());
            num(row, 14, n.getLuotHocKy2());
            num(row, 15, n.getLuotHocKyHe());
            num(row, 16, n.getLuotHocKyKhac());
            dec(row, 17, n.getYoyLuotThiSinh(), pct);
        }
        s.createFreezePane(1, 1);
    }

    private void sheetTheoKhoa(Workbook wb, TongQuan5NamDTO d, CellStyle head) {
        Sheet s = wb.createSheet("Theo khoa");
        Row h = s.createRow(0);
        text(h, 0, "Khoa", head);
        for (int i = 0; i < d.getDanhSachNam().size(); i++) {
            text(h, i + 1, d.getDanhSachNam().get(i), head);
        }
        text(h, d.getDanhSachNam().size() + 1, "Tổng", head);
        int r = 1;
        for (KhoaNamDTO k : d.getTheoKhoa()) {
            Row row = s.createRow(r++);
            text(row, 0, k.getTenKhoa(), null);
            for (int i = 0; i < k.getTheoNam().size(); i++) {
                num(row, i + 1, k.getTheoNam().get(i));
            }
            num(row, d.getDanhSachNam().size() + 1, k.getTong());
        }
        s.setColumnWidth(0, 30 * 256);
    }

    private void sheetTop(Workbook wb, TongQuan5NamDTO d, CellStyle head) {
        Sheet s = wb.createSheet("Top");
        int r = 0;
        r = bangTop(s, r, "Top giảng viên coi thi (lượt)", d.getTopGiangVien(), head);
        r = bangTop(s, r + 1, "Top môn thi (lượt thí sinh)", d.getTopMonThi(), head);
        bangTop(s, r + 1, "Top phòng thi được dùng (lượt)", d.getTopPhong(), head);
        s.setColumnWidth(0, 14 * 256);
        s.setColumnWidth(1, 34 * 256);
        s.setColumnWidth(2, 14 * 256);
    }

    private int bangTop(Sheet s, int r, String tieuDe, List<TopItemDTO> ds, CellStyle head) {
        text(s.createRow(r++), 0, tieuDe, head);
        Row h = s.createRow(r++);
        text(h, 0, "Mã", head);
        text(h, 1, "Tên", head);
        text(h, 2, "Số lượng", head);
        for (TopItemDTO t : ds) {
            Row row = s.createRow(r++);
            text(row, 0, t.getMa() == null ? "" : t.getMa(), null);
            text(row, 1, t.getTen(), null);
            num(row, 2, t.getSoLuong());
        }
        return r;
    }

    // ------------------------------------------------------------------------------------------
    private int kpi(Sheet s, int r, String ten, long v) {
        Row row = s.createRow(r++);
        text(row, 0, ten, null);
        num(row, 1, v);
        return r;
    }

    private int kpiPct(Sheet s, int r, String ten, Double v, CellStyle pct) {
        Row row = s.createRow(r++);
        text(row, 0, ten, null);
        dec(row, 1, v, pct);
        return r;
    }

    private void text(Row row, int col, String value, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(anToan(value));
        if (style != null) {
            c.setCellStyle(style);
        }
    }

    private void num(Row row, int col, long value) {
        row.createCell(col).setCellValue((double) value);
    }

    private void dec(Row row, int col, Double value, CellStyle pct) {
        Cell c = row.createCell(col);
        if (value == null) {
            c.setCellValue(KHONG_CO);
        } else {
            c.setCellValue(Math.round(value * 10.0) / 10.0);
            c.setCellStyle(pct);
        }
    }

    /** Vô hiệu hoá công thức: chuỗi bắt đầu bằng = + - @ hoặc tab/CR được thêm tiền tố '. */
    static String anToan(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        char c = s.charAt(0);
        if (c == '=' || c == '+' || c == '-' || c == '@' || c == '\t' || c == '\r') {
            return "'" + s;
        }
        return s;
    }

    private CellStyle headerStyle(Workbook wb) {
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
        s.setWrapText(true);
        return s;
    }

    private CellStyle titleStyle(Workbook wb) {
        CellStyle s = wb.createCellStyle();
        Font f = wb.createFont();
        f.setBold(true);
        f.setFontHeightInPoints((short) 14);
        s.setFont(f);
        return s;
    }
}
