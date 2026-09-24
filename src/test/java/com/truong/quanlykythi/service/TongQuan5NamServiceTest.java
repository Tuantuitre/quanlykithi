package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.NamHocThongKeDTO;
import com.truong.quanlykythi.dto.TongQuan5NamDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.repository.KyThiRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử logic gom số liệu của {@link TongQuan5NamService} bằng repository giả (Mockito).
 * Câu JPQL thật được kiểm ở {@code TongQuan5NamRepositoryTest}.
 */
class TongQuan5NamServiceTest {

    private static final LocalDate HOM_NAY = LocalDate.of(2026, 9, 20); // năm học hiện tại: 2026-2027

    private KyThiRepository kyThiRepo;
    private CaThiRepository caThiRepo;
    private ThiSinhRepository thiSinhRepo;
    private PhanCongCoiThiRepository phanCongRepo;
    private CaThiPhongThiRepository phongRepo;
    private KhoaRepository khoaRepo;
    private TongQuan5NamService service;

    @BeforeEach
    void setUp() {
        kyThiRepo = mock(KyThiRepository.class);
        caThiRepo = mock(CaThiRepository.class);
        thiSinhRepo = mock(ThiSinhRepository.class);
        phanCongRepo = mock(PhanCongCoiThiRepository.class);
        phongRepo = mock(CaThiPhongThiRepository.class);
        khoaRepo = mock(KhoaRepository.class);
        service = new TongQuan5NamService(kyThiRepo, caThiRepo, thiSinhRepo, phanCongRepo, phongRepo, khoaRepo);
    }

    private static KyThi ky(long id, String namHoc, LocalDate bd, KyThi.HocKy hk, KyThi.TrangThai tt) {
        return KyThi.builder().id(id).tenKyThi("Kỳ " + id).namHoc(namHoc).ngayBatDau(bd)
                .ngayKetThuc(bd.plusDays(10)).hocKy(hk).trangThai(tt).build();
    }

    private static List<Object[]> rows(Object[]... r) {
        return new ArrayList<>(Arrays.asList(r));
    }

    // ------------------------------------------------------------------------------------------
    @Test
    void cuaSo_laSoNamDaKetThucCongNamHienTai() {
        when(kyThiRepo.findAll()).thenReturn(Collections.<KyThi>emptyList());
        TongQuan5NamDTO d = service.tongHop(5, null, HOM_NAY);
        assertEquals("2026-2027", d.getNamHienTai());
        assertEquals(Arrays.asList("2021-2022", "2022-2023", "2023-2024", "2024-2025", "2025-2026", "2026-2027"),
                d.getDanhSachNam());
        assertEquals(6, d.getTheoNam().size());
        assertTrue(d.getTheoNam().get(5).isDangDienRa());
        assertFalse(d.getTheoNam().get(4).isDangDienRa());
    }

    @Test
    void khongCoKyThi_khongGoiTruyVanTongHop_vaCoMoTa() {
        when(kyThiRepo.findAll()).thenReturn(Collections.<KyThi>emptyList());
        TongQuan5NamDTO d = service.tongHop(5, null, HOM_NAY);
        assertFalse(d.isCoDuLieu());
        assertFalse(d.getMoTa().isEmpty());
        verify(caThiRepo, never()).thongKeCaThiTheoKyThi(anyList(), any(), any());
        verify(thiSinhRepo, never()).demThiSinhDuyNhat(anyList(), any());
    }

    @Test
    void soNamNgoaiKhoang_duocKep3Den5() {
        when(kyThiRepo.findAll()).thenReturn(Collections.<KyThi>emptyList());
        assertEquals(3, service.tongHop(0, null, HOM_NAY).getSoNam());
        assertEquals(5, service.tongHop(999, null, HOM_NAY).getSoNam());
        assertEquals(4 + 1, service.tongHop(4, null, HOM_NAY).getDanhSachNam().size());
    }

    @Test
    void chuanHoaThamSo() {
        assertEquals(5, TongQuan5NamService.chuanHoaSoNam(null));
        assertEquals(5, TongQuan5NamService.chuanHoaSoNam("abc"));
        assertEquals(5, TongQuan5NamService.chuanHoaSoNam("999"));
        assertEquals(3, TongQuan5NamService.chuanHoaSoNam("1"));
        assertEquals(4, TongQuan5NamService.chuanHoaSoNam(" 4 "));
        assertNull(TongQuan5NamService.chuanHoaKhoaId(null));
        assertNull(TongQuan5NamService.chuanHoaKhoaId(""));
        assertNull(TongQuan5NamService.chuanHoaKhoaId("abc"));
        assertNull(TongQuan5NamService.chuanHoaKhoaId("1 OR 1=1"));
        assertNull(TongQuan5NamService.chuanHoaKhoaId("-5"));
        assertEquals(Long.valueOf(7), TongQuan5NamService.chuanHoaKhoaId("7"));
    }

    @Test
    void khoaKhongTonTai_boLoc() {
        when(kyThiRepo.findAll()).thenReturn(Collections.<KyThi>emptyList());
        when(khoaRepo.findById(99L)).thenReturn(Optional.<Khoa>empty());
        TongQuan5NamDTO d = service.tongHop(5, 99L, HOM_NAY);
        assertNull(d.getKhoaId());
        assertNull(d.getTenKhoaLoc());
    }

    // ------------------------------------------------------------------------------------------
    @Test
    @SuppressWarnings("unchecked")
    void gomSoLieu_chuanHoaNamHoc_boKyHuy_vaTinhYoY() {
        // k1: namHoc NULL -> suy từ ngày (12/2024 => 2024-2025); k2: 2025-2026 (hè); k3: bị huỷ; k4: ngoài cửa sổ
        KyThi k1 = ky(1, null, LocalDate.of(2024, 12, 10), KyThi.HocKy.HOC_KY_1, KyThi.TrangThai.DA_KET_THUC);
        KyThi k2 = ky(2, "2025-2026", LocalDate.of(2026, 7, 1), KyThi.HocKy.HOC_KY_HE, KyThi.TrangThai.DA_KET_THUC);
        KyThi k3 = ky(3, "2025-2026", LocalDate.of(2025, 12, 1), KyThi.HocKy.HOC_KY_1, KyThi.TrangThai.DA_HUY);
        KyThi k4 = ky(4, "2010-2011", LocalDate.of(2010, 12, 1), KyThi.HocKy.HOC_KY_1, KyThi.TrangThai.DA_KET_THUC);
        when(kyThiRepo.findAll()).thenReturn(Arrays.asList(k1, k2, k3, k4));

        when(caThiRepo.thongKeCaThiTheoKyThi(anyList(), any(CaThi.TrangThaiCaThi.class), any(LocalDate.class)))
                .thenReturn(rows(new Object[]{1L, 4L, 4L}, new Object[]{2L, 2L, 2L}));
        when(thiSinhRepo.thongKeThiSinhTheoKyThi(anyList(), any(), any(ThiSinh.TrangThaiThiSinh.class)))
                .thenReturn(rows(new Object[]{1L, 100L, 2L}, new Object[]{2L, 110L, 3L}));
        when(thiSinhRepo.thongKeThiSinhCoPhongTheoKyThi(anyList()))
                .thenReturn(rows(new Object[]{1L, 80L}, new Object[]{2L, 88L}));
        when(thiSinhRepo.demThiSinhDuyNhat(anyList(), any())).thenReturn(90L);
        when(thiSinhRepo.thongKeThiSinhTheoKhoa(anyList())).thenReturn(rows(
                new Object[]{1L, 10L, "CNTT", 60L}, new Object[]{1L, 11L, "KTE", 30L}, new Object[]{1L, null, null, 10L},
                new Object[]{2L, 10L, "CNTT", 70L}, new Object[]{2L, 11L, "KTE", 40L}));
        when(thiSinhRepo.topMonThiTheoLuotThiSinh(anyList(), any(), any(Pageable.class)))
                .thenReturn(rows(new Object[]{5L, "CSDL", "Cơ sở dữ liệu", 150L}));

        when(phanCongRepo.thongKePhanCongTheoKyThi(anyList(), any())).thenReturn(rows(
                new Object[]{1L, "DA_HOAN_THANH", 8L}, new Object[]{1L, "THAT_BAI", 2L},
                new Object[]{2L, "DA_HOAN_THANH", 5L}));
        when(phanCongRepo.demGiangVienDuyNhat(anyList(), any())).thenReturn(7L);
        when(phanCongRepo.topGiangVienCoiThi(anyList(), any(), any(Pageable.class)))
                .thenReturn(rows(new Object[]{3L, "GV003", "Lê Văn C", 9L}));

        when(phongRepo.thongKeSucChuaTheoKyThi(anyList()))
                .thenReturn(rows(new Object[]{1L, 4L, 160L}, new Object[]{2L, 2L, 110L}));
        when(phongRepo.topPhongThiDuocDung(anyList(), any(Pageable.class)))
                .thenReturn(rows(new Object[]{1L, "A101", 6L}));

        TongQuan5NamDTO d = service.tongHop(5, null, HOM_NAY);

        assertEquals(1, d.getSoKyThiHuy());
        assertEquals(1, d.getSoKyThiSuyNamHoc()); // chỉ k1 phải suy năm học (k4 ngoài cửa sổ không tính)
        assertEquals(2, d.getTongKyThi());

        NamHocThongKeDTO n2425 = d.getTheoNam().get(3);
        NamHocThongKeDTO n2526 = d.getTheoNam().get(4);
        NamHocThongKeDTO n2627 = d.getTheoNam().get(5);
        assertEquals("2024-2025", n2425.getNamHoc());
        assertEquals(1, n2425.getSoKyThi());
        assertEquals(100, n2425.getLuotThiSinh());
        assertEquals(2, n2425.getCamThi());
        assertEquals(2.0, n2425.getTyLeCamThi(), 1e-9);
        assertEquals(80.0, n2425.getTyLeHoanThanhPhanCong(), 1e-9);   // 8 / (8+2)
        assertEquals(50.0, n2425.getTyLeLapDayPhong(), 1e-9);         // 80 / 160
        assertEquals(100, n2425.getLuotHocKy1());
        assertEquals(110, n2526.getLuotHocKyHe());
        assertEquals(1, n2526.getSoKyThi());                          // kỳ huỷ không tính

        // YoY 2025-2026 so với 2024-2025: (110 - 100) / 100 = +10%
        assertEquals(10.0, n2526.getYoyLuotThiSinh(), 1e-9);
        assertEquals("2024-2025", d.getNamSoSanhCu());
        assertEquals("2025-2026", d.getNamSoSanhMoi());
        assertEquals(10.0, d.getYoyLuotThiSinh(), 1e-9);

        // Năm hiện tại chưa có dữ liệu -> không có tỷ lệ giả, không có YoY
        assertTrue(n2627.isDangDienRa());
        assertFalse(n2627.isCoDuLieu());
        assertNull(n2627.getTyLeCamThi());
        assertNull(n2627.getYoyLuotThiSinh());

        assertEquals(210, d.getTongLuotThiSinh());
        assertEquals(90, d.getThiSinhDuyNhat());
        assertEquals(7, d.getGiangVienThamGia());
        assertNotNull(d.getTyLeCamThi());
        assertEquals(10, d.getSoLuotThiSinhChuaCoKhoa());

        // theo khoa: CNTT (130) trước KTE (70), "Chưa xác định khoa" luôn cuối
        assertEquals("CNTT", d.getTheoKhoa().get(0).getTenKhoa());
        assertEquals("Chưa xác định khoa", d.getTheoKhoa().get(2).getTenKhoa());
        assertTrue(d.getTheoKhoa().get(2).isChuaXacDinh());
        assertEquals(6, d.getTheoKhoa().get(0).getTheoNam().size()); // 1 giá trị/năm trong cửa sổ

        assertEquals("Cơ sở dữ liệu", d.getTopMonThi().get(0).getTen());
        assertEquals("Lê Văn C", d.getTopGiangVien().get(0).getTen());
        assertEquals("A101", d.getTopPhong().get(0).getTen());
        assertFalse(d.getMoTa().isEmpty());
    }

    @Test
    void locTheoKhoa_truyenKhoaIdXuongTruyVanThiSinhVaGiangVien() {
        Khoa khoa = new Khoa();
        khoa.setId(10L);
        khoa.setTenKhoa("CNTT");
        when(khoaRepo.findById(10L)).thenReturn(Optional.of(khoa));
        KyThi k = ky(1, "2025-2026", LocalDate.of(2025, 12, 10), KyThi.HocKy.HOC_KY_1, KyThi.TrangThai.DA_KET_THUC);
        when(kyThiRepo.findAll()).thenReturn(Collections.singletonList(k));
        when(caThiRepo.thongKeCaThiTheoKyThi(anyList(), any(), any())).thenReturn(rows(new Object[]{1L, 1L, 1L}));
        when(thiSinhRepo.thongKeThiSinhTheoKyThi(anyList(), any(), any())).thenReturn(rows(new Object[]{1L, 5L, 0L}));
        when(thiSinhRepo.demThiSinhDuyNhat(anyList(), any())).thenReturn(5L);

        TongQuan5NamDTO d = service.tongHop(5, 10L, HOM_NAY);

        assertEquals(Long.valueOf(10), d.getKhoaId());
        assertEquals("CNTT", d.getTenKhoaLoc());
        verify(thiSinhRepo).thongKeThiSinhTheoKyThi(anyList(), org.mockito.ArgumentMatchers.eq(10L), any());
        verify(phanCongRepo).thongKePhanCongTheoKyThi(anyList(), org.mockito.ArgumentMatchers.eq(10L));
        // bảng phân rã theo khoa và phòng thi KHÔNG lọc khoa
        verify(thiSinhRepo).thongKeThiSinhTheoKhoa(anyList());
    }

    @Test
    @SuppressWarnings("unchecked")
    void ketQuaSoDangIntegerHoacBigDecimal_khongLamVoCast() {
        KyThi k = ky(1, "2025-2026", LocalDate.of(2025, 12, 10), KyThi.HocKy.HOC_KY_1, KyThi.TrangThai.DA_KET_THUC);
        when(kyThiRepo.findAll()).thenReturn(Collections.singletonList(k));
        when(caThiRepo.thongKeCaThiTheoKyThi(anyList(), any(), any()))
                .thenReturn(rows(new Object[]{1L, 3L, 2})); // SUM trả Integer
        when(thiSinhRepo.thongKeThiSinhTheoKyThi(anyList(), any(), any()))
                .thenReturn(rows(new Object[]{1, 50L, new java.math.BigDecimal(1)}));
        TongQuan5NamDTO d = service.tongHop(5, null, HOM_NAY);
        assertEquals(3, d.getTheoNam().get(4).getSoCaThi());
        assertEquals(2, d.getTheoNam().get(4).getSoCaDaDienRa());
        assertEquals(1, d.getTheoNam().get(4).getCamThi());
    }
}
