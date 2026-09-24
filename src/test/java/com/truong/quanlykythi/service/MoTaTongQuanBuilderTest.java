package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KhoaNamDTO;
import com.truong.quanlykythi.dto.NamHocThongKeDTO;
import com.truong.quanlykythi.dto.TongQuan5NamDTO;
import com.truong.quanlykythi.dto.TopItemDTO;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoTaTongQuanBuilderTest {

    private static NamHocThongKeDTO nam(String ten, boolean dangDienRa, long luot, long ca) {
        NamHocThongKeDTO r = new NamHocThongKeDTO();
        r.setNamHoc(ten);
        r.setDangDienRa(dangDienRa);
        r.setSoKyThi(luot > 0 ? 2 : 0);
        r.setSoCaThi(ca);
        r.setLuotThiSinh(luot);
        r.tinhTyLe();
        return r;
    }

    private static TongQuan5NamDTO dto(NamHocThongKeDTO... rows) {
        TongQuan5NamDTO d = new TongQuan5NamDTO();
        List<String> ds = new ArrayList<>();
        for (NamHocThongKeDTO r : rows) {
            ds.add(r.getNamHoc());
        }
        d.setDanhSachNam(ds);
        d.setSoNam(rows.length);
        d.setTheoNam(new ArrayList<>(Arrays.asList(rows)));
        long luot = 0;
        for (NamHocThongKeDTO r : rows) {
            luot += r.getLuotThiSinh();
            d.setTongKyThi(d.getTongKyThi() + r.getSoKyThi());
            d.setTongCaThi(d.getTongCaThi() + r.getSoCaThi());
        }
        d.setTongLuotThiSinh(luot);
        return d;
    }

    private static String gop(List<String> ds) {
        return String.join(" | ", ds);
    }

    @Test
    void nullHoacKhongCoNam_traRong() {
        assertTrue(MoTaTongQuanBuilder.build(null).isEmpty());
        assertTrue(MoTaTongQuanBuilder.build(new TongQuan5NamDTO()).isEmpty());
    }

    @Test
    void khongCoKyThi_baoChuaCoDuLieu_khongIn0Phantram() {
        TongQuan5NamDTO d = dto(nam("2025-2026", false, 0, 0), nam("2026-2027", true, 0, 0));
        String s = gop(MoTaTongQuanBuilder.build(d));
        assertTrue(s.contains("chưa ghi nhận kỳ thi nào"), s);
        assertFalse(s.contains("%"), s);
    }

    @Test
    void tangTruong_yoyDuong() {
        TongQuan5NamDTO d = dto(nam("2024-2025", false, 1000, 30), nam("2025-2026", false, 1100, 33),
                nam("2026-2027", true, 0, 0));
        d.setNamSoSanhCu("2024-2025");
        d.setNamSoSanhMoi("2025-2026");
        d.setYoyLuotThiSinh(10.0);
        String s = gop(MoTaTongQuanBuilder.build(d));
        assertTrue(s.contains("tăng 10,0%"), s);
        assertTrue(s.contains("đang diễn ra"), s);
        assertTrue(s.contains("nhiều lượt thí sinh nhất"), s);
    }

    @Test
    void giamXuong_yoyAm() {
        TongQuan5NamDTO d = dto(nam("2024-2025", false, 1000, 30), nam("2025-2026", false, 900, 28));
        d.setNamSoSanhCu("2024-2025");
        d.setNamSoSanhMoi("2025-2026");
        d.setYoyLuotThiSinh(-10.0);
        assertTrue(gop(MoTaTongQuanBuilder.build(d)).contains("giảm 10,0%"));
    }

    @Test
    void duoiNguong2Phantram_ganNhuKhongDoi() {
        TongQuan5NamDTO d = dto(nam("2024-2025", false, 1000, 30), nam("2025-2026", false, 1010, 30));
        d.setNamSoSanhCu("2024-2025");
        d.setNamSoSanhMoi("2025-2026");
        d.setYoyLuotThiSinh(1.0);
        assertTrue(gop(MoTaTongQuanBuilder.build(d)).contains("gần như không đổi"));
    }

    @Test
    void chiCoMotNamDaKetThuc_khongSoSanhXuHuong() {
        TongQuan5NamDTO d = dto(nam("2025-2026", false, 1000, 30), nam("2026-2027", true, 20, 1));
        String s = gop(MoTaTongQuanBuilder.build(d));
        assertTrue(s.contains("chưa đủ căn cứ để so sánh"), s);
        assertFalse(s.contains("tăng"), s);
    }

    @Test
    void khoaLonNhat_boQuaNhomChuaXacDinh() {
        TongQuan5NamDTO d = dto(nam("2025-2026", false, 100, 3));
        d.setTheoKhoa(new ArrayList<>(Arrays.asList(
                new KhoaNamDTO("Chưa xác định khoa", Arrays.asList(60L), 60, true),
                new KhoaNamDTO("CNTT", Arrays.asList(30L), 30, false),
                new KhoaNamDTO("KTE", Arrays.asList(10L), 10, false))));
        String s = gop(MoTaTongQuanBuilder.build(d));
        assertTrue(s.contains("Khoa CNTT chiếm tỷ trọng lớn nhất"), s);
        assertTrue(s.contains("30,0%"), s);
    }

    @Test
    void giangVienVaPhong_vaGhiChuDuLieu() {
        TongQuan5NamDTO d = dto(nam("2025-2026", false, 100, 3));
        d.setTopGiangVien(new ArrayList<>(Arrays.asList(new TopItemDTO("GV001", "Nguyễn Văn Minh", 12))));
        d.setGiangVienThamGia(9);
        d.setTyLeHoanThanhPhanCong(97.5);
        d.setTyLeLapDayPhongTrungBinh(70.0);
        d.getTheoNam().get(0).setTongSucChua(100);
        d.getTheoNam().get(0).setLuotThiSinhCoPhong(70);
        d.getTheoNam().get(0).tinhTyLe();
        d.setSoKyThiHuy(1);
        d.setSoKyThiSuyNamHoc(2);
        d.setSoLuotThiSinhChuaCoKhoa(5);
        String s = gop(MoTaTongQuanBuilder.build(d));
        assertTrue(s.contains("Nguyễn Văn Minh (12 lượt)"), s);
        assertTrue(s.contains("trong tổng số 9 giảng viên"), s);
        assertTrue(s.contains("97,5%"), s);
        assertTrue(s.contains("lấp đầy phòng thi trung bình là 70,0%"), s);
        assertTrue(s.contains("cao nhất ở năm 2025-2026"), s);
        assertTrue(s.contains("1 kỳ thi đã bị huỷ"), s);
        assertTrue(s.contains("2 kỳ thi chưa ghi đúng năm học"), s);
        assertTrue(s.contains("5 lượt thí sinh chưa gán khoa"), s);
    }

    @Test
    void locTheoKhoa_coCauGiaiThichPhamVi() {
        TongQuan5NamDTO d = dto(nam("2025-2026", false, 100, 3));
        d.setTenKhoaLoc("Công nghệ thông tin");
        String first = MoTaTongQuanBuilder.build(d).get(0);
        assertTrue(first.contains("chỉ tính riêng khoa Công nghệ thông tin"), first);
    }

    @Test
    void dinhDangSoTheoKieuViet() {
        assertEquals("1.234", MoTaTongQuanBuilder.so(1234));
        assertEquals("12,3", MoTaTongQuanBuilder.pt(12.34));
    }

    @Test
    void namKhongCoDuLieuTrongCuaSo_khongLamHongTinhToan() {
        TongQuan5NamDTO d = dto(nam("2022-2023", false, 0, 0), nam("2023-2024", false, 800, 20),
                nam("2024-2025", false, 0, 0), nam("2025-2026", false, 900, 25));
        d.setNamSoSanhCu("2023-2024");
        d.setNamSoSanhMoi("2025-2026");
        d.setYoyLuotThiSinh(12.5);
        String s = gop(MoTaTongQuanBuilder.build(d));
        assertTrue(s.contains("tăng 12,5%"), s);
        assertFalse(s.contains("NaN"), s);
        assertFalse(s.contains("null"), s);
    }
}
