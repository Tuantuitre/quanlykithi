package com.truong.quanlykythi.util;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tiện ích "năm học" (dạng {@code YYYY-YYYY}, ví dụ {@code 2025-2026}) cho báo cáo nhiều năm.
 *
 * <p>Quy ước: năm học bắt đầu từ tháng 8. Tháng 8..12 thuộc năm học {@code Y-(Y+1)}; tháng 1..7 thuộc
 * {@code (Y-1)-Y}. Vì vậy kỳ thi hè tháng 07/2026 thuộc năm học 2025-2026.
 */
public final class NamHocUtil {

    /** Tháng đầu tiên của năm học. */
    public static final int THANG_BAT_DAU_NAM_HOC = 8;

    private static final Pattern DINH_DANG = Pattern.compile("^(\\d{4})-(\\d{4})$");

    private NamHocUtil() {
    }

    /** Năm học chứa ngày {@code ngay}. Trả về null nếu {@code ngay} null. */
    public static String tuNgay(LocalDate ngay) {
        if (ngay == null) {
            return null;
        }
        int nam = ngay.getYear();
        return ngay.getMonthValue() >= THANG_BAT_DAU_NAM_HOC ? ghep(nam) : ghep(nam - 1);
    }

    /** Năm học hiện tại tính theo ngày {@code homNay}. */
    public static String hienTai(LocalDate homNay) {
        return tuNgay(homNay);
    }

    /** Chuỗi hợp lệ khi đúng dạng {@code YYYY-YYYY} và năm sau = năm trước + 1. */
    public static boolean hopLe(String namHoc) {
        if (namHoc == null) {
            return false;
        }
        Matcher m = DINH_DANG.matcher(namHoc);
        if (!m.matches()) {
            return false;
        }
        return Integer.parseInt(m.group(2)) == Integer.parseInt(m.group(1)) + 1;
    }

    /**
     * Năm học dùng để thống kê: giữ nguyên {@code namHoc} nếu hợp lệ, ngược lại suy từ
     * {@code ngayBatDau}. Trả về null khi cả hai đều không dùng được.
     */
    public static String chuanHoa(String namHoc, LocalDate ngayBatDau) {
        String s = namHoc == null ? null : namHoc.trim();
        return hopLe(s) ? s : tuNgay(ngayBatDau);
    }

    /** Năm đầu của chuỗi hợp lệ (2025-2026 -> 2025). */
    public static int namBatDau(String namHoc) {
        if (!hopLe(namHoc)) {
            throw new IllegalArgumentException("Năm học không hợp lệ: " + namHoc);
        }
        return Integer.parseInt(namHoc.substring(0, 4));
    }

    /**
     * Danh sách {@code soNam} năm học liên tiếp kết thúc ở {@code namKetThuc}, xếp từ CŨ đến MỚI.
     * Ví dụ ({@code "2026-2027", 5}) -> 2022-2023, 2023-2024, 2024-2025, 2025-2026, 2026-2027.
     */
    public static List<String> danhSach(String namKetThuc, int soNam) {
        int cuoi = namBatDau(namKetThuc);
        int n = Math.max(1, soNam);
        List<String> ds = new ArrayList<>(n);
        for (int y = cuoi - n + 1; y <= cuoi; y++) {
            ds.add(ghep(y));
        }
        return ds;
    }

    /** Năm học a có trước năm học b (cả hai phải hợp lệ). */
    public static boolean truoc(String a, String b) {
        return namBatDau(a) < namBatDau(b);
    }

    private static String ghep(int namDau) {
        return namDau + "-" + (namDau + 1);
    }
}
