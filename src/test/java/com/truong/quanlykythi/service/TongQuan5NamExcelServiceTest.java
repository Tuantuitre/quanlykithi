package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KhoaNamDTO;
import com.truong.quanlykythi.dto.NamHocThongKeDTO;
import com.truong.quanlykythi.dto.TongQuan5NamDTO;
import com.truong.quanlykythi.dto.TopItemDTO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class TongQuan5NamExcelServiceTest {

    @Test
    void anToan_voHieuHoaCongThuc() {
        assertEquals("'=HYPERLINK(\"http://x\")", TongQuan5NamExcelService.anToan("=HYPERLINK(\"http://x\")"));
        assertEquals("'+cmd", TongQuan5NamExcelService.anToan("+cmd"));
        assertEquals("'-1+1", TongQuan5NamExcelService.anToan("-1+1"));
        assertEquals("'@SUM(A1)", TongQuan5NamExcelService.anToan("@SUM(A1)"));
        assertEquals("Nguyễn Văn A", TongQuan5NamExcelService.anToan("Nguyễn Văn A"));
        assertEquals("", TongQuan5NamExcelService.anToan(null));
    }

    @Test
    void xuat_taoDuBonSheet_vaKhongGhiCongThuc() throws Exception {
        NamHocThongKeDTO r = new NamHocThongKeDTO();
        r.setNamHoc("2025-2026");
        r.setSoKyThi(5);
        r.setSoCaThi(30);
        r.setLuotThiSinh(1167);
        r.setCamThi(31);
        r.setPhanCongHoanThanh(87);
        r.setPhanCongThatBai(1);
        r.setTongSucChua(1000);
        r.setLuotThiSinhCoPhong(663);
        r.tinhTyLe();

        TongQuan5NamDTO d = new TongQuan5NamDTO();
        d.setSoNam(5);
        d.setDanhSachNam(new ArrayList<>(Arrays.asList("2025-2026")));
        d.setTheoNam(new ArrayList<>(Arrays.asList(r)));
        d.setTongKyThi(5);
        d.getTheoKhoa().add(new KhoaNamDTO("=EVIL()", Arrays.asList(10L), 10, false));
        d.getTopGiangVien().add(new TopItemDTO("GV001", "@Hack", 3));
        d.getMoTa().add("Đoạn mô tả thử.");

        byte[] bytes = new TongQuan5NamExcelService().xuat(d);
        assertNotNull(bytes);
        assertNotEquals(0, bytes.length);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertEquals(4, wb.getNumberOfSheets());
            Sheet theoNam = wb.getSheet("Theo nam hoc");
            Row row = theoNam.getRow(1);
            assertEquals("2025-2026", row.getCell(0).getStringCellValue());
            assertEquals(1167.0, row.getCell(5).getNumericCellValue(), 1e-9);

            // Ô "khoa" và "giảng viên" độc hại phải là chuỗi có tiền tố ', không phải công thức
            Cell khoa = wb.getSheet("Theo khoa").getRow(1).getCell(0);
            assertEquals(CellType.STRING, khoa.getCellType());
            assertEquals("'=EVIL()", khoa.getStringCellValue());
            Cell gv = wb.getSheet("Top").getRow(2).getCell(1);
            assertEquals(CellType.STRING, gv.getCellType());
            assertEquals("'@Hack", gv.getStringCellValue());
        }
    }
}
