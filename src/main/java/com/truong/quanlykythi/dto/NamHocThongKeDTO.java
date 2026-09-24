package com.truong.quanlykythi.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Số liệu tổng hợp của MỘT năm học trong báo cáo "Tổng quan hệ thống 5 năm".
 * Các tỷ lệ là {@code null} khi mẫu số = 0 (không có dữ liệu) — giao diện hiển thị "—", không hiện 0%.
 */
@Data
@NoArgsConstructor
public class NamHocThongKeDTO {

    private String namHoc;
    /** true nếu là năm học hiện tại (chưa kết thúc, dữ liệu chưa đầy đủ). */
    private boolean dangDienRa;

    private long soKyThi;
    private long soCaThi;
    private long soCaDaDienRa;

    private long luotThiSinh;
    private long thiSinhDuyNhat;
    private long camThi;

    private long luotCoiThi;
    private long giangVienThamGia;
    private long phanCongHoanThanh;
    private long phanCongThatBai;
    private long phanCongChuaXacNhan;

    private long tongSucChua;
    private long luotThiSinhCoPhong;

    /** Lượt thí sinh theo học kỳ (khoá tương ứng kỳ thi.hoc_ky; khác = chưa gán học kỳ). */
    private long luotHocKy1;
    private long luotHocKy2;
    private long luotHocKyHe;
    private long luotHocKyKhac;

    private Double tyLeCamThi;
    private Double tyLeHoanThanhPhanCong;
    private Double tyLeLapDayPhong;
    private Double taiTrungBinhMoiGiangVien;
    /** Tăng/giảm % lượt thí sinh so với năm học liền trước (chỉ khi cả hai đều đã kết thúc và có dữ liệu). */
    private Double yoyLuotThiSinh;

    public boolean isCoDuLieu() {
        return soKyThi > 0 || soCaThi > 0 || luotThiSinh > 0 || luotCoiThi > 0;
    }

    /** Tính các tỷ lệ từ số đếm. Gọi sau khi đã gán đủ số đếm. */
    public void tinhTyLe() {
        tyLeCamThi = luotThiSinh > 0 ? camThi * 100.0 / luotThiSinh : null;
        long tongPc = phanCongHoanThanh + phanCongThatBai + phanCongChuaXacNhan;
        tyLeHoanThanhPhanCong = tongPc > 0 ? phanCongHoanThanh * 100.0 / tongPc : null;
        tyLeLapDayPhong = tongSucChua > 0 ? luotThiSinhCoPhong * 100.0 / tongSucChua : null;
        taiTrungBinhMoiGiangVien = giangVienThamGia > 0 ? (double) luotCoiThi / giangVienThamGia : null;
    }
}
