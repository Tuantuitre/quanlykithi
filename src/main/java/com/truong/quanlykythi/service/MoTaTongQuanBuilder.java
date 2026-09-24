package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KhoaNamDTO;
import com.truong.quanlykythi.dto.NamHocThongKeDTO;
import com.truong.quanlykythi.dto.TongQuan5NamDTO;
import com.truong.quanlykythi.dto.TopItemDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sinh đoạn "mô tả tổng quan" bằng LUẬT (không gọi LLM/API ngoài) từ {@link TongQuan5NamDTO}.
 * Lớp thuần Java (không phụ thuộc Spring) để kiểm thử độc lập. Kết quả là danh sách đoạn văn ngắn,
 * giao diện hiển thị bằng {@code th:text} (không dùng {@code th:utext}).
 *
 * <p>Nguyên tắc: không bịa số; chia cho 0 / năm không có dữ liệu thì bỏ câu đó thay vì in "0%".
 */
public final class MoTaTongQuanBuilder {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    /** Ngưỡng |Δ%| dưới mức này coi là "gần như không đổi". */
    static final double NGUONG_KHONG_DOI = 2.0;

    private MoTaTongQuanBuilder() {
    }

    public static List<String> build(TongQuan5NamDTO d) {
        List<String> ds = new ArrayList<>();
        if (d == null || d.getDanhSachNam().isEmpty()) {
            return ds;
        }
        String dau = d.getDanhSachNam().get(0);
        String cuoi = d.getDanhSachNam().get(d.getDanhSachNam().size() - 1);

        if (!d.isCoDuLieu()) {
            ds.add("Trong giai đoạn " + dau + " → " + cuoi
                    + ", hệ thống chưa ghi nhận kỳ thi nào (hoặc toàn bộ kỳ thi đã bị huỷ).");
            ghiChu(d, ds);
            return ds;
        }

        ds.add(quyMo(d, dau, cuoi));
        String xuHuong = xuHuong(d);
        if (xuHuong != null) {
            ds.add(xuHuong);
        }
        String khoa = khoa(d);
        if (khoa != null) {
            ds.add(khoa);
        }
        String nguon = giangVienVaPhong(d);
        if (nguon != null) {
            ds.add(nguon);
        }
        ghiChu(d, ds);
        return ds;
    }

    // -------------------------------------------------------------------------------------------
    private static String quyMo(TongQuan5NamDTO d, String dau, String cuoi) {
        long soKetThuc = 0;
        boolean coHienTai = false;
        for (NamHocThongKeDTO n : d.getTheoNam()) {
            if (n.isDangDienRa()) {
                coHienTai = true;
            } else {
                soKetThuc++;
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Trong giai đoạn ").append(dau).append(" → ").append(cuoi)
                .append(" (").append(soKetThuc).append(" năm học đã kết thúc")
                .append(coHienTai ? " và năm học hiện tại" : "").append("), hệ thống đã ghi nhận ")
                .append(so(d.getTongKyThi())).append(" kỳ thi, ")
                .append(so(d.getTongCaThi())).append(" ca thi (")
                .append(so(d.getTongCaDaDienRa())).append(" ca đã diễn ra) và ")
                .append(so(d.getTongLuotThiSinh())).append(" lượt thí sinh, tương ứng ")
                .append(so(d.getThiSinhDuyNhat())).append(" thí sinh khác nhau.");
        if (d.getTenKhoaLoc() != null) {
            sb.append(" Số liệu thí sinh và giảng viên chỉ tính riêng khoa ").append(d.getTenKhoaLoc())
                    .append("; số kỳ thi, ca thi và phòng thi là toàn hệ thống.");
        }
        return sb.toString();
    }

    private static String xuHuong(TongQuan5NamDTO d) {
        List<NamHocThongKeDTO> daKetThuc = new ArrayList<>();
        NamHocThongKeDTO dangDienRa = null;
        for (NamHocThongKeDTO n : d.getTheoNam()) {
            if (n.isDangDienRa()) {
                dangDienRa = n;
            } else if (n.getLuotThiSinh() > 0) {
                daKetThuc.add(n);
            }
        }
        List<String> cau = new ArrayList<>();

        if (daKetThuc.size() >= 2) {
            NamHocThongKeDTO dinh = daKetThuc.get(0);
            NamHocThongKeDTO thap = daKetThuc.get(0);
            for (NamHocThongKeDTO n : daKetThuc) {
                if (n.getLuotThiSinh() > dinh.getLuotThiSinh()) {
                    dinh = n;
                }
                if (n.getLuotThiSinh() < thap.getLuotThiSinh()) {
                    thap = n;
                }
            }
            if (dinh != thap) {
                cau.add("Trong các năm học đã kết thúc, năm " + dinh.getNamHoc() + " có nhiều lượt thí sinh nhất ("
                        + so(dinh.getLuotThiSinh()) + ") và năm " + thap.getNamHoc() + " ít nhất ("
                        + so(thap.getLuotThiSinh()) + ").");
            }
        }

        if (d.getYoyLuotThiSinh() != null && d.getNamSoSanhCu() != null && d.getNamSoSanhMoi() != null) {
            double y = d.getYoyLuotThiSinh();
            String so2 = "năm " + d.getNamSoSanhMoi() + " so với năm " + d.getNamSoSanhCu();
            if (Math.abs(y) < NGUONG_KHONG_DOI) {
                cau.add("Quy mô thi " + so2 + " gần như không đổi (" + pt(y) + "%).");
            } else if (y > 0) {
                cau.add("Quy mô thi " + so2 + " tăng " + pt(y) + "% về lượt thí sinh.");
            } else {
                cau.add("Quy mô thi " + so2 + " giảm " + pt(-y) + "% về lượt thí sinh.");
            }
        } else if (daKetThuc.size() == 1) {
            cau.add("Mới có 1 năm học đã kết thúc có dữ liệu nên chưa đủ căn cứ để so sánh xu hướng.");
        }

        if (dangDienRa != null) {
            if (dangDienRa.getLuotThiSinh() > 0) {
                cau.add("Năm học " + dangDienRa.getNamHoc() + " đang diễn ra, hiện mới ghi nhận "
                        + so(dangDienRa.getLuotThiSinh()) + " lượt thí sinh nên chưa đưa vào so sánh.");
            } else {
                cau.add("Năm học " + dangDienRa.getNamHoc()
                        + " đang diễn ra, chưa có lượt thí sinh nào của các kỳ thi đã hoàn tất.");
            }
        }
        return cau.isEmpty() ? null : String.join(" ", cau);
    }

    private static String khoa(TongQuan5NamDTO d) {
        long tong = 0;
        KhoaNamDTO lonNhat = null;
        for (KhoaNamDTO k : d.getTheoKhoa()) {
            tong += k.getTong();
            if (!k.isChuaXacDinh() && (lonNhat == null || k.getTong() > lonNhat.getTong())) {
                lonNhat = k;
            }
        }
        if (lonNhat == null || tong <= 0 || lonNhat.getTong() <= 0) {
            return null;
        }
        return "Khoa " + lonNhat.getTenKhoa() + " chiếm tỷ trọng lớn nhất với "
                + so(lonNhat.getTong()) + " lượt thí sinh (" + pt(lonNhat.getTong() * 100.0 / tong)
                + "% tổng lượt thí sinh toàn giai đoạn).";
    }

    private static String giangVienVaPhong(TongQuan5NamDTO d) {
        List<String> cau = new ArrayList<>();
        TopItemDTO top = d.getTopGiangVien().isEmpty() ? null : d.getTopGiangVien().get(0);
        if (top != null && top.getSoLuong() > 0) {
            cau.add("Giảng viên coi thi nhiều nhất là " + top.getTen() + " (" + so(top.getSoLuong()) + " lượt)"
                    + (d.getGiangVienThamGia() > 0
                    ? ", trong tổng số " + so(d.getGiangVienThamGia()) + " giảng viên đã tham gia coi thi." : "."));
        }
        if (d.getTyLeHoanThanhPhanCong() != null) {
            cau.add("Tỷ lệ phân công coi thi hoàn thành đạt " + pt(d.getTyLeHoanThanhPhanCong()) + "%.");
        }
        if (d.getTyLeLapDayPhongTrungBinh() != null) {
            NamHocThongKeDTO cao = null;
            for (NamHocThongKeDTO n : d.getTheoNam()) {
                if (n.getTyLeLapDayPhong() != null
                        && (cao == null || n.getTyLeLapDayPhong() > cao.getTyLeLapDayPhong())) {
                    cao = n;
                }
            }
            String s = "Tỷ lệ lấp đầy phòng thi trung bình là " + pt(d.getTyLeLapDayPhongTrungBinh()) + "%";
            if (cao != null) {
                s += ", cao nhất ở năm " + cao.getNamHoc() + " (" + pt(cao.getTyLeLapDayPhong()) + "%)";
            }
            cau.add(s + ".");
        }
        return cau.isEmpty() ? null : String.join(" ", cau);
    }

    private static void ghiChu(TongQuan5NamDTO d, List<String> ds) {
        List<String> ghi = new ArrayList<>();
        if (d.getSoKyThiHuy() > 0) {
            ghi.add(so(d.getSoKyThiHuy()) + " kỳ thi đã bị huỷ và không được tính vào số liệu");
        }
        if (d.getSoKyThiSuyNamHoc() > 0) {
            ghi.add(so(d.getSoKyThiSuyNamHoc())
                    + " kỳ thi chưa ghi đúng năm học nên hệ thống suy ra từ ngày bắt đầu");
        }
        if (d.getSoLuotThiSinhChuaCoKhoa() > 0) {
            ghi.add(so(d.getSoLuotThiSinhChuaCoKhoa()) + " lượt thí sinh chưa gán khoa");
        }
        if (!ghi.isEmpty()) {
            ds.add("Lưu ý về dữ liệu: " + String.join("; ", ghi) + ".");
        }
    }

    static String so(long n) {
        return String.format(VI, "%,d", n);
    }

    static String pt(double x) {
        return String.format(VI, "%.1f", x);
    }
}
