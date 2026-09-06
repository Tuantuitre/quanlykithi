package com.truong.quanlykythi.util;

import com.truong.quanlykythi.dto.ThiSinhImportDTO;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

public class VietnameseNameSortUtil {

    /**
     * Sắp xếp danh sách thí sinh import theo tên tiếng Việt
     */
    public static void sort(List<ThiSinhImportDTO> list) {
        // Cập nhật firstName cho mỗi DTO trước khi sort
        for (ThiSinhImportDTO dto : list) {
            dto.setFirstName(extractFirstName(dto.getHoTen()));
        }

        list.sort(new Comparator<ThiSinhImportDTO>() {
            @Override
            public int compare(ThiSinhImportDTO o1, ThiSinhImportDTO o2) {
                String name1 = removeAccents(o1.getFirstName().toLowerCase());
                String name2 = removeAccents(o2.getFirstName().toLowerCase());
                
                int nameCompare = name1.compareTo(name2);
                if (nameCompare != 0) {
                    return nameCompare;
                }
                
                // Trùng tên -> so sánh toàn bộ họ tên
                String full1 = removeAccents(o1.getHoTen().toLowerCase());
                String full2 = removeAccents(o2.getHoTen().toLowerCase());
                return full1.compareTo(full2);
            }
        });
    }

    /**
     * Lấy từ cuối cùng trong họ tên làm tên gọi chính
     */
    public static String extractFirstName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "";
        String[] parts = fullName.trim().split("\\s+");
        return parts[parts.length - 1];
    }

    /**
     * Bỏ dấu tiếng Việt
     */
    public static String removeAccents(String s) {
        if (s == null) return "";
        String temp = Normalizer.normalize(s, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        return pattern.matcher(temp).replaceAll("").replace('đ', 'd').replace('Đ', 'D');
    }
}
