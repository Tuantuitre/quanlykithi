package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.MonThi;
import com.truong.quanlykythi.entity.PhanCongCoiThi;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.entity.ThiSinh;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Kiểm chứng các câu JPQL GROUP BY của báo cáo "Tổng quan hệ thống 5 năm" trên H2 (MODE=MySQL).
 * Bộ dữ liệu nhỏ, số liệu tính tay:
 * <pre>
 *  Kỳ K1 (2024-2025): ca1 HOAN_THANH, phòng P1(50). Thí sinh: SV1(CNTT,P1) SV2(KTE,P1,CẤM) SV3(không khoa, chưa xếp phòng)
 *                      Phân công: g1(CNTT) HOÀN THÀNH, g2(KTE) THẤT BẠI
 *  Kỳ K2 (2025-2026): ca2 CHƯA HOÀN THÀNH nhưng ngày thi đã qua, phòng P1(50)+P2(30). Thí sinh: SV1(CNTT,P1) SV4(CNTT,P2)
 * </pre>
 */
@DataJpaTest
class TongQuan5NamRepositoryTest {

    private static final LocalDate HOM_NAY = LocalDate.of(2026, 9, 20);

    @Autowired private TestEntityManager em;
    @Autowired private CaThiRepository caThiRepository;
    @Autowired private ThiSinhRepository thiSinhRepository;
    @Autowired private PhanCongCoiThiRepository phanCongRepository;
    @Autowired private CaThiPhongThiRepository caThiPhongThiRepository;

    private Long k1;
    private Long k2;
    private Long khoaCntt;
    private List<Long> ids;

    @BeforeEach
    void seed() {
        Khoa cntt = em.persist(Khoa.builder().maKhoa("CNTT").tenKhoa("Công nghệ thông tin").build());
        Khoa kte = em.persist(Khoa.builder().maKhoa("KTE").tenKhoa("Kinh tế").build());
        khoaCntt = cntt.getId();

        MonThi mon = em.persist(MonThi.builder().maMon("CSDL").tenMon("Cơ sở dữ liệu").thoiLuongPhut(90).build());
        PhongThi p1 = em.persist(PhongThi.builder().tenPhong("A101").sucChua(50).build());
        PhongThi p2 = em.persist(PhongThi.builder().tenPhong("A102").sucChua(30).build());

        GiangVien g1 = em.persist(GiangVien.builder().maGv("GV001").hoTen("Nguyễn Văn A").khoa(cntt).build());
        GiangVien g2 = em.persist(GiangVien.builder().maGv("GV002").hoTen("Trần Thị B").khoa(kte).build());

        KyThi ky1 = em.persist(KyThi.builder().tenKyThi("K1").namHoc("2024-2025").hocKy(KyThi.HocKy.HOC_KY_1)
                .ngayBatDau(LocalDate.of(2024, 12, 1)).ngayKetThuc(LocalDate.of(2024, 12, 20))
                .trangThai(KyThi.TrangThai.DA_KET_THUC).build());
        KyThi ky2 = em.persist(KyThi.builder().tenKyThi("K2").namHoc("2025-2026").hocKy(KyThi.HocKy.HOC_KY_1)
                .ngayBatDau(LocalDate.of(2025, 12, 1)).ngayKetThuc(LocalDate.of(2025, 12, 20))
                .trangThai(KyThi.TrangThai.DA_KET_THUC).build());
        k1 = ky1.getId();
        k2 = ky2.getId();
        ids = Arrays.asList(k1, k2);

        KyThiMonThi km1 = em.persist(KyThiMonThi.builder().kyThi(ky1).monThi(mon).ngayThi(LocalDate.of(2024, 12, 10)).build());
        KyThiMonThi km2 = em.persist(KyThiMonThi.builder().kyThi(ky2).monThi(mon).ngayThi(LocalDate.of(2025, 12, 10)).build());

        CaThi ca1 = em.persist(CaThi.builder().kyThiMonThi(km1).gioBatDau(LocalTime.of(7, 30)).gioKetThuc(LocalTime.of(9, 0))
                .trangThai(CaThi.TrangThaiCaThi.HOAN_THANH).build());
        CaThi ca2 = em.persist(CaThi.builder().kyThiMonThi(km2).gioBatDau(LocalTime.of(7, 30)).gioKetThuc(LocalTime.of(9, 0))
                .trangThai(CaThi.TrangThaiCaThi.CHUA_HOAN_THANH).build());

        em.persist(CaThiPhongThi.builder().caThi(ca1).phongThi(p1).build());
        em.persist(CaThiPhongThi.builder().caThi(ca2).phongThi(p1).build());
        em.persist(CaThiPhongThi.builder().caThi(ca2).phongThi(p2).build());

        em.persist(ts("SV1", ca1, p1, cntt, ThiSinh.TrangThaiThiSinh.BINH_THUONG));
        em.persist(ts("SV2", ca1, p1, kte, ThiSinh.TrangThaiThiSinh.CAM_THI));
        em.persist(ts("SV3", ca1, null, null, ThiSinh.TrangThaiThiSinh.BINH_THUONG));
        em.persist(ts("SV1", ca2, p1, cntt, ThiSinh.TrangThaiThiSinh.BINH_THUONG));
        em.persist(ts("SV4", ca2, p2, cntt, ThiSinh.TrangThaiThiSinh.BINH_THUONG));

        em.persist(PhanCongCoiThi.builder().giangVien(g1).caThi(ca1).phongThi(p1)
                .vaiTro(PhanCongCoiThi.VaiTroGiamThi.GIAM_THI_1).trangThai(PhanCongCoiThi.TrangThaiGiamThi.DA_HOAN_THANH).build());
        em.persist(PhanCongCoiThi.builder().giangVien(g2).caThi(ca1).phongThi(p1)
                .vaiTro(PhanCongCoiThi.VaiTroGiamThi.GIAM_THI_2).trangThai(PhanCongCoiThi.TrangThaiGiamThi.THAT_BAI).build());
        em.flush();
        em.clear();
    }

    private static ThiSinh ts(String ma, CaThi ca, PhongThi phong, Khoa khoa, ThiSinh.TrangThaiThiSinh tt) {
        return ThiSinh.builder().maSv(ma).hoTen("Thí sinh " + ma).caThi(ca).phongThi(phong).khoa(khoa).trangThai(tt).build();
    }

    private static Map<Long, Object[]> theoKy(List<Object[]> rows) {
        Map<Long, Object[]> m = new HashMap<>();
        for (Object[] r : rows) {
            m.put(((Number) r[0]).longValue(), r);
        }
        return m;
    }

    private static long n(Object o) {
        return ((Number) o).longValue();
    }

    @Test
    void caThi_demTongVaSoCaDaDienRa_theoNgayHoacTrangThai() {
        Map<Long, Object[]> m = theoKy(caThiRepository.thongKeCaThiTheoKyThi(ids, CaThi.TrangThaiCaThi.HOAN_THANH, HOM_NAY));
        assertEquals(1, n(m.get(k1)[1]));
        assertEquals(1, n(m.get(k1)[2]));   // HOAN_THANH
        assertEquals(1, n(m.get(k2)[1]));
        assertEquals(1, n(m.get(k2)[2]));   // chưa đánh dấu HOAN_THANH nhưng ngày thi < hôm nay
        // Nếu "hôm nay" là trước ngày thi của K2 thì ca đó chưa diễn ra
        Map<Long, Object[]> truoc = theoKy(caThiRepository.thongKeCaThiTheoKyThi(ids, CaThi.TrangThaiCaThi.HOAN_THANH, LocalDate.of(2025, 1, 1)));
        assertEquals(0, n(truoc.get(k2)[2]));
    }

    @Test
    void thiSinh_luotVaCamThi_khongLocVaLocKhoa() {
        Map<Long, Object[]> tatCa = theoKy(thiSinhRepository.thongKeThiSinhTheoKyThi(ids, null, ThiSinh.TrangThaiThiSinh.CAM_THI));
        assertEquals(3, n(tatCa.get(k1)[1]));
        assertEquals(1, n(tatCa.get(k1)[2]));
        assertEquals(2, n(tatCa.get(k2)[1]));
        assertEquals(0, n(tatCa.get(k2)[2]));

        Map<Long, Object[]> locCntt = theoKy(thiSinhRepository.thongKeThiSinhTheoKyThi(ids, khoaCntt, ThiSinh.TrangThaiThiSinh.CAM_THI));
        assertEquals(1, n(locCntt.get(k1)[1]));
        assertEquals(2, n(locCntt.get(k2)[1]));
    }

    @Test
    void thiSinhDuyNhat_demDistinctMaSv() {
        assertEquals(4, thiSinhRepository.demThiSinhDuyNhat(ids, null));   // SV1..SV4 (SV1 thi 2 lần)
        assertEquals(3, thiSinhRepository.demThiSinhDuyNhat(Arrays.asList(k1), null));
        assertEquals(2, thiSinhRepository.demThiSinhDuyNhat(ids, khoaCntt)); // SV1, SV4
    }

    @Test
    void theoKhoa_gomCaThiSinhChuaCoKhoa() {
        List<Object[]> rows = thiSinhRepository.thongKeThiSinhTheoKhoa(Arrays.asList(k1));
        long tong = 0;
        long chuaCoKhoa = 0;
        for (Object[] r : rows) {
            tong += n(r[3]);
            if (r[1] == null) {
                assertNull(r[2]);
                chuaCoKhoa += n(r[3]);
            }
        }
        assertEquals(3, tong);
        assertEquals(1, chuaCoKhoa);
        assertEquals(3, rows.size()); // CNTT, KTE, chưa xác định
    }

    @Test
    void thiSinhCoPhong_chiDemThiSinhDaXepPhong() {
        Map<Long, Object[]> m = theoKy(thiSinhRepository.thongKeThiSinhCoPhongTheoKyThi(ids));
        assertEquals(2, n(m.get(k1)[1]));   // SV3 chưa xếp phòng
        assertEquals(2, n(m.get(k2)[1]));
    }

    @Test
    void topMonThi_xepGiamDanTheoLuot() {
        List<Object[]> top = thiSinhRepository.topMonThiTheoLuotThiSinh(ids, null, PageRequest.of(0, 10));
        assertEquals(1, top.size());
        assertEquals("CSDL", top.get(0)[1]);
        assertEquals(5, n(top.get(0)[3]));
    }

    @Test
    void phanCong_theoTrangThai_vaLocTheoKhoaCuaGiangVien() {
        List<Object[]> tatCa = phanCongRepository.thongKePhanCongTheoKyThi(ids, null);
        long hoanThanh = 0;
        long thatBai = 0;
        for (Object[] r : tatCa) {
            if ("DA_HOAN_THANH".equals(String.valueOf(r[1]))) {
                hoanThanh += n(r[2]);
            } else if ("THAT_BAI".equals(String.valueOf(r[1]))) {
                thatBai += n(r[2]);
            }
        }
        assertEquals(1, hoanThanh);
        assertEquals(1, thatBai);

        List<Object[]> chiCntt = phanCongRepository.thongKePhanCongTheoKyThi(ids, khoaCntt);
        assertEquals(1, chiCntt.size());
        assertEquals("DA_HOAN_THANH", String.valueOf(chiCntt.get(0)[1]));

        assertEquals(2, phanCongRepository.demGiangVienDuyNhat(ids, null));
        assertEquals(1, phanCongRepository.demGiangVienDuyNhat(ids, khoaCntt));

        List<Object[]> top = phanCongRepository.topGiangVienCoiThi(ids, null, PageRequest.of(0, 10));
        assertEquals(2, top.size());
        assertEquals(1, n(top.get(0)[3]));
    }

    @Test
    void phong_sucChuaVaTopPhong() {
        Map<Long, Object[]> m = theoKy(caThiPhongThiRepository.thongKeSucChuaTheoKyThi(ids));
        assertEquals(1, n(m.get(k1)[1]));
        assertEquals(50, n(m.get(k1)[2]));
        assertEquals(2, n(m.get(k2)[1]));
        assertEquals(80, n(m.get(k2)[2]));

        List<Object[]> top = caThiPhongThiRepository.topPhongThiDuocDung(ids, PageRequest.of(0, 5));
        assertEquals("A101", top.get(0)[1]);   // dùng 2 lượt (ca1 + ca2)
        assertEquals(2, n(top.get(0)[2]));
    }
}
