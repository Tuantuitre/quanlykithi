package com.truong.quanlykythi.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NamHocUtilTest {

    @Test
    void tuNgay_ranhGioiThang7va8() {
        assertEquals("2025-2026", NamHocUtil.tuNgay(LocalDate.of(2026, 7, 31)));
        assertEquals("2026-2027", NamHocUtil.tuNgay(LocalDate.of(2026, 8, 1)));
        assertEquals("2025-2026", NamHocUtil.tuNgay(LocalDate.of(2026, 1, 1)));
        assertEquals("2025-2026", NamHocUtil.tuNgay(LocalDate.of(2025, 12, 31)));
    }

    @Test
    void tuNgay_thiHeThang7ThuocNamHocTruoc() {
        // Kỳ thi hè 07/2026 thuộc năm học 2025-2026
        assertEquals("2025-2026", NamHocUtil.tuNgay(LocalDate.of(2026, 7, 1)));
    }

    @Test
    void tuNgay_null() {
        assertNull(NamHocUtil.tuNgay(null));
    }

    @Test
    void hopLe_cacTruongHop() {
        assertTrue(NamHocUtil.hopLe("2025-2026"));
        assertFalse(NamHocUtil.hopLe(null));
        assertFalse(NamHocUtil.hopLe(""));
        assertFalse(NamHocUtil.hopLe("2025"));
        assertFalse(NamHocUtil.hopLe("2025-2027"));
        assertFalse(NamHocUtil.hopLe("2026-2025"));
        assertFalse(NamHocUtil.hopLe("20a5-2026"));
        assertFalse(NamHocUtil.hopLe(" 2025-2026"));
    }

    @Test
    void chuanHoa_giuNguyenNeuHopLe_nguocLaiSuyTuNgay() {
        assertEquals("2024-2025", NamHocUtil.chuanHoa("2024-2025", LocalDate.of(2030, 1, 1)));
        assertEquals("2024-2025", NamHocUtil.chuanHoa(" 2024-2025 ", LocalDate.of(2030, 1, 1)));
        assertEquals("2025-2026", NamHocUtil.chuanHoa("2025", LocalDate.of(2025, 12, 15)));
        assertEquals("2023-2024", NamHocUtil.chuanHoa(null, LocalDate.of(2024, 3, 10)));
        assertNull(NamHocUtil.chuanHoa(null, null));
    }

    @Test
    void danhSach_5NamTuCuDenMoi() {
        List<String> ds = NamHocUtil.danhSach("2026-2027", 5);
        assertEquals(List.of("2022-2023", "2023-2024", "2024-2025", "2025-2026", "2026-2027"), ds);
    }

    @Test
    void danhSach_soNamNhoHon1ThiLay1() {
        assertEquals(List.of("2026-2027"), NamHocUtil.danhSach("2026-2027", 0));
    }

    @Test
    void namBatDau_chuoiSaiThiNemLoi() {
        assertEquals(2025, NamHocUtil.namBatDau("2025-2026"));
        assertThrows(IllegalArgumentException.class, () -> NamHocUtil.namBatDau("2025"));
    }

    @Test
    void hienTai_ngay20thang9Nam2026() {
        assertEquals("2026-2027", NamHocUtil.hienTai(LocalDate.of(2026, 9, 20)));
    }
}
