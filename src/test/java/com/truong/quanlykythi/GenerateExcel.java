package com.truong.quanlykythi;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import java.util.Random;

public class GenerateExcel {
    public static void main(String[] args) {
        String[] ho = {"Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Huỳnh", "Phan", "Vũ", "Võ"};
        String[] dem = {"Văn", "Thị", "Ngọc", "Hữu", "Minh", "Thu", "Xuân"};
        String[] ten = {"Anh", "Bình", "Châu", "Dũng", "Dương", "Giang", "Hà", "Hải"};
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("ThiSinh");
            
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("STT");
            headerRow.createCell(1).setCellValue("Mã SV");
            headerRow.createCell(2).setCellValue("Họ và tên");
            headerRow.createCell(3).setCellValue("Ngày sinh");
            headerRow.createCell(4).setCellValue("Lớp");
            headerRow.createCell(5).setCellValue("Môn thi");
            
            Random rand = new Random();
            for (int i = 1; i <= 100; i++) {
                Row row = sheet.createRow(i);
                row.createCell(0).setCellValue(String.valueOf(i));
                row.createCell(1).setCellValue(String.format("SV24%04d", i));
                
                String hoTen = ho[rand.nextInt(ho.length)] + " " + dem[rand.nextInt(dem.length)] + " " + ten[rand.nextInt(ten.length)];
                row.createCell(2).setCellValue(hoTen);
                
                String ngaySinh = String.format("%02d/%02d/2004", rand.nextInt(28) + 1, rand.nextInt(12) + 1);
                row.createCell(3).setCellValue(ngaySinh);
                row.createCell(4).setCellValue("CNTT0" + (rand.nextInt(4) + 1));
                row.createCell(5).setCellValue("Môn tự chọn");
            }
            
            String outPath = "D:/GITHUB/hethongquanlykythi/danh_sach_100_thi_sinh.xlsx";
            try (FileOutputStream fos = new FileOutputStream(outPath)) {
                workbook.write(fos);
            }
            System.out.println("Tạo thành công: " + outPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}