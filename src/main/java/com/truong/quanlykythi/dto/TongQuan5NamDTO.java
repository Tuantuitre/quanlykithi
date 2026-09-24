package com.truong.quanlykythi.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** Toàn bộ dữ liệu của màn hình / bản in / file Excel "Tổng quan hệ thống 5 năm" (vai trò QUẢN LÝ). */
@Data
@NoArgsConstructor
public class TongQuan5NamDTO {

    /** Số năm học ĐÃ KẾT THÚC trong báo cáo (3..5). Danh sách năm còn có thêm năm học hiện tại. */
    private int soNam;
    private String namHienTai;
    /** Các năm học trong báo cáo (soNam năm đã kết thúc + năm hiện tại), xếp từ CŨ đến MỚI. */
    private List<String> danhSachNam = new ArrayList<>();
    private List<NamHocThongKeDTO> theoNam = new ArrayList<>();

    /** Bộ lọc khoa (chỉ áp cho số liệu thí sinh & giảng viên). Null = toàn bộ. */
    private Long khoaId;
    private String tenKhoaLoc;

    // ---- KPI toàn giai đoạn ----
    private long tongKyThi;
    private long tongCaThi;
    private long tongCaDaDienRa;
    private long tongLuotThiSinh;
    private long thiSinhDuyNhat;
    private long tongLuotCoiThi;
    private long giangVienThamGia;
    private Double tyLeCamThi;
    private Double tyLeHoanThanhPhanCong;
    private Double tyLeLapDayPhongTrungBinh;

    // ---- so sánh 2 năm học ĐÃ KẾT THÚC gần nhất (có dữ liệu) ----
    private String namSoSanhCu;
    private String namSoSanhMoi;
    private Double yoyLuotThiSinh;

    // ---- phân rã ----
    private List<KhoaNamDTO> theoKhoa = new ArrayList<>();
    private List<TopItemDTO> topGiangVien = new ArrayList<>();
    private List<TopItemDTO> topMonThi = new ArrayList<>();
    private List<TopItemDTO> topPhong = new ArrayList<>();

    // ---- ghi chú chất lượng dữ liệu ----
    private long soKyThiHuy;
    private long soKyThiSuyNamHoc;
    private long soLuotThiSinhChuaCoKhoa;

    /** Đoạn "mô tả tổng quan" sinh tự động bằng luật. */
    private List<String> moTa = new ArrayList<>();

    public boolean isCoDuLieu() {
        return tongKyThi > 0;
    }
}
