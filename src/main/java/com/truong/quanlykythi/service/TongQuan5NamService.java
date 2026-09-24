package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KhoaNamDTO;
import com.truong.quanlykythi.dto.NamHocThongKeDTO;
import com.truong.quanlykythi.dto.TongQuan5NamDTO;
import com.truong.quanlykythi.dto.TopItemDTO;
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
import com.truong.quanlykythi.util.NamHocUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Báo cáo "Tổng quan hệ thống 5 năm" cho vai trò QUẢN LÝ: tổng hợp hoạt động tổ chức thi của N năm học
 * ĐÃ KẾT THÚC gần nhất (mặc định 5) đặt cạnh năm học HIỆN TẠI để so sánh quá khứ với hiện tại.
 *
 * <p>Quy tắc số liệu (xem docs/chuc-nang/3.12-tong-quan-5-nam.md):
 * <ul>
 *   <li>Năm học lấy từ {@code ky_thi.nam_hoc}; nếu NULL/sai định dạng thì suy từ ngày bắt đầu
 *       ({@link NamHocUtil}).</li>
 *   <li>Kỳ thi {@code DA_HUY} không tính vào số liệu, chỉ đếm riêng.</li>
 *   <li>"Lượt thí sinh" = số dòng thi_sinh; "thí sinh duy nhất" = COUNT(DISTINCT ma_sv).</li>
 *   <li>Ca thi "đã diễn ra" = HOAN_THANH hoặc ngày thi đã qua.</li>
 *   <li>Bộ lọc khoa chỉ áp cho số liệu thí sinh &amp; giảng viên; kỳ thi/ca thi/phòng là toàn hệ thống.</li>
 *   <li>Mọi truy vấn dùng GROUP BY theo tập kỳ thi (không lặp N+1).</li>
 * </ul>
 */
@Service
public class TongQuan5NamService {

    public static final int SO_NAM_MIN = 3;
    public static final int SO_NAM_MAX = 5;
    public static final int SO_NAM_MAC_DINH = 5;

    private static final String NHAN_CHUA_XAC_DINH_KHOA = "Chưa xác định khoa";

    private final KyThiRepository kyThiRepository;
    private final CaThiRepository caThiRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final KhoaRepository khoaRepository;

    public TongQuan5NamService(KyThiRepository kyThiRepository,
                               CaThiRepository caThiRepository,
                               ThiSinhRepository thiSinhRepository,
                               PhanCongCoiThiRepository phanCongCoiThiRepository,
                               CaThiPhongThiRepository caThiPhongThiRepository,
                               KhoaRepository khoaRepository) {
        this.kyThiRepository = kyThiRepository;
        this.caThiRepository = caThiRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.khoaRepository = khoaRepository;
    }

    /** Ép số năm về [3, 5]; giá trị không hợp lệ -> mặc định 5. */
    public static int chuanHoaSoNam(String raw) {
        if (raw == null) {
            return SO_NAM_MAC_DINH;
        }
        try {
            int n = Integer.parseInt(raw.trim());
            return Math.max(SO_NAM_MIN, Math.min(SO_NAM_MAX, n));
        } catch (NumberFormatException e) {
            return SO_NAM_MAC_DINH;
        }
    }

    /** Đọc khoaId từ chuỗi tham số; không phải số dương -> null (không lọc). */
    public static Long chuanHoaKhoaId(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            long v = Long.parseLong(raw.trim());
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public TongQuan5NamDTO tongHop(int soNam, Long khoaId) {
        return tongHop(soNam, khoaId, LocalDate.now());
    }

    /** Bản có tham số ngày "hôm nay" để kiểm thử xác định. */
    public TongQuan5NamDTO tongHop(int soNam, Long khoaId, LocalDate homNay) {
        int n = Math.max(SO_NAM_MIN, Math.min(SO_NAM_MAX, soNam));
        String namHienTai = NamHocUtil.hienTai(homNay);
        // n năm học ĐÃ KẾT THÚC gần nhất + năm học hiện tại (so sánh "quá khứ" với "hiện tại")
        List<String> danhSachNam = NamHocUtil.danhSach(namHienTai, n + 1);

        // Bộ lọc khoa: bỏ qua nếu khoa không tồn tại
        String tenKhoaLoc = null;
        Long khoaLoc = null;
        if (khoaId != null) {
            Khoa khoa = khoaRepository.findById(khoaId).orElse(null);
            if (khoa != null) {
                khoaLoc = khoa.getId();
                tenKhoaLoc = khoa.getTenKhoa();
            }
        }

        TongQuan5NamDTO dto = new TongQuan5NamDTO();
        dto.setSoNam(n);
        dto.setNamHienTai(namHienTai);
        dto.setDanhSachNam(danhSachNam);
        dto.setKhoaId(khoaLoc);
        dto.setTenKhoaLoc(tenKhoaLoc);

        // ---- 1. Gom kỳ thi theo năm học (chuẩn hoá + loại DA_HUY) ----
        Map<String, List<KyThi>> kyThiTheoNam = new LinkedHashMap<>();
        for (String nam : danhSachNam) {
            kyThiTheoNam.put(nam, new ArrayList<>());
        }
        long soHuy = 0;
        long soSuyNam = 0;
        for (KyThi k : kyThiRepository.findAll()) {
            String nam = NamHocUtil.chuanHoa(k.getNamHoc(), k.getNgayBatDau());
            if (nam == null || !kyThiTheoNam.containsKey(nam)) {
                continue;
            }
            if (k.getTrangThai() == KyThi.TrangThai.DA_HUY) {
                soHuy++;
                continue;
            }
            if (!NamHocUtil.hopLe(k.getNamHoc() == null ? null : k.getNamHoc().trim())) {
                soSuyNam++;
            }
            kyThiTheoNam.get(nam).add(k);
        }
        dto.setSoKyThiHuy(soHuy);
        dto.setSoKyThiSuyNamHoc(soSuyNam);

        // Bản đồ kyThiId -> năm học, tập id toàn cửa sổ
        Map<Long, String> namCuaKyThi = new HashMap<>();
        List<Long> tatCaId = new ArrayList<>();
        for (Map.Entry<String, List<KyThi>> e : kyThiTheoNam.entrySet()) {
            for (KyThi k : e.getValue()) {
                namCuaKyThi.put(k.getId(), e.getKey());
                tatCaId.add(k.getId());
            }
        }

        // ---- 2. Khởi tạo dòng theo năm ----
        Map<String, NamHocThongKeDTO> dong = new LinkedHashMap<>();
        for (String nam : danhSachNam) {
            NamHocThongKeDTO r = new NamHocThongKeDTO();
            r.setNamHoc(nam);
            r.setDangDienRa(nam.equals(namHienTai));
            r.setSoKyThi(kyThiTheoNam.get(nam).size());
            dong.put(nam, r);
        }
        dto.setTheoNam(new ArrayList<>(dong.values()));

        if (tatCaId.isEmpty()) {
            dto.setMoTa(MoTaTongQuanBuilder.build(dto));
            return dto;
        }

        // ---- 3. Truy vấn tổng hợp (GROUP BY, không N+1) ----
        Map<Long, KyThi> kyThiTheoId = new HashMap<>();
        for (List<KyThi> ds : kyThiTheoNam.values()) {
            for (KyThi k : ds) {
                kyThiTheoId.put(k.getId(), k);
            }
        }

        for (Object[] row : caThiRepository.thongKeCaThiTheoKyThi(tatCaId, CaThi.TrangThaiCaThi.HOAN_THANH, homNay)) {
            NamHocThongKeDTO r = dong.get(namCuaKyThi.get(soLong(row[0])));
            if (r != null) {
                r.setSoCaThi(r.getSoCaThi() + soLong(row[1]));
                r.setSoCaDaDienRa(r.getSoCaDaDienRa() + soLong(row[2]));
            }
        }

        for (Object[] row : thiSinhRepository.thongKeThiSinhTheoKyThi(tatCaId, khoaLoc, ThiSinh.TrangThaiThiSinh.CAM_THI)) {
            Long kyId = soLong(row[0]);
            NamHocThongKeDTO r = dong.get(namCuaKyThi.get(kyId));
            if (r == null) {
                continue;
            }
            long luot = soLong(row[1]);
            r.setLuotThiSinh(r.getLuotThiSinh() + luot);
            r.setCamThi(r.getCamThi() + soLong(row[2]));
            KyThi k = kyThiTheoId.get(kyId);
            KyThi.HocKy hk = k == null ? null : k.getHocKy();
            if (hk == KyThi.HocKy.HOC_KY_1) {
                r.setLuotHocKy1(r.getLuotHocKy1() + luot);
            } else if (hk == KyThi.HocKy.HOC_KY_2) {
                r.setLuotHocKy2(r.getLuotHocKy2() + luot);
            } else if (hk == KyThi.HocKy.HOC_KY_HE) {
                r.setLuotHocKyHe(r.getLuotHocKyHe() + luot);
            } else {
                r.setLuotHocKyKhac(r.getLuotHocKyKhac() + luot);
            }
        }

        for (Object[] row : phanCongCoiThiRepository.thongKePhanCongTheoKyThi(tatCaId, khoaLoc)) {
            NamHocThongKeDTO r = dong.get(namCuaKyThi.get(soLong(row[0])));
            if (r == null) {
                continue;
            }
            long so = soLong(row[2]);
            r.setLuotCoiThi(r.getLuotCoiThi() + so);
            String tt = String.valueOf(row[1]);
            if ("DA_HOAN_THANH".equals(tt)) {
                r.setPhanCongHoanThanh(r.getPhanCongHoanThanh() + so);
            } else if ("THAT_BAI".equals(tt)) {
                r.setPhanCongThatBai(r.getPhanCongThatBai() + so);
            } else {
                r.setPhanCongChuaXacNhan(r.getPhanCongChuaXacNhan() + so);
            }
        }

        for (Object[] row : caThiPhongThiRepository.thongKeSucChuaTheoKyThi(tatCaId)) {
            NamHocThongKeDTO r = dong.get(namCuaKyThi.get(soLong(row[0])));
            if (r != null) {
                r.setTongSucChua(r.getTongSucChua() + soLong(row[2]));
            }
        }
        for (Object[] row : thiSinhRepository.thongKeThiSinhCoPhongTheoKyThi(tatCaId)) {
            NamHocThongKeDTO r = dong.get(namCuaKyThi.get(soLong(row[0])));
            if (r != null) {
                r.setLuotThiSinhCoPhong(r.getLuotThiSinhCoPhong() + soLong(row[1]));
            }
        }

        // Số duy nhất theo từng năm (không cộng dồn được từ kỳ thi)
        for (String nam : danhSachNam) {
            List<Long> ids = idsCuaNam(kyThiTheoNam.get(nam));
            if (ids.isEmpty()) {
                continue;
            }
            NamHocThongKeDTO r = dong.get(nam);
            r.setThiSinhDuyNhat(thiSinhRepository.demThiSinhDuyNhat(ids, khoaLoc));
            r.setGiangVienThamGia(phanCongCoiThiRepository.demGiangVienDuyNhat(ids, khoaLoc));
        }
        for (NamHocThongKeDTO r : dong.values()) {
            r.tinhTyLe();
        }
        tinhYoY(dto);

        // ---- 4. KPI toàn giai đoạn ----
        long tongPcHoanThanh = 0;
        long tongPc = 0;
        long tongSucChua = 0;
        long tongCoPhong = 0;
        for (NamHocThongKeDTO r : dong.values()) {
            dto.setTongKyThi(dto.getTongKyThi() + r.getSoKyThi());
            dto.setTongCaThi(dto.getTongCaThi() + r.getSoCaThi());
            dto.setTongCaDaDienRa(dto.getTongCaDaDienRa() + r.getSoCaDaDienRa());
            dto.setTongLuotThiSinh(dto.getTongLuotThiSinh() + r.getLuotThiSinh());
            dto.setTongLuotCoiThi(dto.getTongLuotCoiThi() + r.getLuotCoiThi());
            tongPcHoanThanh += r.getPhanCongHoanThanh();
            tongPc += r.getPhanCongHoanThanh() + r.getPhanCongThatBai() + r.getPhanCongChuaXacNhan();
            tongSucChua += r.getTongSucChua();
            tongCoPhong += r.getLuotThiSinhCoPhong();
        }
        long tongCam = 0;
        for (NamHocThongKeDTO r : dong.values()) {
            tongCam += r.getCamThi();
        }
        dto.setThiSinhDuyNhat(thiSinhRepository.demThiSinhDuyNhat(tatCaId, khoaLoc));
        dto.setGiangVienThamGia(phanCongCoiThiRepository.demGiangVienDuyNhat(tatCaId, khoaLoc));
        dto.setTyLeCamThi(dto.getTongLuotThiSinh() > 0 ? tongCam * 100.0 / dto.getTongLuotThiSinh() : null);
        dto.setTyLeHoanThanhPhanCong(tongPc > 0 ? tongPcHoanThanh * 100.0 / tongPc : null);
        dto.setTyLeLapDayPhongTrungBinh(tongSucChua > 0 ? tongCoPhong * 100.0 / tongSucChua : null);

        // ---- 5. Phân rã theo khoa (không lọc) ----
        dto.setTheoKhoa(xayDungTheoKhoa(tatCaId, danhSachNam, namCuaKyThi, dto));

        // ---- 6. Top N ----
        for (Object[] row : phanCongCoiThiRepository.topGiangVienCoiThi(tatCaId, khoaLoc, PageRequest.of(0, 10))) {
            dto.getTopGiangVien().add(new TopItemDTO(String.valueOf(row[1]), String.valueOf(row[2]), soLong(row[3])));
        }
        for (Object[] row : thiSinhRepository.topMonThiTheoLuotThiSinh(tatCaId, khoaLoc, PageRequest.of(0, 10))) {
            dto.getTopMonThi().add(new TopItemDTO(String.valueOf(row[1]), String.valueOf(row[2]), soLong(row[3])));
        }
        for (Object[] row : caThiPhongThiRepository.topPhongThiDuocDung(tatCaId, PageRequest.of(0, 5))) {
            dto.getTopPhong().add(new TopItemDTO(null, String.valueOf(row[1]), soLong(row[2])));
        }

        dto.setMoTa(MoTaTongQuanBuilder.build(dto));
        return dto;
    }

    // ------------------------------------------------------------------------------------------
    private List<KhoaNamDTO> xayDungTheoKhoa(List<Long> tatCaId, List<String> danhSachNam,
                                             Map<Long, String> namCuaKyThi, TongQuan5NamDTO dto) {
        Map<String, long[]> theoKhoa = new LinkedHashMap<>();
        long chuaCoKhoa = 0;
        for (Object[] row : thiSinhRepository.thongKeThiSinhTheoKhoa(tatCaId)) {
            String nam = namCuaKyThi.get(soLong(row[0]));
            int idx = danhSachNam.indexOf(nam);
            if (idx < 0) {
                continue;
            }
            boolean chuaXacDinh = row[1] == null;
            String ten = chuaXacDinh ? NHAN_CHUA_XAC_DINH_KHOA : String.valueOf(row[2]);
            long luot = soLong(row[3]);
            theoKhoa.computeIfAbsent(ten, t -> new long[danhSachNam.size()])[idx] += luot;
            if (chuaXacDinh) {
                chuaCoKhoa += luot;
            }
        }
        dto.setSoLuotThiSinhChuaCoKhoa(chuaCoKhoa);

        List<KhoaNamDTO> kq = new ArrayList<>();
        for (Map.Entry<String, long[]> e : theoKhoa.entrySet()) {
            List<Long> theoNam = new ArrayList<>();
            long tong = 0;
            for (long v : e.getValue()) {
                theoNam.add(v);
                tong += v;
            }
            kq.add(new KhoaNamDTO(e.getKey(), theoNam, tong, NHAN_CHUA_XAC_DINH_KHOA.equals(e.getKey())));
        }
        // Khoa lớn trước; nhóm "Chưa xác định khoa" luôn cuối
        kq.sort(Comparator.comparing(KhoaNamDTO::isChuaXacDinh)
                .thenComparing(Comparator.comparingLong(KhoaNamDTO::getTong).reversed())
                .thenComparing(KhoaNamDTO::getTenKhoa));
        return kq;
    }

    /**
     * Tăng/giảm % lượt thí sinh: (1) mỗi năm so với năm liền trước khi cả hai đều đã kết thúc và có
     * dữ liệu; (2) cặp 2 năm ĐÃ KẾT THÚC có dữ liệu gần nhất dùng cho đoạn mô tả.
     */
    private void tinhYoY(TongQuan5NamDTO dto) {
        NamHocThongKeDTO truoc = null;
        List<NamHocThongKeDTO> hoanTat = new ArrayList<>();
        for (NamHocThongKeDTO r : dto.getTheoNam()) {
            if (r.isDangDienRa()) {
                truoc = r;
                continue;
            }
            if (truoc != null && !truoc.isDangDienRa() && truoc.getLuotThiSinh() > 0 && r.getLuotThiSinh() > 0) {
                r.setYoyLuotThiSinh((r.getLuotThiSinh() - truoc.getLuotThiSinh()) * 100.0 / truoc.getLuotThiSinh());
            }
            truoc = r;
            if (r.getLuotThiSinh() > 0) {
                hoanTat.add(r);
            }
        }
        if (hoanTat.size() >= 2) {
            NamHocThongKeDTO moi = hoanTat.get(hoanTat.size() - 1);
            NamHocThongKeDTO cu = hoanTat.get(hoanTat.size() - 2);
            dto.setNamSoSanhMoi(moi.getNamHoc());
            dto.setNamSoSanhCu(cu.getNamHoc());
            dto.setYoyLuotThiSinh((moi.getLuotThiSinh() - cu.getLuotThiSinh()) * 100.0 / cu.getLuotThiSinh());
        }
    }

    private static List<Long> idsCuaNam(List<KyThi> ds) {
        List<Long> ids = new ArrayList<>(ds.size());
        for (KyThi k : ds) {
            ids.add(k.getId());
        }
        return ids;
    }

    /** Hibernate có thể trả Long/Integer/BigDecimal tuỳ hàm gộp -> đọc qua Number. */
    private static long soLong(Object o) {
        return o == null ? 0L : ((Number) o).longValue();
    }
}
